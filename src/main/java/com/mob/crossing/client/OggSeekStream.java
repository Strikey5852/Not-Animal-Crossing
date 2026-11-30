package com.mob.crossing.client;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class OggSeekStream extends InputStream {
    private static final int FLAGS = 5;
    private static final int GRANULE = 6;
    private static final int SEQUENCE = 18;
    private static final int CHECKSUM = 22;
    private static final int SEGMENTS = 26;
    private static final int HEADER_SIZE = 27;

    private final InputStream input;
    private final Deque<ByteBuffer> pages = new ArrayDeque<>();
    private ByteBuffer current = ByteBuffer.allocate(0);
    private int sequence;
    private final long samplesToSkip;

    public OggSeekStream(InputStream input, double seconds) throws IOException {
        this.input = input;
        List<ByteBuffer> headers = readHeaders();
        ByteBuffer identification = headers.getFirst();
        int sampleRate = identification.getInt(HEADER_SIZE + identification.get(SEGMENTS) + 12);
        long target = (long) (seconds * sampleRate);

        long position = 0;
        long start = 0;
        ByteBuffer page;
        while (position < target && (page = readPage()) != null) {
            if ((page.get(FLAGS) & 1) == 0) {
                pages.clear();
                start = position;
            }
            pages.add(page);
            // pages on which no packet ends have a granule position of -1
            position = Math.max(position, page.getLong(GRANULE));
        }
        for (ByteBuffer header : headers.reversed()) {
            pages.addFirst(header);
        }
        samplesToSkip = target - start;
    }

    public long getSamplesToSkip() {
        return samplesToSkip;
    }

    @Override
    public int read() throws IOException {
        return nextPage() ? current.get() & 255 : -1;
    }

    @Override
    public int read(byte[] bytes, int offset, int length) throws IOException {
        if (!nextPage()) {
            return -1;
        }
        int count = Math.min(length, current.remaining());
        current.get(bytes, offset, count);
        return count;
    }

    @Override
    public void close() throws IOException {
        input.close();
    }

    private boolean nextPage() throws IOException {
        if (current.hasRemaining()) {
            return true;
        }
        ByteBuffer page = pages.isEmpty() ? readPage() : pages.poll();
        if (page == null) {
            return false;
        }
        // the decoder rejects gaps in the page numbers
        page.putInt(SEQUENCE, sequence++);
        page.putInt(CHECKSUM, 0);
        page.putInt(CHECKSUM, checksum(page.array()));
        current = page.rewind();
        return true;
    }

    private List<ByteBuffer> readHeaders() throws IOException {
        List<ByteBuffer> headers = new ArrayList<>();
        int packets = 0;
        while (packets < 3) {
            ByteBuffer page = readPage();
            if (page == null) {
                throw new EOFException();
            }
            headers.add(page);
            int segments = page.get(SEGMENTS) & 255;
            for (int i = 0; i < segments; i++) {
                if (page.get(HEADER_SIZE + i) != -1) {
                    packets++;
                }
            }
        }
        return headers;
    }

    private ByteBuffer readPage() throws IOException {
        byte[] header = input.readNBytes(HEADER_SIZE);
        if (header.length < HEADER_SIZE) {
            return null;
        }
        byte[] segments = input.readNBytes(header[SEGMENTS] & 255);
        int size = 0;
        for (byte segment : segments) {
            size += segment & 255;
        }
        byte[] body = input.readNBytes(size);
        return ByteBuffer.allocate(HEADER_SIZE + segments.length + body.length).order(ByteOrder.LITTLE_ENDIAN)
                .put(header).put(segments).put(body);
    }

    private static int checksum(byte[] page) {
        int crc = 0;
        for (byte b : page) {
            crc ^= b << 24;
            for (int i = 0; i < 8; i++) {
                crc = crc << 1 ^ (crc < 0 ? 0x04C11DB7 : 0);
            }
        }
        return crc;
    }
}

package com.mob.crossing.client;

import com.mob.crossing.network.RadioPlayPayload;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.io.IOUtils;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;

public class RadioSoundInstance extends AbstractTickableSoundInstance {
    private final long startTicks;
    private final int songLength;
    private int playedTicks;

    public RadioSoundInstance(RadioPlayPayload payload) {
        super(payload.song().value().soundEvent().value(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        startTicks = payload.ticks();
        songLength = payload.song().value().lengthInTicks();
        volume = 4.0F;
        refresh(payload);
    }

    public void refresh(RadioPlayPayload payload) {
        Vec3 pos = Vec3.atCenterOf(payload.pos());
        x = pos.x;
        y = pos.y;
        z = pos.z;
    }

    public void end() {
        stop();
    }

    public boolean hasFinished() {
        return startTicks + playedTicks >= songLength - 20;
    }

    @Override
    public void tick() {
        playedTicks++;
        if (Minecraft.getInstance().options.getSoundSourceVolume(source) <= 0) {
            stop();
        }
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        if (startTicks == 0) {
            return super.getStream(soundBuffers, sound, looping);
        }
        return CompletableFuture.supplyAsync(() -> {
            try {
                InputStream input = new BufferedInputStream(Minecraft.getInstance().getResourceManager().open(sound.getPath()));
                try {
                    OggSeekStream seekStream = new OggSeekStream(input, startTicks / 20.0);
                    JOrbisAudioStream stream = new JOrbisAudioStream(seekStream);
                    long samples = seekStream.getSamplesToSkip() * stream.getFormat().getChannels();
                    long[] read = {0};
                    while (read[0] < samples && stream.readChunk(sample -> read[0]++)) {
                    }
                    return stream;
                } catch (Exception e) {
                    IOUtils.closeQuietly(input);
                    throw e;
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, Util.nonCriticalIoPool());
    }
}

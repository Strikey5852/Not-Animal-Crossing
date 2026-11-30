package com.mob.crossing.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

public record RadioPlayback(UUID id, boolean playing, long ticks) {
    public static final RadioPlayback STOPPED = new RadioPlayback(Util.NIL_UUID, false, 0);
    public static final Codec<RadioPlayback> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(RadioPlayback::id),
            Codec.BOOL.fieldOf("playing").forGetter(RadioPlayback::playing),
            Codec.LONG.fieldOf("ticks").forGetter(RadioPlayback::ticks)
    ).apply(instance, RadioPlayback::new));
    public static final StreamCodec<ByteBuf, RadioPlayback> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, RadioPlayback::id,
            ByteBufCodecs.BOOL, RadioPlayback::playing,
            ByteBufCodecs.VAR_LONG, RadioPlayback::ticks,
            RadioPlayback::new);

    public RadioPlayback play() {
        return new RadioPlayback(UUID.randomUUID(), true, ticks);
    }

    public RadioPlayback pause() {
        return new RadioPlayback(id, false, ticks);
    }

    public RadioPlayback advance(int amount) {
        return new RadioPlayback(id, playing, ticks + amount);
    }
}

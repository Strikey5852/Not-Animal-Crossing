package com.mob.crossing.network;

import com.mob.crossing.MobCrossing;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record RadioStopPayload(UUID id) implements CustomPacketPayload {
    public static final Type<RadioStopPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MobCrossing.MODID, "radio_stop"));
    public static final StreamCodec<ByteBuf, RadioStopPayload> STREAM_CODEC = UUIDUtil.STREAM_CODEC.map(RadioStopPayload::new, RadioStopPayload::id);

    @Override
    public Type<RadioStopPayload> type() {
        return TYPE;
    }
}

package com.mob.crossing.network;

import com.mob.crossing.MobCrossing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.JukeboxSong;

import java.util.UUID;

public record RadioPlayPayload(UUID id, Holder<JukeboxSong> song, BlockPos pos, long ticks) implements CustomPacketPayload {
    public static final Type<RadioPlayPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MobCrossing.MODID, "radio_play"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RadioPlayPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, RadioPlayPayload::id,
            JukeboxSong.STREAM_CODEC, RadioPlayPayload::song,
            BlockPos.STREAM_CODEC, RadioPlayPayload::pos,
            ByteBufCodecs.VAR_LONG, RadioPlayPayload::ticks,
            RadioPlayPayload::new);

    @Override
    public Type<RadioPlayPayload> type() {
        return TYPE;
    }
}

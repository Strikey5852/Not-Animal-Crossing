package com.mob.crossing.block;

import com.mob.crossing.MobCrossing;
import com.mob.crossing.item.RadioPlayback;
import com.mob.crossing.network.ActiveRadios;
import com.mob.crossing.network.RadioPlayPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;

public class PortableRadioBlockEntity extends BlockEntity {
    private ItemStack disc = ItemStack.EMPTY;
    private RadioPlayback playback = RadioPlayback.STOPPED;
    private int playingTicks;

    public PortableRadioBlockEntity(BlockPos pos, BlockState state) {
        super(MobCrossing.PORTABLE_RADIO_BLOCK_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PortableRadioBlockEntity radio) {
        if (!radio.playback.playing()) {
            return;
        }
        Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(level.registryAccess(), radio.disc);
        if (song.isEmpty() || song.get().value().hasFinished(radio.playback.ticks())) {
            radio.setPlayback(RadioPlayback.STOPPED);
            return;
        }

        ActiveRadios.tick(radio.playback.id());
        ServerLevel serverLevel = (ServerLevel) level;
        if (radio.playingTicks % 10 == 0) {
            PacketDistributor.sendToPlayersNear(serverLevel, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 64,
                    new RadioPlayPayload(radio.playback.id(), song.get(), pos, radio.playback.ticks()));
            level.blockEntityChanged(pos);
        }
        if (radio.playingTicks % 20 == 0) {
            level.gameEvent(GameEvent.JUKEBOX_PLAY, pos, GameEvent.Context.of(state));
            serverLevel.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 0, level.random.nextInt(4) / 24.0F, 0, 0, 1);
        }
        radio.playingTicks++;
        radio.playback = radio.playback.advance(1);
    }

    public ItemStack getDisc() {
        return disc;
    }

    public void insertDisc(ItemStack stack) {
        disc = stack;
        setPlayback(RadioPlayback.STOPPED.play());
    }

    public void ejectDisc() {
        Vec3 pos = Vec3.atLowerCornerWithOffset(worldPosition, 0.5, 0.51, 0.5).offsetRandom(level.random, 0.4F);
        ItemEntity item = new ItemEntity(level, pos.x, pos.y, pos.z, disc);
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
        disc = ItemStack.EMPTY;
        setPlayback(RadioPlayback.STOPPED);
    }

    public void togglePlaying() {
        setPlayback(playback.playing() ? playback.pause() : playback.play());
    }

    private void setPlayback(RadioPlayback playback) {
        if (this.playback.playing() && !playback.playing()) {
            level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, worldPosition, GameEvent.Context.of(getBlockState()));
        }
        this.playback = playback;
        playingTicks = 0;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        disc = ItemStack.parseOptional(registries, tag.getCompound("Disc"));
        playback = RadioPlayback.CODEC.parse(NbtOps.INSTANCE, tag.get("Playback")).result().orElse(RadioPlayback.STOPPED);
        if (playback.playing()) {
            playback = playback.play();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Disc", disc.saveOptional(registries));
        tag.put("Playback", RadioPlayback.CODEC.encodeStart(NbtOps.INSTANCE, playback).getOrThrow());
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        disc = input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
        playback = input.getOrDefault(MobCrossing.RADIO_PLAYBACK, RadioPlayback.STOPPED);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!disc.isEmpty()) {
            components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(disc)));
            components.set(MobCrossing.RADIO_PLAYBACK, playback.pause());
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("Disc");
        tag.remove("Playback");
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}

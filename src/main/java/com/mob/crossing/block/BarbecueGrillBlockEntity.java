package com.mob.crossing.block;

import com.mob.crossing.MobCrossing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;

public class BarbecueGrillBlockEntity extends BlockEntity {
    private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
    private final int[] cookingProgress = new int[4];
    private final int[] cookingTime = new int[4];
    private final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> quickCheck = RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);
    private float openness;
    private float prevOpenness;

    public BarbecueGrillBlockEntity(BlockPos pos, BlockState state) {
        super(MobCrossing.BARBECUE_GRILL_BLOCK_ENTITY.get(), pos, state);
        openness = prevOpenness = state.getValue(BarbecueGrillBlock.OPEN) ? 1.0F : 0.0F;
    }

    public static void lidTick(Level level, BlockPos pos, BlockState state, BarbecueGrillBlockEntity grill) {
        grill.prevOpenness = grill.openness;
        float target = state.getValue(BarbecueGrillBlock.OPEN) ? 1.0F : 0.0F;
        grill.openness = Mth.approach(grill.openness, target, 0.1F);
    }

    public float getOpenness(float partialTick) {
        float t = Mth.lerp(partialTick, prevOpenness, openness);
        return 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
    }

    public static void cookTick(Level level, BlockPos pos, BlockState state, BarbecueGrillBlockEntity grill) {
        boolean open = state.getValue(BarbecueGrillBlock.OPEN);
        boolean changed = false;

        for (int i = 0; i < grill.items.size(); i++) {
            ItemStack stack = grill.items.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            changed = true;
            if (grill.cookingTime[i] > 0) {
                grill.cookingProgress[i] += open ? 1 : 2;
                if (grill.cookingProgress[i] >= grill.cookingTime[i]) {
                    SingleRecipeInput input = new SingleRecipeInput(stack);
                    ItemStack result = grill.quickCheck.getRecipeFor(input, level)
                            .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                            .orElse(stack);
                    if (result.isItemEnabled(level.enabledFeatures())) {
                        grill.items.set(i, result);
                        grill.cookingProgress[i] = 0;
                        grill.cookingTime[i] = 0;
                        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.2F + level.random.nextFloat() * 0.2F);
                        level.sendBlockUpdated(pos, state, state, 3);
                    }
                }
            }
            if (open && grill.cookingTime[i] == 0) {
                Containers.dropItemStack(level, pos.getX(), pos.getY() + 1, pos.getZ(), grill.items.get(i));
                grill.items.set(i, ItemStack.EMPTY);
                level.sendBlockUpdated(pos, state, state, 3);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            }
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    public Optional<RecipeHolder<CampfireCookingRecipe>> getCookableRecipe(ItemStack stack) {
        return items.stream().noneMatch(ItemStack::isEmpty) ? Optional.empty() : quickCheck.getRecipeFor(new SingleRecipeInput(stack), level);
    }

    public boolean placeFood(LivingEntity entity, ItemStack food, int cookTime) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isEmpty()) {
                cookingTime[i] = cookTime;
                cookingProgress[i] = 0;
                items.set(i, food.consumeAndReturn(1, entity));
                level.gameEvent(GameEvent.BLOCK_CHANGE, worldPosition, GameEvent.Context.of(entity, getBlockState()));
                setChanged();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        int[] progress = tag.getIntArray("CookingTimes");
        System.arraycopy(progress, 0, cookingProgress, 0, Math.min(cookingProgress.length, progress.length));
        int[] total = tag.getIntArray("CookingTotalTimes");
        System.arraycopy(total, 0, cookingTime, 0, Math.min(cookingTime.length, total.length));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, true, registries);
        tag.putIntArray("CookingTimes", cookingProgress);
        tag.putIntArray("CookingTotalTimes", cookingTime);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, items, true, registries);
        return tag;
    }
}

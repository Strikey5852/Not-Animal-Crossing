package com.mob.crossing.data;

import com.mob.crossing.MobCrossing;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, MobCrossing.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_SHOVEL)
            .add(MobCrossing.PETRIFIED_DIRT.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(MobCrossing.BARBECUE_GRILL.get());
        tag(BlockTags.SMALL_FLOWERS)
            .add(MobCrossing.BLUE_ROSE.get())
            .add(MobCrossing.LILIE.get())
            .add(MobCrossing.PINK_WINDFLOWER.get())
            .add(MobCrossing.PURPLE_HYACINTH.get())
            .add(MobCrossing.RED_COSMOS.get())
            .add(MobCrossing.WHITE_MUM.get())
            .add(MobCrossing.YELLOW_PANSIE.get())
            .add(MobCrossing.YELLOW_TULIP.get());
    }
}

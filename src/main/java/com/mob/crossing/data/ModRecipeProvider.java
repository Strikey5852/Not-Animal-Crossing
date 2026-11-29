package com.mob.crossing.data;

import com.mob.crossing.MobCrossing;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MobCrossing.BARBECUE_GRILL_ITEM.get())
                .pattern("III")
                .pattern("IFI")
                .pattern("B B")
                .define('I', Items.IRON_INGOT)
                .define('F', Items.CAMPFIRE)
                .define('B', Items.IRON_BARS)
                .unlockedBy("has_campfire", has(Items.CAMPFIRE))
                .save(output);
    }
}

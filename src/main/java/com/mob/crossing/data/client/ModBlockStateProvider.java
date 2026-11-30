package com.mob.crossing.data.client;

import com.mob.crossing.MobCrossing;
import com.mob.crossing.block.PortableRadioBlock;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.util.TransformationHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MobCrossing.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        ModelFile radio = models().getExistingFile(modLoc("block/portable_radio"));
        ModelFile diagonalRadio = models().withExistingParent("portable_radio_diagonal", modLoc("block/portable_radio"))
                .rootTransforms()
                .rotation(0, -45, 0, true)
                .origin(TransformationHelper.TransformOrigin.CENTER)
                .end();
        MobCrossing.PORTABLE_RADIOS.values().forEach(block -> getVariantBuilder(block.get()).forAllStates(state -> {
            int rotation = state.getValue(PortableRadioBlock.ROTATION);
            return ConfiguredModel.builder()
                    .modelFile(rotation % 2 == 0 ? radio : diagonalRadio)
                    .rotationY(rotation / 2 * 90)
                    .build();
        }));
    }
}

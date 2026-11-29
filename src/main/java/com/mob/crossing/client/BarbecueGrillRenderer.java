package com.mob.crossing.client;

import com.mob.crossing.MobCrossing;
import com.mob.crossing.block.BarbecueGrillBlock;
import com.mob.crossing.block.BarbecueGrillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class BarbecueGrillRenderer implements BlockEntityRenderer<BarbecueGrillBlockEntity> {
    public static final ModelResourceLocation LID = ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(MobCrossing.MODID, "block/barbecue_grill_lid"));
    private final ItemRenderer itemRenderer;
    private final ModelBlockRenderer modelRenderer;

    public BarbecueGrillRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.modelRenderer = context.getBlockRenderDispatcher().getModelRenderer();
    }

    @Override
    public void render(BarbecueGrillBlockEntity grill, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = grill.getBlockState();
        Direction facing = state.getValue(BarbecueGrillBlock.FACING);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5F, 1.0F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F * grill.getOpenness(partialTick)));
        poseStack.translate(0.0F, -1.0F, -1.0F);
        modelRenderer.renderModel(poseStack.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), state,
                Minecraft.getInstance().getModelManager().getModel(LID), 1.0F, 1.0F, 1.0F, packedLight, packedOverlay);
        poseStack.popPose();

        NonNullList<ItemStack> items = grill.getItems();
        int seed = (int) grill.getBlockPos().asLong();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(0.5F, 1.015625F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-Direction.from2DDataValue((i + facing.get2DDataValue()) % 4).toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.translate(-0.25F, -0.25F, 0.0F);
            poseStack.scale(0.375F, 0.375F, 0.375F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, grill.getLevel(), seed + i);
            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(BarbecueGrillBlockEntity grill) {
        return new AABB(grill.getBlockPos()).inflate(0.6, 0.0, 0.6).expandTowards(0.0, 1.0, 0.0);
    }
}

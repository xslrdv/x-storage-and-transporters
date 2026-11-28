package com.xslrdv.xstoragetransporters.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xslrdv.xstoragetransporters.block.ItemClusterBlock;
import com.xslrdv.xstoragetransporters.block.entity.ItemClusterBlockEntity;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ItemClusterBlockEntityRenderer implements BlockEntityRenderer<ItemClusterBlockEntity, ItemClusterRenderState> {
    private final ItemModelResolver itemModelResolver;
    private final Font font;

    public ItemClusterBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
        this.font = context.font();
    }

    @Override
    public ItemClusterRenderState createRenderState() {
        return new ItemClusterRenderState();
    }

    @Override
    public void extractRenderState(
        ItemClusterBlockEntity blockEntity,
        ItemClusterRenderState state,
        float partialTick,
        Vec3 cameraPosition,
        @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);

        Direction facing = blockEntity.getBlockState().getValue(ItemClusterBlock.FACING);
        state.facing = facing;

        ItemStack stack = blockEntity.getItem(0);
        state.count = stack.getCount();

        if (!stack.isEmpty() && blockEntity.getLevel() != null) {
            this.itemModelResolver.updateForTopItem(
                state.item,
                stack,
                ItemDisplayContext.FIXED,
                blockEntity.getLevel(),
                null,
                0
            );

            BlockPos frontPos = blockEntity.getBlockPos().relative(facing);
            int blockLight = Math.max(
                blockEntity.getLevel().getBrightness(LightLayer.BLOCK, frontPos),
                blockEntity.getLevel().getBlockState(frontPos).getLightEmission(blockEntity.getLevel(), frontPos)
            );
            int skyLight = blockEntity.getLevel().getBrightness(LightLayer.SKY, frontPos);
            int boostedBlockLight = Math.max(blockLight, 5);
            state.frontLight = (skyLight << 20) | (boostedBlockLight << 4);
        } else {
            state.item.clear();
        }
    }

    @Override
    public void submit(
        ItemClusterRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector nodeCollector,
        CameraRenderState cameraRenderState
    ) {
        if (state.count <= 0 || state.item.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.rotateAround(Axis.YP.rotationDegrees(-state.facing.toYRot()), 0.0f, 0.0f, 0.0f);
        poseStack.translate(0.0f, 0.0f, 0.502f);

        // Itemo icon
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.145f, 0.0f);
        poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f), 0.0f, 0.0f, 0.0f);

        boolean isBlock3D = state.item.usesBlockLight();
        float scale = isBlock3D ? 0.5f * 1.3f : 0.5f; // scale up 3d blocks

        poseStack.scale(scale, scale, 0.02f);
        state.item.submit(poseStack, nodeCollector, state.frontLight, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

        // Count text
        poseStack.pushPose();
        poseStack.translate(0.0f, -0.265f, 0.005f);
        float textScale = 0.02f;
        poseStack.scale(textScale, -textScale, textScale);

        String countText = formatCount(state.count);
        Component textComponent = Component.literal(countText);
        float textX = -this.font.width(textComponent) / 2.0f;

        nodeCollector.submitText(
            poseStack,
            textX,
            0.0f,
            textComponent.getVisualOrderText(),
            false,
            Font.DisplayMode.NORMAL,
            state.frontLight,
            0xFF8A8A8A, // light gray
            0,
            0
        );
        poseStack.popPose();
        poseStack.popPose();
    }

    private static String formatCount(int count) {
        if (count >= 1000) {
            return String.format("%.1fK", count / 1000.0);
        }
        return String.valueOf(count);
    }
}

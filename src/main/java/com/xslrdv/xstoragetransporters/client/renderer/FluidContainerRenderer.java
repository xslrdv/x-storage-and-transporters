package com.xslrdv.xstoragetransporters.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xslrdv.xstoragetransporters.block.entity.FluidContainerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class FluidContainerRenderer implements BlockEntityRenderer<FluidContainerBlockEntity, FluidContainerRenderState> {

    public FluidContainerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public FluidContainerRenderState createRenderState() {
        return new FluidContainerRenderState();
    }

    @Override
    public void extractRenderState(
            FluidContainerBlockEntity blockEntity,
            FluidContainerRenderState state,
            float partialTick,
            Vec3 cameraPosition,
            @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);

        state.fluid = blockEntity.getFluidStorage().getResource(0).getFluid();
        state.amount = blockEntity.getFluidStorage().getAmountAsInt(0);
        state.capacity = FluidContainerBlockEntity.CAPACITY;
    }

    @Override
    public void submit(
            FluidContainerRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector nodeCollector,
            CameraRenderState cameraRenderState
    ) {
        if (state.fluid == Fluids.EMPTY || state.amount <= 0 || state.capacity <= 0) {
            return;
        }

        float minX = 3.05f / 16f;
        float maxX = 12.95f / 16f;
        float minZ = 3.05f / 16f;
        float maxZ = 12.95f / 16f;
        float minY = 2.05f / 16f;
        float maxFullY = 13.95f / 16f;

        float fillRatio = Math.min(1.0f, (float) state.amount / state.capacity);
        float maxY = minY + (maxFullY - minY) * fillRatio;

        Identifier fluidId = BuiltInRegistries.FLUID.getKey(state.fluid);
        Identifier stillTex = Identifier.fromNamespaceAndPath(
                fluidId.getNamespace(),
                "block/" + fluidId.getPath() + "_still"
        );
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getAtlasManager()
                .getAtlasOrThrow(AtlasIds.BLOCKS)
                .getSprite(stillTex);

        int color = (state.fluid == Fluids.WATER || state.fluid == Fluids.FLOWING_WATER) ? 0xFF3F76E4 : 0xFFFFFFFF;
        int light = (state.fluid == Fluids.LAVA || state.fluid == Fluids.FLOWING_LAVA) ? 0xF000F0 : state.lightCoords;

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1Side = sprite.getV0() + (sprite.getV1() - sprite.getV0()) * fillRatio;
        float v1Top = sprite.getV1();

        nodeCollector.submitCustomGeometry(poseStack, RenderTypes.translucentMovingBlock(), (pose, builder) -> {
            Matrix4f matrix = pose.pose();

            // UP
            vertex(builder, pose, matrix, minX, maxY, minZ, u0, v0, color, light, 0, 1, 0);
            vertex(builder, pose, matrix, minX, maxY, maxZ, u0, v1Top, color, light, 0, 1, 0);
            vertex(builder, pose, matrix, maxX, maxY, maxZ, u1, v1Top, color, light, 0, 1, 0);
            vertex(builder, pose, matrix, maxX, maxY, minZ, u1, v0, color, light, 0, 1, 0);

            // DOWN
            vertex(builder, pose, matrix, minX, minY, maxZ, u0, v0, color, light, 0, -1, 0);
            vertex(builder, pose, matrix, minX, minY, minZ, u0, v1Top, color, light, 0, -1, 0);
            vertex(builder, pose, matrix, maxX, minY, minZ, u1, v1Top, color, light, 0, -1, 0);
            vertex(builder, pose, matrix, maxX, minY, maxZ, u1, v0, color, light, 0, -1, 0);

            // NORTH, -Z
            vertex(builder, pose, matrix, maxX, maxY, minZ, u0, v0, color, light, 0, 0, -1);
            vertex(builder, pose, matrix, maxX, minY, minZ, u0, v1Side, color, light, 0, 0, -1);
            vertex(builder, pose, matrix, minX, minY, minZ, u1, v1Side, color, light, 0, 0, -1);
            vertex(builder, pose, matrix, minX, maxY, minZ, u1, v0, color, light, 0, 0, -1);

            // SOUTH, +Z
            vertex(builder, pose, matrix, minX, maxY, maxZ, u0, v0, color, light, 0, 0, 1);
            vertex(builder, pose, matrix, minX, minY, maxZ, u0, v1Side, color, light, 0, 0, 1);
            vertex(builder, pose, matrix, maxX, minY, maxZ, u1, v1Side, color, light, 0, 0, 1);
            vertex(builder, pose, matrix, maxX, maxY, maxZ, u1, v0, color, light, 0, 0, 1);

            // WEST, -X
            vertex(builder, pose, matrix, minX, maxY, minZ, u0, v0, color, light, -1, 0, 0);
            vertex(builder, pose, matrix, minX, minY, minZ, u0, v1Side, color, light, -1, 0, 0);
            vertex(builder, pose, matrix, minX, minY, maxZ, u1, v1Side, color, light, -1, 0, 0);
            vertex(builder, pose, matrix, minX, maxY, maxZ, u1, v0, color, light, -1, 0, 0);

            // EAST, +X
            vertex(builder, pose, matrix, maxX, maxY, maxZ, u0, v0, color, light, 1, 0, 0);
            vertex(builder, pose, matrix, maxX, minY, maxZ, u0, v1Side, color, light, 1, 0, 0);
            vertex(builder, pose, matrix, maxX, minY, minZ, u1, v1Side, color, light, 1, 0, 0);
            vertex(builder, pose, matrix, maxX, maxY, minZ, u1, v0, color, light, 1, 0, 0);
        });
    }

    private static void vertex(VertexConsumer builder, PoseStack.Pose pose, Matrix4f matrix,
                               float x, float y, float z, float u, float v,
                               int color, int light, float nx, float ny, float nz) {
        builder.addVertex(matrix, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
package com.xslrdv.xstoragetransporters.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import com.xslrdv.xstoragetransporters.block.entity.FluidContainerBlockEntity;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class FluidContainerItemRenderer implements SpecialModelRenderer<SimpleFluidContent> {

    @Override
    public @Nullable SimpleFluidContent extractArgument(ItemStack stack) {
        return stack.get(ModDataComponents.STORED_FLUID.get());
    }

    @Override
    public void submit(
            @Nullable SimpleFluidContent content,
            PoseStack poseStack,
            SubmitNodeCollector nodeCollector,
            int packedLight,
            int packedOverlay,
            boolean hasFoil,
            int outlineColor
    ) {
        if (content == null || content.isEmpty()) {
            return;
        }

        FluidStack fluidStack = content.copy();
        Fluid fluid = fluidStack.getFluid();
        int amount = fluidStack.getAmount();
        int capacity = FluidContainerBlockEntity.CAPACITY;

        if (fluid == Fluids.EMPTY || amount <= 0 || capacity <= 0) {
            return;
        }

        float minX = 3.05f / 16f;
        float maxX = 12.95f / 16f;
        float minZ = 3.05f / 16f;
        float maxZ = 12.95f / 16f;
        float minY = 2.05f / 16f;
        float maxFullY = 13.95f / 16f;

        float fillRatio = Math.min(1.0f, (float) amount / capacity);
        float maxY = minY + (maxFullY - minY) * fillRatio;

        Identifier fluidId = BuiltInRegistries.FLUID.getKey(fluid);
        Identifier stillTex = Identifier.fromNamespaceAndPath(
                fluidId.getNamespace(),
                "block/" + fluidId.getPath() + "_still"
        );
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getAtlasManager()
                .getAtlasOrThrow(AtlasIds.BLOCKS)
                .getSprite(stillTex);

        int color = (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) ? 0xFF3F76E4 : 0xFFFFFFFF;
        int light = (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) ? 0xF000F0 : packedLight;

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

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(3.05f / 16f, 2.05f / 16f, 3.05f / 16f));
        output.accept(new Vector3f(12.95f / 16f, 13.95f / 16f, 12.95f / 16f));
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

    public record Unbaked() implements SpecialModelRenderer.Unbaked<SimpleFluidContent> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<SimpleFluidContent> bake(BakingContext context) {
            return new FluidContainerItemRenderer();
        }
    }
}

package com.xslrdv.xstoragetransporters.client.model;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import org.jetbrains.annotations.Nullable;

public record StoredFluidProperty() implements SelectItemModelProperty<Identifier> {
    public static final SelectItemModelProperty.Type<StoredFluidProperty, Identifier> TYPE =
            SelectItemModelProperty.Type.create(
                    MapCodec.unit(new StoredFluidProperty()),
                    Identifier.CODEC
            );

    @Nullable
    @Override
    public Identifier get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext context) {
        SimpleFluidContent content = stack.get(ModDataComponents.STORED_FLUID.get());
        if (content == null || content.isEmpty()) {
            return null; // return fallback model (empty container)
        }
        return BuiltInRegistries.FLUID.getKey(content.getFluid());
    }

    @Override
    public Codec<Identifier> valueCodec() {
        return Identifier.CODEC;
    }

    @Override
    public Type<? extends SelectItemModelProperty<Identifier>, Identifier> type() {
        return TYPE;
    }
}

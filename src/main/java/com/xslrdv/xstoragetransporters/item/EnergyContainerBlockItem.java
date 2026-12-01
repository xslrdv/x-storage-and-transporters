package com.xslrdv.xstoragetransporters.item;

import com.xslrdv.xstoragetransporters.block.entity.EnergyContainerBlockEntity;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class EnergyContainerBlockItem extends BlockItem {

    public EnergyContainerBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getStoredEnergy(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int energy = getStoredEnergy(stack);
        int capacity = EnergyContainerBlockEntity.CAPACITY;
        return Math.round(13.0F * energy / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x80ff7f;

    }

    private static int getStoredEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0);
    }
}

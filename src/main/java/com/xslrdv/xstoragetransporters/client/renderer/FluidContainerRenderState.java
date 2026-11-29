package com.xslrdv.xstoragetransporters.client.renderer;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class FluidContainerRenderState extends BlockEntityRenderState {
    public Fluid fluid = Fluids.EMPTY;
    public int amount = 0;
    public int capacity = 16_000;
}

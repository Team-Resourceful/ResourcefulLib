package com.teamresourceful.resourcefullib.common.fluid.data;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Supplier;

public interface FluidData {

    Identifier id();

    FluidProperties properties();

    Supplier<? extends FlowingFluid> fluid();

    Supplier<? extends Item> bucket();

    Supplier<? extends LiquidBlock> block();

    Fluid.Properties toVanillaProperties();

    /** @hidden This method is an internal API. */
    @ApiStatus.Internal
    void setFluid(Supplier<? extends FlowingFluid> still);

    /** @hidden This method is an internal API. */
    @ApiStatus.Internal
    void setBucket(Supplier<? extends Item> bucket);

    /** @hidden This method is an internal API. */
    @ApiStatus.Internal
    void setBlock(Supplier<? extends LiquidBlock> block);
}

package com.teamresourceful.resourcefullib.common.fluid.data;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @hidden Internal class used to store data about fluids.
 */
@ApiStatus.Internal
public class InternalFluidData implements FluidData {

    private final Identifier id;
    private final FluidProperties properties;
    private final Function<FluidData, Fluid.Properties> factory;

    private Supplier<? extends FlowingFluid> fluid;
    private Supplier<? extends Item> bucket;
    private Supplier<? extends LiquidBlock> block;

    public InternalFluidData(Identifier id, FluidProperties properties, Function<FluidData, Fluid.Properties> factory) {
        this.id = id;
        this.properties = properties;
        this.factory = factory;
    }

    @Override
    public Identifier id() {
        return this.id;
    }

    @Override
    public FluidProperties properties() {
        return this.properties;
    }

    @Override
    public Supplier<? extends FlowingFluid> fluid() {
        return this.fluid;
    }

    @Override
    public Supplier<? extends Item> bucket() {
        return this.bucket;
    }

    @Override
    public Supplier<? extends LiquidBlock> block() {
        return this.block;
    }

    @Override
    public void setFluid(Supplier<? extends FlowingFluid> fluid) {
        this.fluid = fluid;
    }

    @Override
    public void setBucket(Supplier<? extends Item> bucket) {
        this.bucket = bucket;
    }

    @Override
    public void setBlock(Supplier<? extends LiquidBlock> block) {
        this.block = block;
    }

    @Override
    public Fluid.Properties toVanillaProperties() {
        return this.factory.apply(this);
    }
}
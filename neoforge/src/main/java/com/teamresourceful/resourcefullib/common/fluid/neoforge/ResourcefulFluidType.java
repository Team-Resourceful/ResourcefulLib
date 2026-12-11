package com.teamresourceful.resourcefullib.common.fluid.neoforge;

import com.teamresourceful.resourcefullib.common.fluid.data.FluidProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SoundAction;

public class ResourcefulFluidType extends FlowingFluid {

    private final FluidProperties properties;

    public ResourcefulFluidType(Identifier id, FluidProperties props) {
        super(Util.make(Fluid.Properties.of(), properties -> {
            properties.descriptionId(Util.makeDescriptionId("fluid_type", id));
            properties.adjacentPathType(props.adjacentPathType());
            properties.canDrown(props.canDrown());
            properties.canExtinguish(props.canExtinguish());
            properties.canHydrate(props.canHydrate());
            properties.supportsBoating(props.supportsBoating());
            properties.canPushEntity(props.canPushEntity());
            properties.drag(props.drag());
            properties.pathType(props.pathType());
            properties.rarity(props.rarity());
            props.sounds().sounds().forEach((name, sound) -> properties.sound(SoundAction.get(name), sound));
        }));
        this.properties = props;
    }

    @Override
    public Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluidState) {
        return super.getFlow(level, pos, fluidState).scale(this.properties.motionScale());
    }

    @Override
    protected boolean canConvertToSource(ServerLevel serverLevel) {
        return this.properties.canConvertToSource();
    }

    @Override
    public int getLightEmission() {
        return this.properties.lightLevel();
    }

    @Override
    public float getFallDistanceMultiplier() {
        return this.properties.fallDistanceModifier();
    }

    @Override
    protected int getSlopeFindDistance(LevelReader levelReader) {
        return this.properties.slopeFindDistance();
    }

    @Override
    protected int getDropOff(LevelReader levelReader) {
        return this.properties.dropOff();
    }

    @Override
    protected boolean canBeReplacedWith(
        FluidState fluidState,
        BlockGetter blockGetter,
        BlockPos blockPos,
        FluidState fluidState1,
        Direction direction) {
        return false;
    }

    @Override
    public int getTickDelay(LevelReader levelReader) {
        return this.properties.tickDelay();
    }

    @Override
    protected BlockState createLegacyBlock(FluidState fluidState) {
        return null; //????
    }

    @Override
    protected float getExplosionResistance() {
        return this.properties.explosionResistance();
    }
}

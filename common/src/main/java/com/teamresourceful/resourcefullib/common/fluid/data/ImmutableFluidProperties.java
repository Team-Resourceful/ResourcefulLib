package com.teamresourceful.resourcefullib.common.fluid.data;

import net.minecraft.world.level.material.FogType;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public record ImmutableFluidProperties(
        float explosionResistance,
        boolean canRandomlyTick,
        float drag,
        FogType fogType,
        boolean useCameraPositionForFog,
        float fallDistanceModifier,
        boolean pathfindable,
        boolean canDrown,
        boolean canExtinguish,
        boolean canConvertToSource,
        boolean supportsBoating,
        FluidSounds sounds,
        int tickDelay,
        int slopeFindDistance,
        int dropOff,
        double itemMovementMultiplier,
        boolean canPlace
) implements FluidProperties {
}

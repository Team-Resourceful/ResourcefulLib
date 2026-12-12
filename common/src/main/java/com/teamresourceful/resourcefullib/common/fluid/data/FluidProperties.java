package com.teamresourceful.resourcefullib.common.fluid.data;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.material.FogType;

public interface FluidProperties {

    float explosionResistance();

    boolean canRandomlyTick();

    float drag();

    FogType fogType();

    boolean useCameraPositionForFog();

    float fallDistanceModifier();

    boolean pathfindable();

    boolean canDrown();

    boolean canExtinguish();

    boolean canConvertToSource();

    boolean supportsBoating();

    FluidSounds sounds();

    int tickDelay();

    int slopeFindDistance();

    int dropOff();

    double itemMovementMultiplier();

    boolean canPlace();

    static Builder builder() {
        return new Builder();
    }

    class Builder {

        private float explosionResistance = 100.0f;
        private boolean canRandomlyTick = false;
        private float drag = 1f;
        private FogType fogType = FogType.NONE;
        private boolean useCameraPositionForFog = false;
        private float fallDistanceModifier = 0.5f;
        private boolean pathfindable = false;
        private boolean canDrown = true;
        private boolean canExtinguish = false;
        private boolean canConvertToSource = true;
        private boolean supportsBoating = false;
        private final FluidSounds sounds = new FluidSounds();
        private int tickRate = 5;
        private int slopeFindDistance = 4;
        private int dropOff = 1;
        private double itemMovementMultiplier = 0.99D;
        private boolean canPlace = true;

        private Builder() {
        }

        public Builder explosionResistance(float explosionResistance) {
            this.explosionResistance = explosionResistance;
            return this;
        }

        public Builder canRandomlyTick(boolean canRandomlyTick) {
            this.canRandomlyTick = canRandomlyTick;
            return this;
        }

        public Builder drag(float drag) {
            this.drag = drag;
            return this;
        }

        public Builder fogType(FogType fogType) {
            this.fogType = fogType;
            return this;
        }

        public Builder useCameraPositionForFog(boolean useCameraPositionForFog) {
            this.useCameraPositionForFog = useCameraPositionForFog;
            return this;
        }

        public Builder fallDistanceModifier(float fallDistanceModifier) {
            this.fallDistanceModifier = fallDistanceModifier;
            return this;
        }

        public Builder pathfindable(boolean pathfindable) {
            this.pathfindable = pathfindable;
            return this;
        }

        public Builder canDrown(boolean canDrown) {
            this.canDrown = canDrown;
            return this;
        }

        public Builder canExtinguish(boolean canExtinguish) {
            this.canExtinguish = canExtinguish;
            return this;
        }

        public Builder canConvertToSource(boolean canConvertToSource) {
            this.canConvertToSource = canConvertToSource;
            return this;
        }

        public Builder supportsBoating(boolean supportsBoating) {
            this.supportsBoating = supportsBoating;
            return this;
        }

        public Builder sounds(String sound, SoundEvent soundEvent) {
            this.sounds.add(sound, soundEvent);
            return this;
        }

        public Builder tickRate(int tickRate) {
            this.tickRate = tickRate;
            return this;
        }

        public Builder slopeFindDistance(int slopeFindDistance) {
            this.slopeFindDistance = slopeFindDistance;
            return this;
        }

        public Builder dropOff(int dropOff) {
            this.dropOff = dropOff;
            return this;
        }

        public Builder itemMovementMultiplier(double itemMovementMultiplier) {
            this.itemMovementMultiplier = itemMovementMultiplier;
            return this;
        }

        public Builder disablePlacing() {
            this.canPlace = false;
            return this;
        }

        public FluidProperties build() {
            return new ImmutableFluidProperties(
                    this.explosionResistance,
                    this.canRandomlyTick,
                    this.drag,
                    this.fogType,
                    this.useCameraPositionForFog,
                    this.fallDistanceModifier,
                    this.pathfindable,
                    this.canDrown,
                    this.canExtinguish,
                    this.canConvertToSource,
                    this.supportsBoating,
                    this.sounds,
                    this.tickRate,
                    this.slopeFindDistance,
                    this.dropOff,
                    this.itemMovementMultiplier,
                    this.canPlace
            );
        }
    }
}
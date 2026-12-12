package com.teamresourceful.resourcefullib.mixins.fabric;

import com.teamresourceful.resourcefullib.common.fluid.ResourcefulFlowingFluid;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FlowingFluid;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@SuppressWarnings("deprecation")
@Mixin(ResourcefulFlowingFluid.class)
public abstract class ResourcefulFlowingFluidMixin extends FlowingFluid {


    protected ResourcefulFlowingFluidMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canEntityMoveDown(@NonNull Entity entity) {
        return this.builtInRegistryHolder().is(FluidTags.SWIMMABLE);
    }

    @Override
    public boolean canEntitySprintInFluid(@NonNull LivingEntity entity) {
        return this.builtInRegistryHolder().is(FluidTags.SWIMMABLE) && !entity.isEyeInFluid(this.builtInRegistryHolder().key());
    }
}

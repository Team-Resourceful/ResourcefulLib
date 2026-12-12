package com.teamresourceful.resourcefullib.common.fluid;

import com.teamresourceful.resourcefullib.common.fluid.data.FluidData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class ResourcefulFlowingFluid extends FlowingFluid {

    private final FluidData data;

    public ResourcefulFlowingFluid(FluidData data) {
        super(data.toVanillaProperties());
        this.data = data;
        this.data.setFluid(() -> this);
    }

    @ApiStatus.Internal
    public FluidData getData() {
        return this.data;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel serverLevel) {
        return this.data.properties().canConvertToSource();
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        Block.dropResources(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return this.data.properties().slopeFindDistance();
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return this.data.properties().dropOff();
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return this.data.properties().tickDelay();
    }

    @Override
    protected BlockState createLegacyBlock(FluidState fluidState) {
        Block block = this.data.block().get();
        if (block == null) return Blocks.AIR.defaultBlockState();
        return block.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
    }

    @Override
    @MustBeInvokedByOverriders
    protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier) {
        super.entityInside(level, pos, entity, applier);

        if (this.data.properties().canExtinguish()) {
            applier.apply(InsideBlockEffectType.EXTINGUISH);
        }
    }
}

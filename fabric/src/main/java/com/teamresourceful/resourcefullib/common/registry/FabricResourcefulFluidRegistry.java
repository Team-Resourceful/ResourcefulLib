package com.teamresourceful.resourcefullib.common.registry;

import com.teamresourceful.resourcefullib.client.fluid.fabric.ResourcefulFluidRenderHandler;
import com.teamresourceful.resourcefullib.common.fluid.data.FluidData;
import com.teamresourceful.resourcefullib.common.fluid.data.FluidProperties;
import com.teamresourceful.resourcefullib.common.fluid.data.FluidSounds;
import com.teamresourceful.resourcefullib.common.fluid.data.InternalFluidData;
import com.teamresourceful.resourcefullib.common.fluid.registry.ResourcefulFluidRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.block.v1.fluid.FabricFluid;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Optionull;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;

import java.util.Collection;
import java.util.function.UnaryOperator;

public class FabricResourcefulFluidRegistry implements ResourcefulFluidRegistry {

    private final String id;
    private final RegistryEntries<FluidData> entries = new RegistryEntries<>();

    public FabricResourcefulFluidRegistry(String id) {
        this.id = id;
    }

    @Override
    public String namespace() {
        return this.id;
    }

    @Override
    public RegistryEntry<FluidData> register(String name, FluidProperties properties) {
        Identifier id = Identifier.fromNamespaceAndPath(this.id, name);
        return this.entries.add(new Entry(id, new InternalFluidData(id, properties, FabricResourcefulFluidRegistry::create)));
    }

    @Override
    public Collection<RegistryEntry<FluidData>> getEntries() {
        return this.entries.getEntries();
    }

    @Override
    public void init() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) return;
        ClientLifecycleEvents.CLIENT_STARTED.register(_ -> this.stream().forEach(
                (entry) -> ResourcefulFluidRenderHandler.register(entry.getId(), entry.get())
        ));
    }

    private static Fluid.Properties create(FluidData input) {
        var properties = input.properties();
        var output = Fluid.Properties.of();
        output.bucketItem(Optionull.mapOrDefault(input.bucket(), b -> b.get().builtInRegistryHolder().key(), BlockItemIds.AIR.item()));
        output.explosionResistance(properties.explosionResistance());
        output.drag(properties.drag());
        addIf(output, properties.canRandomlyTick(), Fluid.Properties::randomTicking);
        output.fogType(properties.fogType());
        addIf(output, properties.useCameraPositionForFog(), Fluid.Properties::useCameraPositionForFogDetection);
        output.fallDistanceMultiplier(properties.fallDistanceModifier());
        addIf(output, properties.pathfindable(), Fluid.Properties::pathfindable);
        addIf(output, properties.supportsBoating(), FabricFluid.FabricProperties::supportsBoats);
        addIf(output, properties.canDrown(), FabricFluid.FabricProperties::canDrownIn);
        output.itemEntityMovementMultiplier(properties.itemMovementMultiplier());
        output.soundEvent(properties.sounds().getOrDefault(FluidSounds.BUCKET_FILL, SoundEvents.BUCKET_FILL));

        return output;
    }

    private static void addIf(Fluid.Properties properties, boolean condition, UnaryOperator<Fluid.Properties> runnable) {
        if (condition) runnable.apply(properties);
    }
}

package com.teamresourceful.resourcefullib.common.registry;

import com.teamresourceful.resourcefullib.common.fluid.data.FluidData;
import com.teamresourceful.resourcefullib.common.fluid.data.FluidProperties;
import com.teamresourceful.resourcefullib.common.fluid.data.FluidSounds;
import com.teamresourceful.resourcefullib.common.fluid.data.InternalFluidData;
import com.teamresourceful.resourcefullib.common.fluid.registry.ResourcefulFluidRegistry;
import net.minecraft.Optionull;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundAction;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

public class NeoForgeResourcefulFluidRegistry implements ResourcefulFluidRegistry {

    private static final Map<Identifier, FluidData> GLOBAL_REGISTRY = new ConcurrentHashMap<>();

    private final String id;
    private final RegistryEntries<FluidData> entries = new RegistryEntries<>();

    public NeoForgeResourcefulFluidRegistry(String id) {
        this.id = id;
    }

    @Override
    public String namespace() {
        return this.id;
    }

    @Override
    public RegistryEntry<FluidData> register(String name, FluidProperties properties) {
        var rid = Identifier.fromNamespaceAndPath(this.id, name);
        var data = new InternalFluidData(rid, properties, NeoForgeResourcefulFluidRegistry::create);
        GLOBAL_REGISTRY.put(rid, data);
        return this.entries.add(new Entry(rid, data));
    }

    @Override
    public Collection<RegistryEntry<FluidData>> getEntries() {
        return this.entries.getEntries();
    }

    @Override
    public void init() {
    }

    @ApiStatus.Internal
    public static Map<Identifier, FluidData> entries() {
        return GLOBAL_REGISTRY;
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
        output.supportsBoating(properties.supportsBoating());
        output.canExtinguish(properties.canExtinguish());
        output.canDrown(properties.canDrown());
        output.soundEvent(properties.sounds().getOrDefault(FluidSounds.BUCKET_FILL, SoundEvents.BUCKET_FILL));
        output.itemMovementMultiplier(properties.itemMovementMultiplier());
        properties.sounds().sounds().forEach((sound, event) -> output.sound(SoundAction.get(sound), event));

        return output;
    }

    private static void addIf(Fluid.Properties properties, boolean condition, UnaryOperator<Fluid.Properties> runnable) {
        if (condition) runnable.apply(properties);
    }
}

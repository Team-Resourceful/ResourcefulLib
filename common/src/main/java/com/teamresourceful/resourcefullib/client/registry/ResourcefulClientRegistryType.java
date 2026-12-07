package com.teamresourceful.resourcefullib.client.registry;

import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;

// TODO: this is unused now
public final class ResourcefulClientRegistryType<D, T extends ResourcefulRegistry<D>> {

    private final Class<T> type;

    private ResourcefulClientRegistryType(Class<T> type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "ResourcefulClientRegistryType{type=" + type + "}";
    }
}

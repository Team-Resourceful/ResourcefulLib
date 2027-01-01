package com.teamresourceful.resourcefullib.common.utils.files;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

class GlobalStorageServiceNeoForgeImpl implements GlobalStorageService {

    @Override
    public boolean isDedicatedServer() {
        var loader = FMLLoader.getCurrentOrNull();
        return loader != null && loader.getDist().isDedicatedServer();
    }

    @Override
    public Path getGameDirectory() {
        Path gameDir = FMLPaths.GAMEDIR.get();
        return gameDir != null ? gameDir : Path.of("").toAbsolutePath().normalize();
    }
}

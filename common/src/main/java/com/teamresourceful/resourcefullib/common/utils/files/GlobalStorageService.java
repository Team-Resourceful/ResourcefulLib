package com.teamresourceful.resourcefullib.common.utils.files;

import com.teamresourceful.resourcefullib.common.exceptions.NotImplementedException;
import com.teamresourceful.resourcefullib.common.lib.PlatformService;
import org.jetbrains.annotations.ApiStatus;

import java.nio.file.Path;

@ApiStatus.Internal
@PlatformService
interface GlobalStorageService {

    boolean isDedicatedServer();

    Path getGameDirectory();

    static GlobalStorageService create() {
        throw new NotImplementedException();
    }
}

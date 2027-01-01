package com.teamresourceful.resourcefullib.common.utils.files;

import com.teamresourceful.resourcefullib.common.exceptions.NotImplementedException;
import com.teamresourceful.resourcefullib.common.lib.Constants;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Creates and manages the cache and data directories for mods.
 * <p>
 * You may use the getCacheDirectory and getDataDirectory methods to get the directories for your mod.
 * <p>
 * This does not handle any of the file IO for you, it only provides the directories paths.
 * You must handle the file IO and creation of the directories yourself.
 */
public class GlobalStorage {

    private static final String ID = "resourcefullib";
    private static final String LOCAL_DIR = "." + ID;
    private static final String README = """
            This is created by ResourcefulLib for usage by mods.
            This directory is used to store data/caches for mods.
            """;

    private static volatile StoragePaths paths;

    @ApiStatus.Internal
    public static void init() {
        getPaths();
    }

    /**
     * Returns the cache directory for the mod.
     * @param modid The modid of the mod.
     * @return The cache directory for the mod.
     */
    public static Path getCacheDirectory(String modid) {
        return getPaths().cache().resolve(modid);
    }

    /**
     * Returns the data directory for the mod.
     * @param modid The modid of the mod.
     * @return The data directory for the mod.
     */
    public static Path getDataDirectory(String modid) {
        return getPaths().data().resolve(modid);
    }

    private static StoragePaths getPaths() {
        StoragePaths current = paths;
        if (current != null) return current;
        synchronized (GlobalStorage.class) {
            current = paths;
            if (current != null) return current;
            GlobalStorageService service = createService();
            boolean dedicatedServer = service != null && service.isDedicatedServer();
            Path gameDirectory = resolveGameDirectory(service);
            current = resolveAndPrepare(
                    dedicatedServer,
                    gameDirectory,
                    System.getProperty("os.name", ""),
                    System::getenv,
                    System::getProperty
            );
            paths = current;
            return current;
        }
    }

    private static @Nullable GlobalStorageService createService() {
        try {
            return GlobalStorageService.create();
        } catch (NotImplementedException e) {
            return null;
        }
    }

    private static Path resolveGameDirectory(@Nullable GlobalStorageService service) {
        if (service != null) {
            Path gameDir = service.getGameDirectory();
            if (gameDir != null) {
                return gameDir.toAbsolutePath().normalize();
            }
        }
        return Path.of("").toAbsolutePath().normalize();
    }

    static StoragePaths resolveAndPrepare(
            boolean dedicatedServer,
            Path gameDirectory,
            @Nullable String osName,
            UnaryOperator<String> env,
            UnaryOperator<String> properties
    ) {
        Path normalizedGameDir = gameDirectory.toAbsolutePath().normalize();
        Path localRoot = normalizedGameDir.resolve(LOCAL_DIR);
        Path localCache = localRoot.resolve("cache");
        Path localData = localRoot.resolve("data");

        List<Path> cacheCandidates = new ArrayList<>();
        List<Path> dataCandidates = new ArrayList<>();

        if (!dedicatedServer) {
            addOsCandidates(osName != null ? osName : "", env, properties, cacheCandidates, dataCandidates);
        }

        addUnique(cacheCandidates, localCache);
        addUnique(dataCandidates, localData);

        Path tempDir = parsePath(properties.apply("java.io.tmpdir"), false);
        if (tempDir != null) {
            Path tempRoot = tempDir.resolve(LOCAL_DIR);
            addUnique(cacheCandidates, tempRoot.resolve("cache"));
            addUnique(dataCandidates, tempRoot.resolve("data"));
        }

        Path cache = prepareDirectory("cache", cacheCandidates, localCache);
        Path data = prepareDirectory("data", dataCandidates, localData);
        return new StoragePaths(cache, data);
    }

    private static void addOsCandidates(
            String osName,
            UnaryOperator<String> env,
            UnaryOperator<String> properties,
            List<Path> cacheCandidates,
            List<Path> dataCandidates
    ) {
        if (osName.startsWith("Windows")) {
            Path localAppData = parsePath(env.apply("LOCALAPPDATA"), false);
            if (localAppData != null) {
                addUnique(cacheCandidates, localAppData.resolve(LOCAL_DIR).resolve("cache"));
                addUnique(dataCandidates, localAppData.resolve(LOCAL_DIR).resolve("data"));
            }
        } else if (osName.startsWith("Mac OS X") || osName.startsWith("Darwin")) {
            Path userHome = parseUserHome(properties.apply("user.home"));
            if (userHome != null) {
                addUnique(cacheCandidates, userHome.resolve("Library").resolve("Caches").resolve(ID));
                addUnique(dataCandidates, userHome.resolve("Library").resolve("Application Support").resolve(ID));
            }
        } else {
            Path xdgCache = parsePath(env.apply("XDG_CACHE_HOME"), true);
            if (xdgCache != null) {
                addUnique(cacheCandidates, xdgCache.resolve(ID));
            }
            Path xdgData = parsePath(env.apply("XDG_DATA_HOME"), true);
            if (xdgData != null) {
                addUnique(dataCandidates, xdgData.resolve(ID));
            }

            Path userHome = parseUserHome(properties.apply("user.home"));
            if (userHome != null) {
                addUnique(cacheCandidates, userHome.resolve(".cache").resolve(ID));
                addUnique(dataCandidates, userHome.resolve(".local").resolve("share").resolve(ID));
            }
        }
    }

    private static @Nullable Path parseUserHome(@Nullable String value) {
        if (value == null || value.isBlank() || "?".equals(value)) {
            return null;
        }
        return parsePath(value, false);
    }

    private static @Nullable Path parsePath(@Nullable String value, boolean requireAbsolute) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            Path path = Path.of(value);
            if (requireAbsolute && !path.isAbsolute()) {
                return null;
            }
            return path;
        } catch (InvalidPathException e) {
            return null;
        }
    }

    private static void addUnique(List<Path> candidates, Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        if (!candidates.contains(normalized)) {
            candidates.add(normalized);
        }
    }

    private static Path prepareDirectory(String name, List<Path> candidates, Path fallback) {
        Path firstFailedPath = null;
        Exception firstError = null;
        Exception lastError = null;

        for (int i = 0; i < candidates.size(); i++) {
            Path candidate = candidates.get(i);
            try {
                Files.createDirectories(candidate);
                Path readme = candidate.resolve("README.txt");
                if (!Files.exists(readme)) {
                    Files.writeString(readme, README);
                } else if (!Files.isWritable(candidate)) {
                    throw new IOException("Directory is not writable: " + candidate);
                }
                if (i > 0 && firstError != null) {
                    Constants.LOGGER.warn(
                            "Failed to create {} directory at '{}', falling back to '{}': {}",
                            name,
                            firstFailedPath,
                            candidate,
                            firstError.toString()
                    );
                }
                return candidate;
            } catch (IOException | SecurityException e) {
                if (firstFailedPath == null) {
                    firstFailedPath = candidate;
                    firstError = e;
                }
                lastError = e;
            }
        }

        Constants.LOGGER.warn("Failed to create {} directory!", name, lastError);
        return fallback;
    }

    record StoragePaths(Path cache, Path data) {}
}

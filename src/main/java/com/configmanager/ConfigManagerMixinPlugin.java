package com.configmanager;

import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;

public final class ConfigManagerMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("ConfigManagerEarly");

    @Override
    public void onLoad(String mixinPackage) {
        Path gameDir = FMLPaths.GAMEDIR.get();
        try {
            copyTree(gameDir.resolve("kubejs").resolve("config-manager"), gameDir.resolve("config"), "ConfigManagerEarly");
            copyTree(gameDir.resolve("kubejs").resolve("default-config-manager"), gameDir.resolve("defaultconfigs"), "DefaultConfigManagerEarly");
        } catch (IOException | RuntimeException error) {
            throw new IllegalStateException("[ConfigManagerEarly] Early config sync failed", error);
        }
    }

    private static void copyTree(Path sourceDir, Path targetDir, String tag) throws IOException {
        if (!Files.isDirectory(sourceDir)) {
            LOGGER.warn("[{}] Source directory does not exist: {}", tag, sourceDir);
            return;
        }

        Files.createDirectories(targetDir);
        int copied = 0;
        try (var files = Files.walk(sourceDir)) {
            for (Path sourceFile : files.filter(Files::isRegularFile).toList()) {
                Path targetFile = targetDir.resolve(sourceDir.relativize(sourceFile));
                Files.createDirectories(targetFile.getParent());
                Files.copy(sourceFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
                copied++;
            }
        }
        LOGGER.info("[{}] Synced {} file(s) to {}", tag, copied, targetDir);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return false;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

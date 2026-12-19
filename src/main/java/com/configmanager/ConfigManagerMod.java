package com.configmanager;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

@Mod(ConfigManagerMod.MODID)
public class ConfigManagerMod {
    public static final String MODID = "configmanager";
    static final Logger LOGGER = LogUtils.getLogger();

    public ConfigManagerMod() {
        // 同步 config 目录
        syncConfigs("config-manager", "config", "ConfigManager");
        // 同步 defaultconfigs 目录
        syncConfigs("default-config-manager", "defaultconfigs", "DefaultConfigManager");
    }

    /**
     * 同步指定目录的配置文件。
     *
     * @param sourceSubDir kubejs 下的源子目录名（如 "config-manager"）
     * @param targetSubDir 游戏根目录下的目标子目录名（如 "config" 或 "defaultconfigs"）
     * @param tag          日志标签
     */
    private void syncConfigs(String sourceSubDir, String targetSubDir, String tag) {
        Path gameDir = FMLPaths.GAMEDIR.get();
        Path kubejsConfigDir = gameDir.resolve("kubejs").resolve(sourceSubDir);
        Path targetConfigDir = gameDir.resolve(targetSubDir);

        // 确保 kubejs/<sourceSubDir> 文件夹存在
        if (!Files.isDirectory(kubejsConfigDir)) {
            try {
                Files.createDirectories(kubejsConfigDir);
                LOGGER.info("[{}] Created kubejs/{}/", tag, sourceSubDir);
                return;
            } catch (IOException e) {
                LOGGER.error("[{}] Failed to create kubejs/{}/", tag, sourceSubDir, e);
                return;
            }
        }

        // 每次启动都无条件覆盖，不再读取或比较 version.json
        LOGGER.info("[{}] Syncing {} from kubejs/{}", tag, targetSubDir, sourceSubDir);
        copyConfigFiles(kubejsConfigDir, targetConfigDir, tag);
    }

    /**
     * 将源目录下的所有普通文件（保留相对路径）复制到目标目录。
     */
    private void copyConfigFiles(Path sourceDir, Path targetDir, String tag) {
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            LOGGER.error("[{}] Failed to create target directory", tag, e);
            return;
        }

        try (Stream<Path> files = Files.walk(sourceDir)) {
            files.filter(Files::isRegularFile).forEach(sourceFile -> {
                Path relativePath = sourceDir.relativize(sourceFile);
                Path targetFile = targetDir.resolve(relativePath);

                try {
                    Files.createDirectories(targetFile.getParent());
                    if (Files.exists(targetFile)) {
                        Files.copy(sourceFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
                        LOGGER.debug("[{}] Overwrote: {}", tag, relativePath);
                    } else {
                        Files.copy(sourceFile, targetFile);
                        LOGGER.debug("[{}] Created: {}", tag, relativePath);
                    }
                } catch (IOException e) {
                    LOGGER.error("[{}] Failed to copy {}: {}", tag, relativePath, e.getMessage());
                }
            });
            LOGGER.info("[{}] Sync completed", tag);
        } catch (IOException e) {
            LOGGER.error("[{}] Failed to walk source directory", tag, e);
        }
    }
}

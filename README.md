# KubeJS Config Manager

KubeJS 附加模组,用于管理配置文件的分发。每次游戏启动时,自动将 `kubejs/` 下的配置源目录覆盖同步到游戏根目录的 `config/` 与 `defaultconfigs/`。本mod由AI编写。

## 功能

- **config 同步**:将 `kubejs/config-manager/` 下的文件同步到 `config/`
- **defaultconfigs 同步**:将 `kubejs/default-config-manager/` 下的文件同步到 `defaultconfigs/`
- 两路同步互不干扰
- 每次启动都会尝试覆盖目标文件,不再读取或比较 `version.json`
- 目标文件不存在时直接新建复制,存在时才执行覆盖复制
- 内置 Mixin 配置插件会在所有普通 Mod 构造前完成同步,确保目标 Mod 在首次启动也读取最新配置

## 工作机制

模组在 Mixin 配置加载阶段先执行一次早期同步,普通 Mod 构造期再执行一次幂等同步作为兜底:

1. 若 `kubejs/<源目录>/` 不存在,自动创建空目录并跳过本次同步
2. 若源目录存在,立即将其中所有普通文件(保留相对路径结构)覆盖复制到目标目录
3. `version.json` 不再参与同步判断,仅作为普通文件原样复制

## 目录结构

```
游戏根目录/
├── kubejs/
│   ├── config-manager/          # config 同步源
│   │   └── ...任意配置文件/子目录
│   └── default-config-manager/  # defaultconfigs 同步源
│       └── ...任意默认配置文件/子目录
├── config/
│   └── ...覆盖后的配置文件
└── defaultconfigs/
    └── ...覆盖后的默认配置文件
```

## 使用方法

1. 在 `kubejs/config-manager/` 放置需要分发的 `config/` 配置文件
2. 在 `kubejs/default-config-manager/` 放置需要分发的 `defaultconfigs/` 默认配置文件
3. 启动游戏,模组会自动用源目录覆盖目标目录

## 日志说明

两路同步的日志分别以 `[ConfigManager]` 与 `[DefaultConfigManager]` 作为前缀,便于区分:

```
[ConfigManager] Syncing config from kubejs/config-manager
[ConfigManager] Sync completed
[DefaultConfigManager] Syncing defaultconfigs from kubejs/default-config-manager
[DefaultConfigManager] Sync completed
```

## 环境要求

- Minecraft 1.20.1
- Forge 47.x
- KubeJS 2001.6.4+

## 构建

```bash
./gradlew build
```

构建产物位于 `build/libs/`。

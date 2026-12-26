# Seasonal Blocks

A lightweight **client-side** Minecraft **26.3 Fabric** mod that retextures everyday blocks so your world follows the calendar: crafting tables, furnaces, oak doors and oak planks quietly change into festival or seasonal looks, and switch back on their own once the season is over.

![icon](icon.png)

## Download

- Latest release: [Releases](https://github.com/GangYiDan/seasonal-blocks/releases)
- File name: `seasonal-blocks-26.3-1.0.0.jar`

## Looks

| Look | Dates |
| --- | --- |
| Christmas | Dec 24 – Dec 26 |
| Halloween | Oct 24 – Nov 2 |
| Lunar New Year | 3 days before to 14 days after Chinese New Year (2026-2040 table) |
| Valentine's | Feb 7 – Feb 14 |
| Spring | Mar – May |
| Summer | Jun – Aug |
| Autumn | Sep – Nov |
| Winter | rest of the year |

Everything else uses vanilla textures.

## Usage

1. Drop the jar into `mods` and start the game with Fabric Loader + Fabric API.
2. The look is applied automatically on startup, based on your system date.
3. Open the pause menu (ESC) and click **Seasonal Blocks** to pick any of the 9 looks by hand, or press **Reset to vanilla blocks** / **Reset to today's look**.

Manual choices are stored in `config/seasonalblocks.txt`; deleting that file returns the mod to automatic mode.

## Requirements

- Minecraft 26.3, Fabric Loader 0.16+, Fabric API (screen-api, lifecycle-events)
- Client side only — safe on vanilla servers, no server installation needed

## Notes

- Textures are written into `resourcepacks/SeasonalBlocks/` at runtime and enabled automatically, so no resource pack handling is needed.
- Pure resource-level retexture: no blocks, items or mechanics are added; it will not break worlds or servers.

## 中文说明

一个轻量的 **纯客户端** Minecraft **26.3 Fabric** 模组：让工作台、熔炉、橡木门和橡木木板的外观跟着日历走，节日和四季自动切换，过季自动还原。

### 外观与日期

- 圣诞：12/24–12/26；万圣节：10/24–11/2；春节：农历正月初一前 3 天到后 14 天（2026–2040 内置表）
- 情人节：2/7–2/14；春 3–5 月；夏 6–8 月；秋 9–11 月；其余时间为冬季

### 使用方法

把 jar 放进 `mods`，用 Fabric Loader + Fabric API 启动即可，启动时按系统日期自动套用。按 ESC 打开暂停菜单，点「四季方块」可以手动选 9 种外观，或点「复原为原版方块」「复原为当前节日方块」。手动选择会写进 `config/seasonalblocks.txt`，删掉该文件即恢复自动模式。

纯客户端、纯贴图替换，不加方块也不改机制，装在客户端即可，进原版服务器也不会出问题。

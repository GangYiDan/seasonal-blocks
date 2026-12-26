package jikui.seasonalblocks;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.List;

/** 负责：日期判断、把方块贴图写进运行期资源包、切换与重载。 */
public final class VariantManager {

    public static final String PACK_ID = "file/SeasonalBlocks";
    private static final String PACK_DIR = "SeasonalBlocks";

    public static final List<String> VARIANTS = List.of(
            "vanilla", "christmas", "halloween", "cny", "valentine", "spring", "summer", "autumn", "winter");

    /** 覆盖的原版方块贴图（相对 assets/minecraft/textures/）。 */
    private static final String[] TEXTURES = {
            "block/crafting_table_front.png",
            "block/crafting_table_side.png",
            "block/crafting_table_top.png",
            "block/furnace_front.png",
            "block/furnace_front_on.png",
            "block/furnace_side.png",
            "block/furnace_top.png",
            "block/oak_door_top.png",
            "block/oak_door_bottom.png",
            "block/oak_planks.png"
    };

    /** 春节（农历正月初一），2026-2040。 */
    private static final int[][] CNY = {
            {2026, 2, 17}, {2027, 2, 6}, {2028, 1, 26}, {2029, 2, 13}, {2030, 2, 3},
            {2031, 1, 23}, {2032, 2, 11}, {2033, 1, 31}, {2034, 2, 19}, {2035, 2, 8},
            {2036, 1, 28}, {2037, 2, 15}, {2038, 2, 4}, {2039, 1, 24}, {2040, 2, 12}
    };

    private static String current = "vanilla";

    private VariantManager() {
    }

    public static String current() {
        return current;
    }

    public static boolean isManual() {
        String f = readConfig();
        return f != null && !f.equals("auto");
    }

    // ---------- 日期判断 ----------

    public static String resolveForDate(LocalDate d) {
        MonthDay md = MonthDay.from(d);
        if (inRange(md, 12, 24, 12, 26)) {
            return "christmas";
        }
        if (inRange(md, 10, 24, 11, 2)) {
            return "halloween";
        }
        if (isChineseNewYear(d)) {
            return "cny";
        }
        if (inRange(md, 2, 7, 2, 14)) {
            return "valentine";
        }
        int m = d.getMonthValue();
        if (m >= 3 && m <= 5) {
            return "spring";
        }
        if (m >= 6 && m <= 8) {
            return "summer";
        }
        if (m >= 9 && m <= 11) {
            return "autumn";
        }
        return "winter";
    }

    private static boolean inRange(MonthDay md, int sm, int sd, int em, int ed) {
        MonthDay start = MonthDay.of(sm, sd);
        MonthDay end = MonthDay.of(em, ed);
        if (start.isAfter(end)) {
            return !md.isBefore(start) || !md.isAfter(end);
        }
        return !md.isBefore(start) && !md.isAfter(end);
    }

    private static boolean isChineseNewYear(LocalDate d) {
        for (int[] c : CNY) {
            LocalDate cny = LocalDate.of(c[0], c[1], c[2]);
            if (!d.isBefore(cny.minusDays(3)) && !d.isAfter(cny.plusDays(14))) {
                return true;
            }
        }
        return false;
    }

    // ---------- 配置 ----------

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("seasonalblocks.txt");
    }

    /** 读取 force 值；无配置或 auto 返回 null。 */
    public static String readConfig() {
        try {
            Path p = configPath();
            if (!Files.exists(p)) {
                return null;
            }
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.startsWith("force=")) {
                    String v = line.substring(6).trim();
                    return v.isEmpty() ? null : v;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static void writeConfig(String value) {
        try {
            Files.createDirectories(configPath().getParent());
            Files.writeString(configPath(), "force=" + value + "\n", StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.out.println("[seasonalblocks] 写配置失败: " + e);
        }
    }

    // ---------- 资源包写入 ----------

    private static Path packRoot() {
        return Minecraft.getInstance().getResourcePackDirectory().resolve(PACK_DIR);
    }

    private static void writeFromJar(String variant, String relPath, Path target) throws Exception {
        String res = "/packs/" + variant + "/assets/minecraft/" + relPath;
        try (InputStream in = VariantManager.class.getResourceAsStream(res)) {
            if (in == null) {
                throw new IllegalStateException("模组内缺少资源: " + res);
            }
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** 把某个 variant 的贴图写进资源包目录（不重载）。 */
    public static void writeVariant(String variant) throws Exception {
        Path root = packRoot();
        Files.createDirectories(root);
        for (String tex : TEXTURES) {
            writeFromJar(variant, "textures/" + tex, root.resolve("assets/minecraft/textures/" + tex));
        }
        try (InputStream in = VariantManager.class.getResourceAsStream("/packs/" + variant + "/pack.mcmeta")) {
            if (in == null) {
                throw new IllegalStateException("模组内缺少 pack.mcmeta: " + variant);
            }
            Files.copy(in, root.resolve("pack.mcmeta"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** 确保运行期包在游戏里处于启用状态。 */
    public static void ensurePackEnabled() {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        if (!repo.getSelectedIds().contains(PACK_ID)) {
            repo.addPack(PACK_ID);
            mc.options.updateResourcePacks(repo);
        }
    }

    // ---------- 对外动作 ----------

    /** 启动时调用：按配置或日期写入贴图并确保包启用。 */
    public static void applyOnStartup() {
        String forced = readConfig();
        String variant = (forced == null || forced.equals("auto"))
                ? resolveForDate(LocalDate.now())
                : forced;
        try {
            writeVariant(variant);
            current = variant;
            ensurePackEnabled();
            Minecraft.getInstance().reloadResourcePacks();
        } catch (Exception e) {
            System.out.println("[seasonalblocks] 启动写入失败: " + e);
        }
    }

    /** 手动切换：写贴图 + 记配置 + 重载资源。 */
    public static void apply(String variant, boolean manual) {
        try {
            writeVariant(variant);
            current = variant;
            writeConfig(manual ? variant : "auto");
            ensurePackEnabled();
            Minecraft.getInstance().reloadResourcePacks();
        } catch (Exception e) {
            System.out.println("[seasonalblocks] 切换失败: " + e);
        }
    }

    /** 复原为当前节日（按系统时间）。 */
    public static void resetToCurrentFestival() {
        apply(resolveForDate(LocalDate.now()), false);
    }

    /** 复原为原版方块。 */
    public static void resetToVanilla() {
        apply("vanilla", true);
    }
}

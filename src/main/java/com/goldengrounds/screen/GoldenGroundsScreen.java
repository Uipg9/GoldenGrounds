package com.goldengrounds.screen;

import com.pocketuicore.animation.AnimationTicker;
import com.pocketuicore.animation.AnimationTicker.EasingType;
import com.pocketuicore.component.*;
import com.pocketuicore.controller.ControllerHandler;
import com.pocketuicore.data.ObservableState;
import com.pocketuicore.render.ProceduralRenderer;
import com.pocketuicore.screen.ScreenShakeHelper;
import com.pocketuicore.screen.ScreenTintManager;
import com.pocketuicore.sound.UISoundManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.nio.file.*;
import java.util.Random;

/**
 * GoldenGroundsScreen — Main hub screen with Farm, Mine, and Trade tabs.
 *
 * A comprehensive economy/simulation mod built on PocketUICore v1.9.0.
 * Features procedural dark-themed UI, controller support, sound effects,
 * screen shake, haptic feedback, floating text notifications, and
 * reactive state binding.
 *
 * PocketUICore APIs exercised:
 *   DarkPanel, TextLabel, HoverButton, PercentageBar, FocusManager,
 *   AnimationTicker, ObservableState, ControllerHandler, UISoundManager,
 *   ScreenShakeHelper, ScreenTintManager, FloatingText, ProceduralRenderer
 */
public class GoldenGroundsScreen extends Screen {

    // ═══════════════════════════════════════════════════════════════════
    //  COLOUR PALETTE — GitHub-dark inspired
    // ═══════════════════════════════════════════════════════════════════
    private static final int BG             = 0xE60D1117;
    private static final int BORDER         = 0xFF1B2028;
    private static final int STATS_BG       = 0xFF161B22;
    private static final int ACCENT_GREEN   = 0xFF238636;
    private static final int ACCENT_GREEN_H = 0xFF2EA043;
    private static final int ACCENT_GREEN_P = 0xFF196C2E;
    private static final int ACCENT_BLUE    = 0xFF58A6FF;
    private static final int ACCENT_BLUE_H  = 0xFF79C0FF;
    private static final int ACCENT_BLUE_P  = 0xFF388BFD;
    private static final int ACCENT_GOLD    = 0xFFD29922;
    private static final int ACCENT_GOLD_H  = 0xFFE3B341;
    private static final int ACCENT_GOLD_P  = 0xFFBB8009;
    private static final int ACCENT_PURPLE  = 0xFF8957E5;
    private static final int ACCENT_PURPLE_H= 0xFFA371F7;
    private static final int ACCENT_PURPLE_P= 0xFF6E40C9;
    private static final int ACCENT_RED     = 0xFFDA3633;
    private static final int ACCENT_RED_H   = 0xFFF85149;
    private static final int ACCENT_RED_P   = 0xFFB62324;
    private static final int ACCENT_ORANGE  = 0xFFD18616;
    private static final int ACCENT_COPPER  = 0xFFB87333;
    private static final int BTN_NORMAL     = 0xFF161B22;
    private static final int BTN_HOVER      = 0xFF21262D;
    private static final int BTN_PRESS      = 0xFF0D1117;
    private static final int BTN_RED        = 0xFF8B2252;
    private static final int BTN_RED_H      = 0xFFA83264;
    private static final int BTN_RED_P      = 0xFF6B1A42;
    private static final int TEXT_PRIMARY   = 0xFFE6EDF3;
    private static final int TEXT_MUTED     = 0xFF8B949E;
    private static final int TEXT_DIM       = 0xFF484F58;
    private static final int BAR_TRACK      = 0xFF21262D;
    private static final int DIVIDER_COL    = 0xFF30363D;
    private static final int PLOT_EMPTY     = 0xFF30363D;
    private static final int PLOT_PLANTED   = 0xFF1B3826;
    private static final int PLOT_READY     = 0xFF2E4A1B;
    private static final int MINE_IDLE      = 0xFF30363D;
    private static final int MINE_ACTIVE    = 0xFF1B2838;
    private static final int MINE_DONE      = 0xFF2E3A1B;

    // ═══════════════════════════════════════════════════════════════════
    //  CROP DATA — 8 crop types
    // ═══════════════════════════════════════════════════════════════════
    private static final int NUM_CROPS = 8;
    private static final String[] CROP_NAMES   = {"Wheat","Carrot","Potato","Beetroot","Melon","Pumpkin","Cocoa","Sugar Cane"};
    private static final String[] CROP_SYMBOLS = {"\u2592","\u25C6","\u25CF","\u2666","\u25A0","\u25B2","\u25D0","\u2502"};
    private static final int[]    CROP_COLORS  = {0xFFDBA53A,0xFFE8832A,0xFFD4A760,0xFF9B2335,0xFF5DAE5C,0xFFD9781A,0xFF6B3E26,0xFF7EC850};
    private static final float[]  GROW_SPEEDS  = {0.10f,0.08f,0.07f,0.05f,0.04f,0.03f,0.035f,0.09f};
    private static final int[]    CROP_COSTS   = {3,4,4,6,8,10,12,5};
    private static final int[]    REWARD_MIN   = {6,8,8,12,16,20,25,10};
    private static final int[]    REWARD_MAX   = {14,16,18,22,28,35,40,20};
    @SuppressWarnings("deprecation")
    private static final net.minecraft.item.Item[] CROP_ITEMS = {
        Items.WHEAT, Items.CARROT, Items.POTATO, Items.BEETROOT,
        Items.MELON_SLICE, Items.PUMPKIN, Items.COCOA_BEANS, Items.SUGAR_CANE
    };

    // Season durations (ticks): Spring=40s Summer=40s Autumn=30s Winter=20s
    private static final int[] SEASON_TICKS = {800, 800, 600, 400};
    private static final String[] SEASONS    = {"Spring", "Summer", "Autumn", "Winter"};
    private static final float[]  SEASON_MULT = {1.2f, 1.5f, 0.8f, 0.4f};

    // ═══════════════════════════════════════════════════════════════════
    //  ORE DATA — 6 ore types
    // ═══════════════════════════════════════════════════════════════════
    private static final int NUM_ORES = 6;
    private static final String[] ORE_NAMES   = {"Coal","Iron","Copper","Gold","Diamond","Emerald"};
    private static final String[] ORE_SYMBOLS = {"\u2B24","\u25C8","\u25CE","\u2B50","\u2666","\u25C7"};
    private static final int[]    ORE_COLORS  = {0xFF404040,0xFFBBBBBB,0xFFB87333,0xFFD29922,0xFF4CE0E0,0xFF50C878};
    private static final int[]    MINE_COSTS  = {5,10,8,20,50,40};
    private static final float[]  MINE_SPEEDS = {0.08f,0.05f,0.06f,0.03f,0.015f,0.02f};
    private static final int[]    ORE_REWARD_MIN = {2,3,3,5,8,7};
    private static final int[]    ORE_REWARD_MAX = {5,6,5,10,15,12};
    private static final int[]    ORE_MIN_DEPTH  = {1,1,1,2,3,3};
    @SuppressWarnings("deprecation")
    private static final net.minecraft.item.Item[] ORE_ITEMS = {
        Items.COAL, Items.RAW_IRON, Items.RAW_COPPER, Items.RAW_GOLD,
        Items.DIAMOND, Items.EMERALD
    };

    // ═══════════════════════════════════════════════════════════════════
    //  VILLAGER DATA — 6 virtual traders
    // ═══════════════════════════════════════════════════════════════════
    private static final int NUM_VILLAGERS = 6;
    private static final String[] VILLAGER_NAMES = {"Farmer Hank","Smith Bron","Scholar Elara","Merchant Rosa","Alchemist Zeph","Jeweler Gem"};
    private static final String[] VILLAGER_ICONS = {"\u2618","\u2692","\u270E","\u2696","\u2697","\u2B50"};
    private static final int[]    VILLAGER_COLORS = {ACCENT_GREEN,0xFFBBBBBB,ACCENT_BLUE,ACCENT_GOLD,ACCENT_PURPLE,0xFF50C878};

    // Trade definitions: each villager has 3 trades [item, cost, category]
    // Category: 0=buy(player gets item), 1=sell(player gives item for gold)
    private static final String[][] TRADE_NAMES = {
        {"Hay Bale","Golden Carrots","Bread"},
        {"Iron Sword","Shield","Anvil"},
        {"Book","Ench. Book","Name Tag"},
        {"Saddle","Compass","Clock"},
        {"Healing Potion","Fire Resist","Strength"},
        {"Lapis Lazuli","Redstone","Glowstone"}
    };
    private static final int[][] TRADE_COSTS = {
        {8,15,5},
        {20,25,35},
        {10,30,20},
        {25,12,15},
        {18,22,28},
        {12,8,15}
    };
    @SuppressWarnings("deprecation")
    private static final net.minecraft.item.Item[][] TRADE_ITEMS = {
        {Items.HAY_BLOCK, Items.GOLDEN_CARROT, Items.BREAD},
        {Items.IRON_SWORD, Items.SHIELD, Items.ANVIL},
        {Items.BOOK, Items.ENCHANTED_BOOK, Items.NAME_TAG},
        {Items.SADDLE, Items.COMPASS, Items.CLOCK},
        {Items.POTION, Items.POTION, Items.POTION},
        {Items.LAPIS_LAZULI, Items.REDSTONE, Items.GLOWSTONE}
    };

    // ═══════════════════════════════════════════════════════════════════
    //  UPGRADE CONSTANTS
    // ═══════════════════════════════════════════════════════════════════
    private static final int MAX_UPG = 5;
    private static final int SOIL_BASE     = 25;
    private static final int IRRIGATE_BASE = 30;
    private static final int FERT_BASE     = 35;
    private static final int LUCKY_BASE    = 40;
    private static final int PICK_BASE     = 30;
    private static final int DEPTH_BASE    = 40;
    private static final int FINDER_BASE   = 35;
    private static final int PRESTIGE_HARVEST_REQ = 50;

    // ═══════════════════════════════════════════════════════════════════
    //  LAYOUT CONSTANTS
    // ═══════════════════════════════════════════════════════════════════
    private static final int PW = 440, PH = 320, PAD = 10;
    private static final int IW = PW - 2 * PAD; // 420
    private static final int NUM_PLOTS = 6;
    private static final int NUM_SHAFTS = 4;
    private static final int CELL_W = 130, CELL_H = 50, CELL_GAP = 4;
    private static final int SHAFT_W = 200, SHAFT_H = 28, SHAFT_GAP = 3;

    // Y offsets
    private static final int TITLE_DY   = 6;
    private static final int BAL_BG_DY  = 20;
    private static final int STATS_DY   = 24;
    private static final int TAB_DY     = 42;
    private static final int CONTENT_DY = 58;
    private static final int LOG_DY     = 270;

    // ═══════════════════════════════════════════════════════════════════
    //  PERSISTENT SAVE DATA (static singleton)
    // ═══════════════════════════════════════════════════════════════════
    static final class SaveData {
        // Economy
        int gold = 50;
        int totalGoldEarned = 0;
        int prestigeLevel = 0;

        // Farming
        float[] cropGrowth = new float[NUM_PLOTS];
        int[] cropType = new int[NUM_PLOTS];
        boolean[] watered = new boolean[NUM_PLOTS];
        int harvests = 0;
        int seasonIndex = 0;
        int seasonTicks = 0;
        int[] cropBank = new int[NUM_CROPS];
        int soilLevel = 0;
        int irrigationLevel = 0;
        int fertilizerLevel = 0;
        int luckyLevel = 0;
        boolean autoWater = false;
        boolean autoReplant = false;

        // Mining
        float[] mineProgress = new float[NUM_SHAFTS];
        int[] mineOreType = new int[NUM_SHAFTS];
        int[] mineDepth = new int[NUM_SHAFTS];
        int pickaxeLevel = 0;
        int maxDepthLevel = 0;
        int oreFinderLevel = 0;
        int[] oreBank = new int[NUM_ORES];
        int totalMined = 0;

        // Trading
        int[] villagerRep = new int[NUM_VILLAGERS];
        int totalTrades = 0;

        // Meta
        long lastClosedTime = 0;

        SaveData() {
            for (int i = 0; i < NUM_PLOTS; i++) cropType[i] = -1;
            for (int i = 0; i < NUM_SHAFTS; i++) { mineOreType[i] = -1; mineDepth[i] = 1; }
        }

        void saveToFile() {
            try {
                Path dir = MinecraftClient.getInstance().runDirectory.toPath();
                Path file = dir.resolve("goldengrounds_save.json");
                StringBuilder sb = new StringBuilder();
                sb.append("{\n");
                sb.append("  \"gold\": ").append(gold).append(",\n");
                sb.append("  \"totalGoldEarned\": ").append(totalGoldEarned).append(",\n");
                sb.append("  \"prestigeLevel\": ").append(prestigeLevel).append(",\n");
                sb.append("  \"harvests\": ").append(harvests).append(",\n");
                sb.append("  \"seasonIndex\": ").append(seasonIndex).append(",\n");
                sb.append("  \"seasonTicks\": ").append(seasonTicks).append(",\n");
                sb.append("  \"soilLevel\": ").append(soilLevel).append(",\n");
                sb.append("  \"irrigationLevel\": ").append(irrigationLevel).append(",\n");
                sb.append("  \"fertilizerLevel\": ").append(fertilizerLevel).append(",\n");
                sb.append("  \"luckyLevel\": ").append(luckyLevel).append(",\n");
                sb.append("  \"autoWater\": ").append(autoWater).append(",\n");
                sb.append("  \"autoReplant\": ").append(autoReplant).append(",\n");
                sb.append("  \"pickaxeLevel\": ").append(pickaxeLevel).append(",\n");
                sb.append("  \"maxDepthLevel\": ").append(maxDepthLevel).append(",\n");
                sb.append("  \"oreFinderLevel\": ").append(oreFinderLevel).append(",\n");
                sb.append("  \"totalMined\": ").append(totalMined).append(",\n");
                sb.append("  \"totalTrades\": ").append(totalTrades).append(",\n");
                sb.append("  \"lastClosedTime\": ").append(lastClosedTime).append(",\n");
                sb.append("  \"cropType\": [").append(intArr(cropType)).append("],\n");
                sb.append("  \"cropGrowth\": [").append(floatArr(cropGrowth)).append("],\n");
                sb.append("  \"watered\": [").append(boolArr(watered)).append("],\n");
                sb.append("  \"cropBank\": [").append(intArr(cropBank)).append("],\n");
                sb.append("  \"mineProgress\": [").append(floatArr(mineProgress)).append("],\n");
                sb.append("  \"mineOreType\": [").append(intArr(mineOreType)).append("],\n");
                sb.append("  \"mineDepth\": [").append(intArr(mineDepth)).append("],\n");
                sb.append("  \"oreBank\": [").append(intArr(oreBank)).append("],\n");
                sb.append("  \"villagerRep\": [").append(intArr(villagerRep)).append("]\n");
                sb.append("}");
                Files.writeString(file, sb.toString());
            } catch (Exception e) {
                System.err.println("[GoldenGrounds] Save failed: " + e.getMessage());
            }
        }

        boolean loadFromFile() {
            try {
                Path dir = MinecraftClient.getInstance().runDirectory.toPath();
                Path file = dir.resolve("goldengrounds_save.json");
                if (!Files.exists(file)) return false;
                String json = Files.readString(file);
                gold = readInt(json, "gold", 50);
                totalGoldEarned = readInt(json, "totalGoldEarned", 0);
                prestigeLevel = readInt(json, "prestigeLevel", 0);
                harvests = readInt(json, "harvests", 0);
                seasonIndex = readInt(json, "seasonIndex", 0);
                seasonTicks = readInt(json, "seasonTicks", 0);
                soilLevel = readInt(json, "soilLevel", 0);
                irrigationLevel = readInt(json, "irrigationLevel", 0);
                fertilizerLevel = readInt(json, "fertilizerLevel", 0);
                luckyLevel = readInt(json, "luckyLevel", 0);
                autoWater = readBool(json, "autoWater", false);
                autoReplant = readBool(json, "autoReplant", false);
                pickaxeLevel = readInt(json, "pickaxeLevel", 0);
                maxDepthLevel = readInt(json, "maxDepthLevel", 0);
                oreFinderLevel = readInt(json, "oreFinderLevel", 0);
                totalMined = readInt(json, "totalMined", 0);
                totalTrades = readInt(json, "totalTrades", 0);
                lastClosedTime = readLong(json, "lastClosedTime", 0);
                readIntArray(json, "cropType", cropType);
                readFloatArray(json, "cropGrowth", cropGrowth);
                readBoolArray(json, "watered", watered);
                readIntArray(json, "cropBank", cropBank);
                readFloatArray(json, "mineProgress", mineProgress);
                readIntArray(json, "mineOreType", mineOreType);
                readIntArray(json, "mineDepth", mineDepth);
                readIntArray(json, "oreBank", oreBank);
                readIntArray(json, "villagerRep", villagerRep);
                return true;
            } catch (Exception e) {
                System.err.println("[GoldenGrounds] Load failed: " + e.getMessage());
                return false;
            }
        }

        // ── JSON helpers ─────────────────────────────────────────────
        private static String intArr(int[] a) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < a.length; i++) { if (i > 0) s.append(","); s.append(a[i]); }
            return s.toString();
        }
        private static String floatArr(float[] a) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < a.length; i++) { if (i > 0) s.append(","); s.append(a[i]); }
            return s.toString();
        }
        private static String boolArr(boolean[] a) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < a.length; i++) { if (i > 0) s.append(","); s.append(a[i]); }
            return s.toString();
        }
        static int readInt(String json, String key, int def) {
            String pat = "\"" + key + "\": ";
            int idx = json.indexOf(pat);
            if (idx < 0) return def;
            int start = idx + pat.length();
            int end = start;
            while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) end++;
            try { return Integer.parseInt(json.substring(start, end)); } catch (Exception e) { return def; }
        }
        static long readLong(String json, String key, long def) {
            String pat = "\"" + key + "\": ";
            int idx = json.indexOf(pat);
            if (idx < 0) return def;
            int start = idx + pat.length();
            int end = start;
            while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) end++;
            try { return Long.parseLong(json.substring(start, end)); } catch (Exception e) { return def; }
        }
        static boolean readBool(String json, String key, boolean def) {
            String pat = "\"" + key + "\": ";
            int idx = json.indexOf(pat);
            if (idx < 0) return def;
            return json.regionMatches(idx + pat.length(), "true", 0, 4);
        }
        static float readFloat(String json, String key, float def) {
            String pat = "\"" + key + "\": ";
            int idx = json.indexOf(pat);
            if (idx < 0) return def;
            int start = idx + pat.length();
            int end = start;
            while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.' || json.charAt(end) == '-')) end++;
            try { return Float.parseFloat(json.substring(start, end)); } catch (Exception e) { return def; }
        }
        static void readIntArray(String json, String key, int[] out) {
            String pat = "\"" + key + "\": [";
            int idx = json.indexOf(pat);
            if (idx < 0) return;
            int start = idx + pat.length();
            int end = json.indexOf(']', start);
            if (end < 0) return;
            String[] parts = json.substring(start, end).split(",");
            for (int i = 0; i < Math.min(parts.length, out.length); i++) {
                try { out[i] = Integer.parseInt(parts[i].trim()); } catch (Exception ignored) {}
            }
        }
        static void readFloatArray(String json, String key, float[] out) {
            String pat = "\"" + key + "\": [";
            int idx = json.indexOf(pat);
            if (idx < 0) return;
            int start = idx + pat.length();
            int end = json.indexOf(']', start);
            if (end < 0) return;
            String[] parts = json.substring(start, end).split(",");
            for (int i = 0; i < Math.min(parts.length, out.length); i++) {
                try { out[i] = Float.parseFloat(parts[i].trim()); } catch (Exception ignored) {}
            }
        }
        static void readBoolArray(String json, String key, boolean[] out) {
            String pat = "\"" + key + "\": [";
            int idx = json.indexOf(pat);
            if (idx < 0) return;
            int start = idx + pat.length();
            int end = json.indexOf(']', start);
            if (end < 0) return;
            String[] parts = json.substring(start, end).split(",");
            for (int i = 0; i < Math.min(parts.length, out.length); i++) {
                out[i] = "true".equals(parts[i].trim());
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  SINGLETON STATE
    // ═══════════════════════════════════════════════════════════════════
    private static SaveData saveData;
    private static int offscreenTicks = 0;

    // ═══════════════════════════════════════════════════════════════════
    //  INSTANCE STATE
    // ═══════════════════════════════════════════════════════════════════
    private int activeTab = 0; // 0=Farm, 1=Mine, 2=Trade
    private int selectedPlot = 0;
    private int selectedShaft = 0;
    private int selectedVillager = 0;
    private boolean cropPickerMode = false;
    private boolean orePickerMode = false;
    private boolean shopMode = false;
    private int shopPage = 0; // 0=Farm upgrades, 1=Mine upgrades, 2=Specials
    private int tickCounter = 0;
    private int px, py; // panel origin

    // Reactive state
    private ObservableState<Integer> goldState;
    private ObservableState<String> seasonState;
    private ObservableState<Integer> harvestState;

    // Services
    private ScreenShakeHelper shakeHelper;
    private ScreenTintManager tintManager;

    // ═══════════════════════════════════════════════════════════════════
    //  UI COMPONENTS
    // ═══════════════════════════════════════════════════════════════════
    private DarkPanel root;
    private TextLabel goldLabel, seasonLabel, harvestLabel, infoLabel;

    // Tab buttons
    private HoverButton tabFarmBtn, tabMineBtn, tabTradeBtn;

    // ── Farm components ──
    private final DarkPanel[] plotCells     = new DarkPanel[NUM_PLOTS];
    private final TextLabel[] plotLabels    = new TextLabel[NUM_PLOTS];
    private final PercentageBar[] growthBars = new PercentageBar[NUM_PLOTS];
    private HoverButton farmPlantBtn, farmWaterBtn, farmHarvestBtn, farmShopBtn;
    private final HoverButton[] cropPickBtns = new HoverButton[NUM_CROPS];
    private HoverButton cancelPickBtn;

    // ── Mine components ──
    private final DarkPanel[] shaftCells    = new DarkPanel[NUM_SHAFTS];
    private final TextLabel[] shaftLabels   = new TextLabel[NUM_SHAFTS];
    private final PercentageBar[] mineBars  = new PercentageBar[NUM_SHAFTS];
    private HoverButton mineStartBtn, mineCollectBtn, mineShopBtn, mineDepthBtn;
    private final HoverButton[] orePickBtns = new HoverButton[NUM_ORES];
    private HoverButton cancelOreBtn;

    // ── Trade components ──
    private final DarkPanel[] villagerCards   = new DarkPanel[NUM_VILLAGERS];
    private final TextLabel[] villagerLabels  = new TextLabel[NUM_VILLAGERS];
    private final HoverButton[][] tradeBtns  = new HoverButton[NUM_VILLAGERS][3];

    // ── Shop components ──
    private HoverButton[] shopBtns = new HoverButton[9];
    private HoverButton shopPrevBtn, shopNextBtn, shopCancelBtn;
    private TextLabel shopPageLabel;

    // ── Close button ──
    private HoverButton closeBtn;

    // ── Activity log ──
    private static final int LOG_MAX = 5;
    private final String[] logText = new String[LOG_MAX];
    private final int[] logColor = new int[LOG_MAX];
    private int logCount = 0;

    // ── Cell positions for hover/click ──
    private final int[] cellXPos = new int[NUM_PLOTS];
    private final int[] cellYPos = new int[NUM_PLOTS];
    private final int[] shaftXPos = new int[NUM_SHAFTS];
    private final int[] shaftYPos = new int[NUM_SHAFTS];

    private final Random rng = new Random();

    // ═══════════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ═══════════════════════════════════════════════════════════════════
    public GoldenGroundsScreen() {
        super(Text.literal("Golden Grounds"));

        if (saveData == null) {
            saveData = new SaveData();
            if (!saveData.loadFromFile()) {
                System.out.println("[GoldenGrounds] No save found, starting fresh.");
            } else {
                System.out.println("[GoldenGrounds] Save loaded from disk!");
            }
        }

        catchUpOfflineGrowth();

        goldState    = ObservableState.of(saveData.gold);
        seasonState  = ObservableState.of(SEASONS[saveData.seasonIndex]);
        harvestState = ObservableState.of(saveData.harvests);

        shakeHelper  = new ScreenShakeHelper();
        tintManager  = new ScreenTintManager();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  INIT — Build the full UI tree
    // ═══════════════════════════════════════════════════════════════════
    @Override
    protected void init() {
        super.init();

        px = (this.width  - PW) / 2;
        py = (this.height - PH) / 2;
        int cx = px + PAD;

        AnimationTicker anim = AnimationTicker.getInstance();
        FocusManager fm = FocusManager.getInstance();
        fm.clear();
        fm.clearFocusChangeListeners();

        // Enable controller support
        ControllerHandler ch = ControllerHandler.getInstance();
        ch.enable();

        // ── Root panel ───────────────────────────────────────────────
        root = new DarkPanel(px, py, PW, PH);
        root.setBackgroundColor(BG);
        root.setBorderColor(BORDER);
        root.setCornerRadius(8);
        root.setDrawBorder(true);
        root.setDrawShadow(true);
        ch.setScrollTarget(root);

        // ── Title ────────────────────────────────────────────────────
        String titleStr = "\u2B50 Golden Grounds \u2B50";
        if (saveData.prestigeLevel > 0) titleStr += " \u2605\u00D7" + saveData.prestigeLevel;
        root.addChild(new TextLabel(cx, py + TITLE_DY, IW, 12,
                Text.literal(titleStr).formatted(Formatting.GOLD),
                ACCENT_GOLD, TextLabel.Align.CENTER, 1.0f));

        // ── Stats background ─────────────────────────────────────────
        DarkPanel statsBg = new DarkPanel(cx, py + BAL_BG_DY, IW, 18);
        statsBg.setBackgroundColor(STATS_BG);
        statsBg.setCornerRadius(4);
        statsBg.setDrawBorder(true);
        statsBg.setBorderColor(0xFF1E2530);
        statsBg.setDrawShadow(false);
        root.addChild(statsBg);

        int third = IW / 3;
        goldLabel = new TextLabel(cx + 6, py + STATS_DY, third - 8, 12,
                "\u2B50 " + saveData.gold + " Gold", ACCENT_GOLD, TextLabel.Align.LEFT, 0.9f);
        seasonLabel = new TextLabel(cx + third, py + STATS_DY, third, 12,
                seasonSymbol() + " " + SEASONS[saveData.seasonIndex],
                seasonColor(), TextLabel.Align.CENTER, 0.8f);
        harvestLabel = new TextLabel(cx + third * 2, py + STATS_DY, third - 6, 12,
                "\u2714 " + saveData.harvests + " harvested", TEXT_MUTED, TextLabel.Align.RIGHT, 0.8f);
        root.addChild(goldLabel);
        root.addChild(seasonLabel);
        root.addChild(harvestLabel);

        // ── Reactive listeners ───────────────────────────────────────
        goldState.addListener(g -> {
            goldLabel.setText("\u2B50 " + g + " Gold");
            anim.start("gold_flash", 0f, 1f, 500, EasingType.EASE_OUT);
        });
        seasonState.addListener(s -> {
            seasonLabel.setText(seasonSymbol() + " " + s);
            seasonLabel.setColor(seasonColor());
        });
        harvestState.addListener(h ->
            harvestLabel.setText("\u2714 " + h + " harvested")
        );

        // ── Tab buttons ──────────────────────────────────────────────
        int tabW = 70, tabGap = 4;
        int tabRowW = 3 * tabW + 2 * tabGap;
        int tabX0 = cx + (IW - tabRowW) / 2;

        tabFarmBtn = new HoverButton(tabX0, py + TAB_DY, tabW, 14,
                "\u2618 Farm", () -> switchTab(0),
                ACCENT_GREEN, ACCENT_GREEN_H, ACCENT_GREEN_P, TEXT_PRIMARY, 3);
        tabMineBtn = new HoverButton(tabX0 + tabW + tabGap, py + TAB_DY, tabW, 14,
                "\u26CF Mine", () -> switchTab(1),
                ACCENT_BLUE, ACCENT_BLUE_H, ACCENT_BLUE_P, TEXT_PRIMARY, 3);
        tabTradeBtn = new HoverButton(tabX0 + 2 * (tabW + tabGap), py + TAB_DY, tabW, 14,
                "\u2696 Trade", () -> switchTab(2),
                ACCENT_PURPLE, ACCENT_PURPLE_H, ACCENT_PURPLE_P, TEXT_PRIMARY, 3);
        root.addChild(tabFarmBtn);
        root.addChild(tabMineBtn);
        root.addChild(tabTradeBtn);
        fm.register(tabFarmBtn);
        fm.register(tabMineBtn);
        fm.register(tabTradeBtn);

        // ── Info label (below content, above log) ─────────────────────
        infoLabel = new TextLabel(cx, py + LOG_DY - 14, IW, 10,
                "\u25B6 Welcome! Select a tab to begin.",
                TEXT_MUTED, TextLabel.Align.CENTER, 0.75f);
        root.addChild(infoLabel);

        // ── Close button (always visible) ────────────────────────────
        closeBtn = new HoverButton(px + PW - 24, py + 4, 18, 12,
                "\u2716", this::close,
                BTN_RED, BTN_RED_H, BTN_RED_P, TEXT_PRIMARY, 3);
        closeBtn.setTooltip("Close (Esc)");
        root.addChild(closeBtn);
        fm.register(closeBtn);

        // ── Build all tab content ────────────────────────────────────
        initFarmTab(cx);
        initMineTab(cx);
        initTradeTab(cx);
        initShopUI(cx);

        // ── Focus listener for audio cue ─────────────────────────────
        fm.addFocusChangeListener((prev, next) -> {
            if (next != null) UISoundManager.playSelect();
        });
        fm.focusFirst();

        // ── Entrance animation ───────────────────────────────────────
        anim.start("gg_open", 0f, 1f, 400, EasingType.EASE_OUT_BACK);

        // ── Welcome log ──────────────────────────────────────────────
        if (saveData.harvests > 0 || saveData.gold != 50) {
            addLog("\u2618 Welcome back! " + saveData.gold + "g, " +
                    saveData.harvests + " harvests, " + saveData.totalMined + " mined", ACCENT_GOLD);
        } else {
            addLog("\u2B50 Welcome to Golden Grounds!", ACCENT_GOLD);
            addLog("Farm crops, mine ores, trade with villagers!", TEXT_MUTED);
        }

        // Show initial tab
        switchTab(activeTab);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  FARM TAB INIT
    // ═══════════════════════════════════════════════════════════════════
    private void initFarmTab(int cx) {
        int gridW = 3 * CELL_W + 2 * CELL_GAP;
        int gridOffset = (IW - gridW) / 2;
        int row1Y = py + CONTENT_DY;
        int row2Y = row1Y + CELL_H + CELL_GAP;

        for (int i = 0; i < NUM_PLOTS; i++) {
            int row = i / 3, col = i % 3;
            int cellX = cx + gridOffset + col * (CELL_W + CELL_GAP);
            int cellY = (row == 0) ? row1Y : row2Y;
            cellXPos[i] = cellX;
            cellYPos[i] = cellY;

            DarkPanel cell = new DarkPanel(cellX, cellY, CELL_W, CELL_H);
            cell.setBackgroundColor(PLOT_EMPTY);
            cell.setCornerRadius(5);
            cell.setDrawBorder(true);
            cell.setBorderColor(DIVIDER_COL);
            cell.setDrawShadow(false);
            cell.setTooltip("Plot " + (i + 1) + ": Empty");

            TextLabel lbl = new TextLabel(cellX + 4, cellY + 4, CELL_W - 8, 24,
                    "\u2022 Empty", TEXT_DIM, TextLabel.Align.CENTER, 0.85f);
            cell.addChild(lbl);

            PercentageBar bar = new PercentageBar(cellX + 5, cellY + 35, CELL_W - 10, 10, 0f);
            bar.setBarColor(ACCENT_GREEN);
            bar.setTrackColor(BAR_TRACK);
            bar.setCornerRadius(4);
            bar.setShowPercentage(false);
            bar.setEasingSpeed(0.06f);
            cell.addChild(bar);

            root.addChild(cell);
            plotCells[i] = cell;
            plotLabels[i] = lbl;
            growthBars[i] = bar;

            // Restore state
            if (saveData.cropType[i] >= 0) {
                updatePlotVisuals(i);
            }
        }

        // Action buttons row
        int actY = row2Y + CELL_H + 8;
        int actW = 62, actGap = 4;
        int actRowW = 4 * actW + 3 * actGap;
        int actX0 = cx + (IW - actRowW) / 2;

        farmPlantBtn = new HoverButton(actX0, actY, actW, 18,
                "\u2618 Plant", this::onFarmPlant,
                ACCENT_GREEN, ACCENT_GREEN_H, ACCENT_GREEN_P, TEXT_PRIMARY, 4);
        farmPlantBtn.setTooltip("Plant a crop on selected plot", "Costs gold");
        farmPlantBtn.setTooltipDelayMs(200);

        farmWaterBtn = new HoverButton(actX0 + actW + actGap, actY, actW, 18,
                "\u2602 Water", this::onFarmWater,
                ACCENT_BLUE, ACCENT_BLUE_H, ACCENT_BLUE_P, TEXT_PRIMARY, 4);
        farmWaterBtn.setTooltip("Water for 2\u00D7 growth speed");
        farmWaterBtn.setTooltipDelayMs(200);

        farmHarvestBtn = new HoverButton(actX0 + 2 * (actW + actGap), actY, actW, 18,
                "\u2B50 Harvest", this::onFarmHarvest,
                ACCENT_GOLD, ACCENT_GOLD_H, ACCENT_GOLD_P, TEXT_PRIMARY, 4);
        farmHarvestBtn.setTooltip("Harvest fully-grown crops for gold + items");
        farmHarvestBtn.setTooltipDelayMs(200);

        farmShopBtn = new HoverButton(actX0 + 3 * (actW + actGap), actY, actW, 18,
                "\u2B06 Shop", this::onShopOpen,
                ACCENT_PURPLE, ACCENT_PURPLE_H, ACCENT_PURPLE_P, TEXT_PRIMARY, 4);
        farmShopBtn.setTooltip("Buy upgrades with gold");
        farmShopBtn.setTooltipDelayMs(200);

        root.addChild(farmPlantBtn);
        root.addChild(farmWaterBtn);
        root.addChild(farmHarvestBtn);
        root.addChild(farmShopBtn);

        // Crop picker buttons (hidden until picker mode)
        int cpW = 44, cpGap = 3;
        int cpRowW = NUM_CROPS * cpW + (NUM_CROPS - 1) * cpGap + cpGap + 30;
        int cpX0 = cx + (IW - cpRowW) / 2;
        for (int i = 0; i < NUM_CROPS; i++) {
            final int idx = i;
            int btnC = ProceduralRenderer.darken(CROP_COLORS[i], 0.5f);
            cropPickBtns[i] = new HoverButton(cpX0 + i * (cpW + cpGap), actY, cpW, 18,
                    CROP_SYMBOLS[i] + CROP_COSTS[i] + "g", () -> plantCrop(idx),
                    btnC, CROP_COLORS[i], ProceduralRenderer.darken(CROP_COLORS[i], 0.3f), TEXT_PRIMARY, 3);
            cropPickBtns[i].setTooltip(CROP_NAMES[i] + " \u2014 " + CROP_COSTS[i] + "g",
                    "Reward: " + REWARD_MIN[i] + "-" + REWARD_MAX[i] + "g",
                    growthSpeedLabel(i));
            cropPickBtns[i].setVisible(false);
            root.addChild(cropPickBtns[i]);
        }
        cancelPickBtn = new HoverButton(cpX0 + NUM_CROPS * (cpW + cpGap), actY, 30, 18,
                "\u2716", () -> setCropPickerMode(false),
                BTN_RED, BTN_RED_H, BTN_RED_P, TEXT_PRIMARY, 3);
        cancelPickBtn.setVisible(false);
        root.addChild(cancelPickBtn);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MINE TAB INIT
    // ═══════════════════════════════════════════════════════════════════
    private void initMineTab(int cx) {
        int shaftX = cx + (IW - SHAFT_W) / 2;
        int baseY = py + CONTENT_DY;

        for (int i = 0; i < NUM_SHAFTS; i++) {
            int sy = baseY + i * (SHAFT_H + SHAFT_GAP);
            shaftXPos[i] = shaftX;
            shaftYPos[i] = sy;

            DarkPanel cell = new DarkPanel(shaftX, sy, SHAFT_W, SHAFT_H);
            cell.setBackgroundColor(MINE_IDLE);
            cell.setCornerRadius(5);
            cell.setDrawBorder(true);
            cell.setBorderColor(DIVIDER_COL);
            cell.setDrawShadow(false);
            cell.setVisible(false);

            TextLabel lbl = new TextLabel(shaftX + 4, sy + 3, SHAFT_W - 8, 12,
                    "Shaft " + (i + 1) + ": Idle", TEXT_DIM, TextLabel.Align.LEFT, 0.8f);
            cell.addChild(lbl);

            PercentageBar bar = new PercentageBar(shaftX + 5, sy + 17, SHAFT_W - 10, 8, 0f);
            bar.setBarColor(ACCENT_BLUE);
            bar.setTrackColor(BAR_TRACK);
            bar.setCornerRadius(3);
            bar.setShowPercentage(false);
            bar.setEasingSpeed(0.06f);
            cell.addChild(bar);

            root.addChild(cell);
            shaftCells[i] = cell;
            shaftLabels[i] = lbl;
            mineBars[i] = bar;

            if (saveData.mineOreType[i] >= 0) {
                updateShaftVisuals(i);
            }
        }

        int actY = baseY + NUM_SHAFTS * (SHAFT_H + SHAFT_GAP) + 6;
        int actW = 62, actGap = 4;
        int actRowW = 4 * actW + 3 * actGap;
        int actX0 = cx + (IW - actRowW) / 2;

        mineStartBtn = new HoverButton(actX0, actY, actW, 18,
                "\u26CF Mine", this::onMineStart,
                ACCENT_BLUE, ACCENT_BLUE_H, ACCENT_BLUE_P, TEXT_PRIMARY, 4);
        mineStartBtn.setTooltip("Start a mining expedition", "Select a shaft first");
        mineStartBtn.setVisible(false);

        mineCollectBtn = new HoverButton(actX0 + actW + actGap, actY, actW, 18,
                "\u2B50 Collect", this::onMineCollect,
                ACCENT_GOLD, ACCENT_GOLD_H, ACCENT_GOLD_P, TEXT_PRIMARY, 4);
        mineCollectBtn.setTooltip("Collect mined ores");
        mineCollectBtn.setVisible(false);

        mineDepthBtn = new HoverButton(actX0 + 2 * (actW + actGap), actY, actW, 18,
                "\u2193 Depth " + saveData.mineDepth[0], this::onMineDepthChange,
                ACCENT_COPPER, ProceduralRenderer.lighten(ACCENT_COPPER, 0.2f),
                ProceduralRenderer.darken(ACCENT_COPPER, 0.3f), TEXT_PRIMARY, 4);
        mineDepthBtn.setTooltip("Change mining depth", "Deeper = rarer ores, higher cost");
        mineDepthBtn.setVisible(false);

        mineShopBtn = new HoverButton(actX0 + 3 * (actW + actGap), actY, actW, 18,
                "\u2B06 Shop", this::onShopOpen,
                ACCENT_PURPLE, ACCENT_PURPLE_H, ACCENT_PURPLE_P, TEXT_PRIMARY, 4);
        mineShopBtn.setVisible(false);

        root.addChild(mineStartBtn);
        root.addChild(mineCollectBtn);
        root.addChild(mineDepthBtn);
        root.addChild(mineShopBtn);

        // Ore picker buttons
        int opW = 56, opGap = 3;
        int opRowW = NUM_ORES * opW + (NUM_ORES - 1) * opGap + opGap + 30;
        int opX0 = cx + (IW - opRowW) / 2;
        for (int i = 0; i < NUM_ORES; i++) {
            final int idx = i;
            int btnC = ProceduralRenderer.darken(ORE_COLORS[i], 0.5f);
            orePickBtns[i] = new HoverButton(opX0 + i * (opW + opGap), actY, opW, 18,
                    ORE_SYMBOLS[i] + " " + MINE_COSTS[i] + "g", () -> startMining(idx),
                    btnC, ORE_COLORS[i], ProceduralRenderer.darken(ORE_COLORS[i], 0.3f), TEXT_PRIMARY, 3);
            orePickBtns[i].setTooltip(ORE_NAMES[i] + " \u2014 " + MINE_COSTS[i] + "g",
                    "Yield: " + ORE_REWARD_MIN[i] + "-" + ORE_REWARD_MAX[i],
                    ORE_MIN_DEPTH[i] > 1 ? "Requires depth " + ORE_MIN_DEPTH[i] : "Any depth");
            orePickBtns[i].setVisible(false);
            root.addChild(orePickBtns[i]);
        }
        cancelOreBtn = new HoverButton(opX0 + NUM_ORES * (opW + opGap), actY, 30, 18,
                "\u2716", () -> setOrePickerMode(false),
                BTN_RED, BTN_RED_H, BTN_RED_P, TEXT_PRIMARY, 3);
        cancelOreBtn.setVisible(false);
        root.addChild(cancelOreBtn);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TRADE TAB INIT
    // ═══════════════════════════════════════════════════════════════════
    private void initTradeTab(int cx) {
        int cardW = 200, cardH = 60, cardGap = 4;
        int colW = cardW + cardGap;
        int baseY = py + CONTENT_DY;

        for (int v = 0; v < NUM_VILLAGERS; v++) {
            int col = v % 2;
            int row = v / 2;
            int cardX = cx + (IW - 2 * cardW - cardGap) / 2 + col * colW;
            int cardY = baseY + row * (cardH + cardGap);

            DarkPanel card = new DarkPanel(cardX, cardY, cardW, cardH);
            card.setBackgroundColor(0xFF161B22);
            card.setCornerRadius(5);
            card.setDrawBorder(true);
            card.setBorderColor(ProceduralRenderer.darken(VILLAGER_COLORS[v], 0.5f));
            card.setDrawShadow(false);
            card.setVisible(false);

            TextLabel nameLbl = new TextLabel(cardX + 4, cardY + 3, cardW - 8, 10,
                    VILLAGER_ICONS[v] + " " + VILLAGER_NAMES[v] +
                    " [\u2605" + saveData.villagerRep[v] + "]",
                    VILLAGER_COLORS[v], TextLabel.Align.LEFT, 0.75f);
            card.addChild(nameLbl);

            // 3 trade buttons per villager
            int tbW = 60, tbGap = 2;
            int tbY = cardY + 16;
            for (int t = 0; t < 3; t++) {
                final int vi = v, ti = t;
                int cost = getTradePrice(v, t);
                HoverButton tb = new HoverButton(
                        cardX + 4 + t * (tbW + tbGap), tbY, tbW, 16,
                        TRADE_NAMES[v][t], () -> executeTrade(vi, ti),
                        ProceduralRenderer.darken(VILLAGER_COLORS[v], 0.6f),
                        VILLAGER_COLORS[v],
                        ProceduralRenderer.darken(VILLAGER_COLORS[v], 0.3f),
                        TEXT_PRIMARY, 2);
                tb.setTooltip(TRADE_NAMES[v][t],
                        "Cost: " + cost + "g",
                        "Rep bonus: +1");
                tb.setTooltipDelayMs(200);
                card.addChild(tb);
                tradeBtns[v][t] = tb;
            }

            // Reputation bar under trades
            TextLabel repInfo = new TextLabel(cardX + 4, cardY + 36, cardW - 8, 12,
                    repDiscount(v), TEXT_DIM, TextLabel.Align.LEFT, 0.6f);
            card.addChild(repInfo);

            root.addChild(card);
            villagerCards[v] = card;
            villagerLabels[v] = nameLbl;
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  SHOP UI INIT
    // ═══════════════════════════════════════════════════════════════════
    private void initShopUI(int cx) {
        int shopY = py + CONTENT_DY + 10;
        int btnW = 120, btnH = 18, btnGap = 4;

        // Page 0: Farm upgrades
        shopBtns[0] = makeShopBtn(cx + 10, shopY, btnW, btnH,
                soilLabel(), () -> buyUpgrade("soil"), ACCENT_GREEN);
        shopBtns[1] = makeShopBtn(cx + 10 + btnW + btnGap, shopY, btnW, btnH,
                irrigLabel(), () -> buyUpgrade("irrigation"), ACCENT_BLUE);
        shopBtns[2] = makeShopBtn(cx + 10 + 2 * (btnW + btnGap), shopY, btnW, btnH,
                fertLabel(), () -> buyUpgrade("fertilizer"), ACCENT_GOLD);

        // Page 1: Mine upgrades
        shopBtns[3] = makeShopBtn(cx + 10, shopY, btnW, btnH,
                pickLabel(), () -> buyUpgrade("pickaxe"), ACCENT_BLUE);
        shopBtns[4] = makeShopBtn(cx + 10 + btnW + btnGap, shopY, btnW, btnH,
                depthLabel(), () -> buyUpgrade("depth"), ACCENT_COPPER);
        shopBtns[5] = makeShopBtn(cx + 10 + 2 * (btnW + btnGap), shopY, btnW, btnH,
                finderLabel(), () -> buyUpgrade("finder"), ACCENT_GREEN);

        // Page 2: Special upgrades
        shopBtns[6] = makeShopBtn(cx + 10, shopY, btnW, btnH,
                luckyLabel(), () -> buyUpgrade("lucky"), ACCENT_PURPLE);
        shopBtns[7] = makeShopBtn(cx + 10 + btnW + btnGap, shopY, btnW, btnH,
                saveData.autoWater ? "\u2714 Auto Water" : "\u2602 Auto Water " + 60 + "g",
                () -> buyUpgrade("autowater"), ACCENT_BLUE);
        shopBtns[8] = makeShopBtn(cx + 10 + 2 * (btnW + btnGap), shopY, btnW, btnH,
                saveData.autoReplant ? "\u2714 Auto Replant" : "\u2618 Auto Replant " + 80 + "g",
                () -> buyUpgrade("autoreplant"), ACCENT_GREEN);

        // Second row for each page
        int row2Y = shopY + btnH + btnGap;

        // Export buttons
        HoverButton exportCrops = makeShopBtn(cx + 10, row2Y, btnW, btnH,
                "\u2709 Export Crops", this::exportCrops, ACCENT_GOLD);
        shopBtns = java.util.Arrays.copyOf(shopBtns, 12);
        shopBtns[9] = exportCrops;

        HoverButton exportOres = makeShopBtn(cx + 10 + btnW + btnGap, row2Y, btnW, btnH,
                "\u2709 Export Ores", this::exportOres, ACCENT_BLUE);
        shopBtns[10] = exportOres;

        HoverButton prestigeBtn = makeShopBtn(cx + 10 + 2 * (btnW + btnGap), row2Y, btnW, btnH,
                "\u2605 Prestige", this::onPrestige, 0xFFB8860B);
        shopBtns[11] = prestigeBtn;

        for (HoverButton b : shopBtns) {
            if (b != null) { b.setVisible(false); root.addChild(b); }
        }

        // Nav buttons
        int navY = shopY + 2 * (btnH + btnGap) + 8;
        shopPrevBtn = new HoverButton(cx + IW / 2 - 80, navY, 30, 16,
                "\u25C0", this::prevShopPage,
                BTN_NORMAL, BTN_HOVER, BTN_PRESS, TEXT_MUTED, 3);
        shopNextBtn = new HoverButton(cx + IW / 2 + 50, navY, 30, 16,
                "\u25B6", this::nextShopPage,
                BTN_NORMAL, BTN_HOVER, BTN_PRESS, TEXT_MUTED, 3);
        shopCancelBtn = new HoverButton(cx + IW / 2 - 20, navY, 40, 16,
                "\u2716 Back", () -> setShopMode(false),
                BTN_RED, BTN_RED_H, BTN_RED_P, TEXT_PRIMARY, 3);
        shopPageLabel = new TextLabel(cx, navY + 18, IW, 8,
                "Page 1/3", TEXT_DIM, TextLabel.Align.CENTER, 0.65f);

        shopPrevBtn.setVisible(false); root.addChild(shopPrevBtn);
        shopNextBtn.setVisible(false); root.addChild(shopNextBtn);
        shopCancelBtn.setVisible(false); root.addChild(shopCancelBtn);
        shopPageLabel.setVisible(false); root.addChild(shopPageLabel);
    }

    private HoverButton makeShopBtn(int x, int y, int w, int h, String text, Runnable action, int color) {
        return new HoverButton(x, y, w, h, text, action,
                ProceduralRenderer.darken(color, 0.5f), color,
                ProceduralRenderer.darken(color, 0.3f), TEXT_PRIMARY, 3);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TAB SWITCHING
    // ═══════════════════════════════════════════════════════════════════
    private void switchTab(int tab) {
        if (shopMode) setShopMode(false);
        if (cropPickerMode) setCropPickerMode(false);
        if (orePickerMode) setOrePickerMode(false);

        activeTab = tab;

        // Farm visibility
        boolean farm = (tab == 0);
        for (int i = 0; i < NUM_PLOTS; i++) {
            plotCells[i].setVisible(farm);
            plotLabels[i].setVisible(farm);
            growthBars[i].setVisible(farm);
        }
        farmPlantBtn.setVisible(farm); farmPlantBtn.setEnabled(farm);
        farmWaterBtn.setVisible(farm); farmWaterBtn.setEnabled(farm);
        farmHarvestBtn.setVisible(farm); farmHarvestBtn.setEnabled(farm);
        farmShopBtn.setVisible(farm); farmShopBtn.setEnabled(farm);

        // Mine visibility
        boolean mine = (tab == 1);
        for (int i = 0; i < NUM_SHAFTS; i++) {
            shaftCells[i].setVisible(mine);
        }
        mineStartBtn.setVisible(mine); mineStartBtn.setEnabled(mine);
        mineCollectBtn.setVisible(mine); mineCollectBtn.setEnabled(mine);
        mineDepthBtn.setVisible(mine); mineDepthBtn.setEnabled(mine);
        mineShopBtn.setVisible(mine); mineShopBtn.setEnabled(mine);

        // Trade visibility
        boolean trade = (tab == 2);
        for (int v = 0; v < NUM_VILLAGERS; v++) {
            villagerCards[v].setVisible(trade);
        }

        // Register focus for current tab
        FocusManager fm = FocusManager.getInstance();
        if (farm) {
            fm.register(farmPlantBtn);
            fm.register(farmWaterBtn);
            fm.register(farmHarvestBtn);
            fm.register(farmShopBtn);
        }
        if (mine) {
            fm.register(mineStartBtn);
            fm.register(mineCollectBtn);
            fm.register(mineDepthBtn);
            fm.register(mineShopBtn);
        }
        if (trade) {
            for (int v = 0; v < NUM_VILLAGERS; v++) {
                for (int t = 0; t < 3; t++) {
                    if (tradeBtns[v][t] != null) fm.register(tradeBtns[v][t]);
                }
            }
        }

        updateInfo();
        AnimationTicker.getInstance().start("tab_switch", 0f, 1f, 200, EasingType.EASE_OUT);
        UISoundManager.playSelect();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  FARM ACTIONS
    // ═══════════════════════════════════════════════════════════════════
    private void onFarmPlant() {
        if (saveData.cropType[selectedPlot] >= 0) {
            addLog("\u2716 Plot " + (selectedPlot + 1) + " already planted!", ACCENT_RED);
            UISoundManager.playError();
            return;
        }
        setCropPickerMode(true);
    }

    private void plantCrop(int cropIdx) {
        int cost = CROP_COSTS[cropIdx];
        float prestigeMult = 1.0f - (saveData.prestigeLevel * 0.05f);
        cost = Math.max(1, (int)(cost * prestigeMult));

        if (saveData.gold < cost) {
            addLog("\u2716 Not enough gold! Need " + cost + "g", ACCENT_RED);
            UISoundManager.playError();
            ControllerHandler.getInstance().rumbleError();
            tintManager.flashRed(200);
            return;
        }

        saveData.gold -= cost;
        saveData.cropType[selectedPlot] = cropIdx;
        saveData.cropGrowth[selectedPlot] = 0f;
        saveData.watered[selectedPlot] = saveData.autoWater;
        goldState.set(saveData.gold);

        updatePlotVisuals(selectedPlot);
        setCropPickerMode(false);

        addLog("\u2618 Planted " + CROP_NAMES[cropIdx] + " on Plot " + (selectedPlot + 1) +
                " (-" + cost + "g)", ACCENT_GREEN);
        UISoundManager.playCreate();
        ControllerHandler.getInstance().rumbleTap();
        FloatingText.show("-" + cost + "g", FloatingText.Anchor.TOP_CENTER, ACCENT_RED, 1500);
        shakeHelper.triggerLight();

        saveData.saveToFile();
    }

    private void onFarmWater() {
        int p = selectedPlot;
        if (saveData.cropType[p] < 0) {
            addLog("\u2716 Nothing to water on Plot " + (p + 1), ACCENT_RED);
            UISoundManager.playError();
            return;
        }
        if (saveData.watered[p]) {
            addLog("\u2716 Plot " + (p + 1) + " already watered!", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }
        saveData.watered[p] = true;
        growthBars[p].setBarColor(ACCENT_BLUE);
        addLog("\u2602 Watered Plot " + (p + 1), ACCENT_BLUE);
        UISoundManager.playClick(0.6f, 0.4f);
        ControllerHandler.getInstance().rumbleTap();
        FloatingText.show("\u2602 Watered!", FloatingText.Anchor.CENTER, ACCENT_BLUE, 1000);
        saveData.saveToFile();
    }

    private void onFarmHarvest() {
        int p = selectedPlot;
        if (saveData.cropType[p] < 0) {
            addLog("\u2716 Nothing to harvest on Plot " + (p + 1), ACCENT_RED);
            UISoundManager.playError();
            return;
        }
        if (saveData.cropGrowth[p] < 1.0f) {
            int pct = (int)(saveData.cropGrowth[p] * 100);
            addLog("\u2716 Not ready! " + pct + "% grown", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }

        int ci = saveData.cropType[p];
        float qualityMult = 1.0f + (saveData.fertilizerLevel * 0.2f) + (saveData.prestigeLevel * 0.15f);
        int reward = REWARD_MIN[ci] + rng.nextInt(REWARD_MAX[ci] - REWARD_MIN[ci] + 1);
        reward = (int)(reward * qualityMult);

        // Lucky harvest
        boolean lucky = rng.nextFloat() < (saveData.luckyLevel * 0.1f);
        if (lucky) reward *= 2;

        saveData.gold += reward;
        saveData.totalGoldEarned += reward;
        saveData.harvests++;
        saveData.cropBank[ci] += 1;

        goldState.set(saveData.gold);
        harvestState.set(saveData.harvests);

        String msg = "\u2B50 Harvested " + CROP_NAMES[ci] + "! +" + reward + "g";
        if (lucky) msg += " \u2606 LUCKY!";
        addLog(msg, ACCENT_GOLD);

        // Visual / audio feedback
        UISoundManager.playSuccess();
        if (lucky) {
            UISoundManager.playCelebration();
            shakeHelper.triggerHeavy();
            tintManager.flash(0x40FFD700, 400);
            ControllerHandler.getInstance().rumbleConfirm();
        } else {
            shakeHelper.triggerLight();
            ControllerHandler.getInstance().rumbleTap();
        }
        FloatingText.show("+" + reward + "g", FloatingText.Anchor.TOP_CENTER, ACCENT_GOLD, 2000);

        // Auto-replant or clear
        if (saveData.autoReplant) {
            int replantCost = CROP_COSTS[ci];
            if (saveData.gold >= replantCost) {
                saveData.gold -= replantCost;
                saveData.cropGrowth[p] = 0f;
                saveData.watered[p] = saveData.autoWater;
                goldState.set(saveData.gold);
                addLog("\u2618 Auto-replanted " + CROP_NAMES[ci] + " (-" + replantCost + "g)", TEXT_MUTED);
            } else {
                clearPlot(p);
            }
        } else {
            clearPlot(p);
        }
        updatePlotVisuals(p);

        // Give real item in singleplayer
        giveItem(CROP_ITEMS[ci], 1);

        saveData.saveToFile();
    }

    private void clearPlot(int p) {
        saveData.cropType[p] = -1;
        saveData.cropGrowth[p] = 0f;
        saveData.watered[p] = false;
        plotCells[p].setBackgroundColor(PLOT_EMPTY);
        plotCells[p].setBorderColor(DIVIDER_COL);
        plotLabels[p].setText("\u2022 Empty");
        plotLabels[p].setColor(TEXT_DIM);
        growthBars[p].setProgress(0f);
        growthBars[p].setBarColor(ACCENT_GREEN);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MINE ACTIONS
    // ═══════════════════════════════════════════════════════════════════
    private void onMineStart() {
        int s = selectedShaft;
        if (saveData.mineOreType[s] >= 0) {
            addLog("\u2716 Shaft " + (s + 1) + " already active!", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }
        setOrePickerMode(true);
    }

    private void startMining(int oreIdx) {
        int s = selectedShaft;
        int depth = saveData.mineDepth[s];

        if (depth < ORE_MIN_DEPTH[oreIdx]) {
            addLog("\u2716 " + ORE_NAMES[oreIdx] + " requires depth " + ORE_MIN_DEPTH[oreIdx] + "+!", ACCENT_RED);
            UISoundManager.playError();
            ControllerHandler.getInstance().rumbleError();
            return;
        }

        int cost = MINE_COSTS[oreIdx] * depth;
        float prestigeMult = 1.0f - (saveData.prestigeLevel * 0.05f);
        cost = Math.max(1, (int)(cost * prestigeMult));

        if (saveData.gold < cost) {
            addLog("\u2716 Not enough gold! Need " + cost + "g", ACCENT_RED);
            UISoundManager.playError();
            ControllerHandler.getInstance().rumbleError();
            tintManager.flashRed(200);
            return;
        }

        saveData.gold -= cost;
        saveData.mineOreType[s] = oreIdx;
        saveData.mineProgress[s] = 0f;
        goldState.set(saveData.gold);

        updateShaftVisuals(s);
        setOrePickerMode(false);

        addLog("\u26CF Mining " + ORE_NAMES[oreIdx] + " in Shaft " + (s + 1) +
                " (Depth " + depth + ") -" + cost + "g", ACCENT_BLUE);
        UISoundManager.playCreate();
        ControllerHandler.getInstance().rumbleTap();
        FloatingText.show("-" + cost + "g", FloatingText.Anchor.TOP_CENTER, ACCENT_RED, 1500);
        shakeHelper.triggerLight();

        saveData.saveToFile();
    }

    private void onMineCollect() {
        int s = selectedShaft;
        if (saveData.mineOreType[s] < 0) {
            addLog("\u2716 Shaft " + (s + 1) + " is idle!", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }
        if (saveData.mineProgress[s] < 1.0f) {
            int pct = (int)(saveData.mineProgress[s] * 100);
            addLog("\u2716 Mining not complete! " + pct + "%", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }

        int oi = saveData.mineOreType[s];
        int depth = saveData.mineDepth[s];
        float finderMult = 1.0f + (saveData.oreFinderLevel * 0.2f) + (saveData.prestigeLevel * 0.15f);
        int amount = ORE_REWARD_MIN[oi] + rng.nextInt(ORE_REWARD_MAX[oi] - ORE_REWARD_MIN[oi] + 1);
        amount = (int)(amount * finderMult * (1.0f + depth * 0.1f));
        int goldReward = amount * 2;

        saveData.oreBank[oi] += amount;
        saveData.gold += goldReward;
        saveData.totalGoldEarned += goldReward;
        saveData.totalMined++;
        goldState.set(saveData.gold);

        // Clear shaft
        saveData.mineOreType[s] = -1;
        saveData.mineProgress[s] = 0f;
        shaftCells[s].setBackgroundColor(MINE_IDLE);
        shaftCells[s].setBorderColor(DIVIDER_COL);
        shaftLabels[s].setText("Shaft " + (s + 1) + ": Idle");
        shaftLabels[s].setColor(TEXT_DIM);
        mineBars[s].setProgress(0f);
        mineBars[s].setBarColor(ACCENT_BLUE);

        addLog("\u2B50 Collected " + amount + " " + ORE_NAMES[oi] + "! +" + goldReward + "g", ACCENT_GOLD);
        UISoundManager.playSuccess();
        UISoundManager.playCelebration();
        shakeHelper.triggerMedium();
        ControllerHandler.getInstance().rumbleConfirm();
        FloatingText.show("+" + goldReward + "g \u2B50", FloatingText.Anchor.TOP_CENTER, ACCENT_GOLD, 2000);
        tintManager.flash(0x3058A6FF, 300);

        giveItem(ORE_ITEMS[oi], Math.min(amount, 64));

        saveData.saveToFile();
    }

    private void onMineDepthChange() {
        int s = selectedShaft;
        int maxD = 1 + saveData.maxDepthLevel;
        saveData.mineDepth[s] = (saveData.mineDepth[s] % maxD) + 1;
        mineDepthBtn.setText("\u2193 Depth " + saveData.mineDepth[s]);
        addLog("Shaft " + (s + 1) + " depth set to " + saveData.mineDepth[s], TEXT_MUTED);
        UISoundManager.playClick(0.8f, 0.3f);
        saveData.saveToFile();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TRADE ACTIONS
    // ═══════════════════════════════════════════════════════════════════
    private void executeTrade(int villager, int tradeIdx) {
        int cost = getTradePrice(villager, tradeIdx);

        if (saveData.gold < cost) {
            addLog("\u2716 Not enough gold! Need " + cost + "g", ACCENT_RED);
            UISoundManager.playError();
            ControllerHandler.getInstance().rumbleError();
            tintManager.flashRed(200);
            return;
        }

        saveData.gold -= cost;
        saveData.villagerRep[villager]++;
        saveData.totalTrades++;
        goldState.set(saveData.gold);

        // Give trade item
        giveItem(TRADE_ITEMS[villager][tradeIdx], 1);

        addLog("\u2696 Bought " + TRADE_NAMES[villager][tradeIdx] + " from " +
                VILLAGER_NAMES[villager] + " (-" + cost + "g)", VILLAGER_COLORS[villager]);
        UISoundManager.playSuccess();
        ControllerHandler.getInstance().rumbleTap();
        FloatingText.show("-" + cost + "g", FloatingText.Anchor.TOP_CENTER, ACCENT_RED, 1500);
        FloatingText.show("\u2696 " + TRADE_NAMES[villager][tradeIdx], FloatingText.Anchor.CENTER,
                VILLAGER_COLORS[villager], 1500);

        // Update villager label
        villagerLabels[villager].setText(VILLAGER_ICONS[villager] + " " +
                VILLAGER_NAMES[villager] + " [\u2605" + saveData.villagerRep[villager] + "]");

        // Update trade button with new price
        int newCost = getTradePrice(villager, tradeIdx);
        tradeBtns[villager][tradeIdx].setTooltip(TRADE_NAMES[villager][tradeIdx],
                "Cost: " + newCost + "g", "Rep bonus: +1");

        saveData.saveToFile();
    }

    private int getTradePrice(int villager, int tradeIdx) {
        int base = TRADE_COSTS[villager][tradeIdx];
        // Rep discount: -2% per rep point, max -30%
        float discount = Math.min(0.3f, saveData.villagerRep[villager] * 0.02f);
        float prestigeDisc = saveData.prestigeLevel * 0.05f;
        return Math.max(1, (int)(base * (1.0f - discount - prestigeDisc)));
    }

    private String repDiscount(int v) {
        float disc = Math.min(0.3f, saveData.villagerRep[v] * 0.02f) * 100;
        return "Discount: " + (int)disc + "% | Trades: " + saveData.villagerRep[v];
    }

    // ═══════════════════════════════════════════════════════════════════
    //  SHOP ACTIONS
    // ═══════════════════════════════════════════════════════════════════
    private void onShopOpen() {
        setShopMode(true);
    }

    private void setShopMode(boolean shopping) {
        shopMode = shopping;
        if (shopping) shopPage = 0;

        // Hide tab content
        if (shopping) {
            for (int i = 0; i < NUM_PLOTS; i++) {
                plotCells[i].setVisible(false); plotLabels[i].setVisible(false); growthBars[i].setVisible(false);
            }
            for (int i = 0; i < NUM_SHAFTS; i++) shaftCells[i].setVisible(false);
            for (int v = 0; v < NUM_VILLAGERS; v++) villagerCards[v].setVisible(false);
            farmPlantBtn.setVisible(false); farmWaterBtn.setVisible(false);
            farmHarvestBtn.setVisible(false); farmShopBtn.setVisible(false);
            mineStartBtn.setVisible(false); mineCollectBtn.setVisible(false);
            mineDepthBtn.setVisible(false); mineShopBtn.setVisible(false);
        }

        // Show/hide shop UI
        shopPrevBtn.setVisible(shopping); shopPrevBtn.setEnabled(shopping);
        shopNextBtn.setVisible(shopping); shopNextBtn.setEnabled(shopping);
        shopCancelBtn.setVisible(shopping); shopCancelBtn.setEnabled(shopping);
        shopPageLabel.setVisible(shopping);

        if (shopping) {
            showShopPage(shopPage);
            FocusManager fm = FocusManager.getInstance();
            fm.pushContext("shop");
            registerShopButtons(shopPage);
            fm.register(shopPrevBtn);
            fm.register(shopNextBtn);
            fm.register(shopCancelBtn);
            fm.focusFirst();
            infoLabel.setText("\u2B06 Shop \u2014 Page " + (shopPage + 1) + "/3");
            infoLabel.setColor(ACCENT_PURPLE);
            addLog("\u2B06 Shop opened!", ACCENT_PURPLE);
            UISoundManager.playSelect();
        } else {
            hideAllShopBtns();
            FocusManager.getInstance().popContext();
            switchTab(activeTab);
            UISoundManager.playClick(0.8f, 0.3f);
        }
    }

    private void showShopPage(int page) {
        hideAllShopBtns();
        int startIdx = page * 3;
        for (int i = startIdx; i < startIdx + 3 && i < shopBtns.length; i++) {
            if (shopBtns[i] != null) { shopBtns[i].setVisible(true); shopBtns[i].setEnabled(true); }
        }
        // Show export/prestige on all pages
        if (page == 2 && shopBtns.length > 9) {
            for (int i = 9; i < shopBtns.length; i++) {
                if (shopBtns[i] != null) { shopBtns[i].setVisible(true); shopBtns[i].setEnabled(true); }
            }
        }
        shopPageLabel.setText("Page " + (page + 1) + "/3");
        infoLabel.setText("\u2B06 Shop \u2014 Page " + (page + 1) + "/3");
    }

    private void hideAllShopBtns() {
        for (HoverButton b : shopBtns) {
            if (b != null) { b.setVisible(false); b.setEnabled(false); }
        }
    }

    private void registerShopButtons(int page) {
        FocusManager fm = FocusManager.getInstance();
        int startIdx = page * 3;
        for (int i = startIdx; i < startIdx + 3 && i < shopBtns.length; i++) {
            if (shopBtns[i] != null) fm.register(shopBtns[i]);
        }
        if (page == 2 && shopBtns.length > 9) {
            for (int i = 9; i < shopBtns.length; i++) {
                if (shopBtns[i] != null) fm.register(shopBtns[i]);
            }
        }
    }

    private void nextShopPage() {
        shopPage = (shopPage + 1) % 3;
        showShopPage(shopPage);
        FocusManager fm = FocusManager.getInstance();
        fm.popContext();
        fm.pushContext("shop");
        registerShopButtons(shopPage);
        fm.register(shopPrevBtn);
        fm.register(shopNextBtn);
        fm.register(shopCancelBtn);
        fm.focusFirst();
        UISoundManager.playSelect();
    }

    private void prevShopPage() {
        shopPage = (shopPage - 1 + 3) % 3;
        showShopPage(shopPage);
        FocusManager fm = FocusManager.getInstance();
        fm.popContext();
        fm.pushContext("shop");
        registerShopButtons(shopPage);
        fm.register(shopPrevBtn);
        fm.register(shopNextBtn);
        fm.register(shopCancelBtn);
        fm.focusFirst();
        UISoundManager.playSelect();
    }

    private void buyUpgrade(String type) {
        int cost, level, max = MAX_UPG;
        switch (type) {
            case "soil":       level = saveData.soilLevel;       cost = upgCost(SOIL_BASE, level); break;
            case "irrigation": level = saveData.irrigationLevel; cost = upgCost(IRRIGATE_BASE, level); break;
            case "fertilizer": level = saveData.fertilizerLevel; cost = upgCost(FERT_BASE, level); break;
            case "lucky":      level = saveData.luckyLevel;      cost = upgCost(LUCKY_BASE, level); break;
            case "pickaxe":    level = saveData.pickaxeLevel;    cost = upgCost(PICK_BASE, level); break;
            case "depth":      level = saveData.maxDepthLevel;   cost = upgCost(DEPTH_BASE, level); break;
            case "finder":     level = saveData.oreFinderLevel;  cost = upgCost(FINDER_BASE, level); break;
            case "autowater":  level = saveData.autoWater ? 1 : 0; max = 1; cost = 60; break;
            case "autoreplant":level = saveData.autoReplant ? 1 : 0; max = 1; cost = 80; break;
            default: return;
        }

        if (level >= max) {
            addLog("\u2716 Already maxed!", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }
        if (saveData.gold < cost) {
            addLog("\u2716 Not enough gold! Need " + cost + "g", ACCENT_RED);
            UISoundManager.playError();
            ControllerHandler.getInstance().rumbleError();
            tintManager.flashRed(200);
            return;
        }

        saveData.gold -= cost;
        switch (type) {
            case "soil":       saveData.soilLevel++;       break;
            case "irrigation": saveData.irrigationLevel++; break;
            case "fertilizer": saveData.fertilizerLevel++; break;
            case "lucky":      saveData.luckyLevel++;      break;
            case "pickaxe":    saveData.pickaxeLevel++;    break;
            case "depth":      saveData.maxDepthLevel++;   break;
            case "finder":     saveData.oreFinderLevel++;  break;
            case "autowater":  saveData.autoWater = true;  break;
            case "autoreplant":saveData.autoReplant = true; break;
        }
        goldState.set(saveData.gold);

        addLog("\u2B06 Upgraded " + type + "! (-" + cost + "g)", ACCENT_PURPLE);
        UISoundManager.playSuccess();
        ControllerHandler.getInstance().rumbleConfirm();
        FloatingText.show("\u2B06 " + type + " upgraded!", FloatingText.Anchor.CENTER, ACCENT_PURPLE, 1500);
        shakeHelper.triggerLight();

        // Refresh shop button labels
        refreshShopLabels();
        saveData.saveToFile();
    }

    private void exportCrops() {
        int total = 0;
        for (int i = 0; i < NUM_CROPS; i++) total += saveData.cropBank[i];
        if (total == 0) {
            addLog("\u2716 Crop bank is empty!", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }
        for (int i = 0; i < NUM_CROPS; i++) {
            if (saveData.cropBank[i] > 0) {
                giveItem(CROP_ITEMS[i], Math.min(saveData.cropBank[i], 64));
                saveData.cropBank[i] = 0;
            }
        }
        addLog("\u2709 Exported " + total + " crops to inventory!", ACCENT_GOLD);
        UISoundManager.playCelebration();
        ControllerHandler.getInstance().rumbleConfirm();
        FloatingText.show("\u2709 Exported!", FloatingText.Anchor.CENTER, ACCENT_GOLD, 1500);
        saveData.saveToFile();
    }

    private void exportOres() {
        int total = 0;
        for (int i = 0; i < NUM_ORES; i++) total += saveData.oreBank[i];
        if (total == 0) {
            addLog("\u2716 Ore bank is empty!", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }
        for (int i = 0; i < NUM_ORES; i++) {
            if (saveData.oreBank[i] > 0) {
                giveItem(ORE_ITEMS[i], Math.min(saveData.oreBank[i], 64));
                saveData.oreBank[i] = 0;
            }
        }
        addLog("\u2709 Exported " + total + " ores to inventory!", ACCENT_BLUE);
        UISoundManager.playCelebration();
        ControllerHandler.getInstance().rumbleConfirm();
        FloatingText.show("\u2709 Exported!", FloatingText.Anchor.CENTER, ACCENT_BLUE, 1500);
        saveData.saveToFile();
    }

    private void onPrestige() {
        if (saveData.harvests < PRESTIGE_HARVEST_REQ) {
            addLog("\u2716 Need " + PRESTIGE_HARVEST_REQ + " harvests to prestige! (" +
                    saveData.harvests + "/" + PRESTIGE_HARVEST_REQ + ")", TEXT_MUTED);
            UISoundManager.playBoundary();
            return;
        }

        // Reset farm data, keep prestige level
        saveData.prestigeLevel++;
        saveData.gold = 50 + (saveData.prestigeLevel * 25);
        saveData.harvests = 0;
        saveData.totalMined = 0;
        for (int i = 0; i < NUM_PLOTS; i++) {
            saveData.cropType[i] = -1;
            saveData.cropGrowth[i] = 0f;
            saveData.watered[i] = false;
        }
        for (int i = 0; i < NUM_SHAFTS; i++) {
            saveData.mineOreType[i] = -1;
            saveData.mineProgress[i] = 0f;
        }
        saveData.soilLevel = 0;
        saveData.irrigationLevel = 0;
        saveData.fertilizerLevel = 0;
        saveData.luckyLevel = 0;
        saveData.pickaxeLevel = 0;
        saveData.maxDepthLevel = 0;
        saveData.oreFinderLevel = 0;
        saveData.autoWater = false;
        saveData.autoReplant = false;

        goldState.set(saveData.gold);
        harvestState.set(0);

        addLog("\u2605 PRESTIGE " + saveData.prestigeLevel + "! Permanent +15% bonus!", 0xFFFFD700);
        UISoundManager.playCelebration();
        UISoundManager.playGong();
        shakeHelper.triggerHeavy();
        ControllerHandler.getInstance().rumble(1.0f, 1.0f, 500);
        tintManager.flash(0x60FFD700, 800);
        FloatingText.show("\u2605 PRESTIGE " + saveData.prestigeLevel + "! \u2605",
                FloatingText.Anchor.CENTER, 0xFFFFD700, 3000);

        saveData.saveToFile();
        // Rebuild UI
        this.init();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MODE TOGGLES
    // ═══════════════════════════════════════════════════════════════════
    private void setCropPickerMode(boolean picking) {
        cropPickerMode = picking;
        farmPlantBtn.setVisible(!picking); farmPlantBtn.setEnabled(!picking);
        farmWaterBtn.setVisible(!picking); farmWaterBtn.setEnabled(!picking);
        farmHarvestBtn.setVisible(!picking); farmHarvestBtn.setEnabled(!picking);
        farmShopBtn.setVisible(!picking); farmShopBtn.setEnabled(!picking);
        for (HoverButton b : cropPickBtns) { b.setVisible(picking); b.setEnabled(picking); }
        cancelPickBtn.setVisible(picking); cancelPickBtn.setEnabled(picking);

        FocusManager fm = FocusManager.getInstance();
        if (picking) {
            fm.pushContext("crop-picker");
            for (HoverButton b : cropPickBtns) fm.register(b);
            fm.register(cancelPickBtn);
            fm.focusFirst();
            infoLabel.setText("\u25BC Select a crop to plant:");
            infoLabel.setColor(ACCENT_GREEN);
            UISoundManager.playSelect();
        } else {
            fm.popContext();
            fm.focusFirst();
            updateInfo();
            UISoundManager.playClick(0.8f, 0.3f);
        }
        AnimationTicker.getInstance().start("mode_switch", 0f, 1f, 200, EasingType.EASE_OUT);
    }

    private void setOrePickerMode(boolean picking) {
        orePickerMode = picking;
        mineStartBtn.setVisible(!picking); mineStartBtn.setEnabled(!picking);
        mineCollectBtn.setVisible(!picking); mineCollectBtn.setEnabled(!picking);
        mineDepthBtn.setVisible(!picking); mineDepthBtn.setEnabled(!picking);
        mineShopBtn.setVisible(!picking); mineShopBtn.setEnabled(!picking);
        for (HoverButton b : orePickBtns) { b.setVisible(picking); b.setEnabled(picking); }
        cancelOreBtn.setVisible(picking); cancelOreBtn.setEnabled(picking);

        FocusManager fm = FocusManager.getInstance();
        if (picking) {
            fm.pushContext("ore-picker");
            for (HoverButton b : orePickBtns) fm.register(b);
            fm.register(cancelOreBtn);
            fm.focusFirst();
            infoLabel.setText("\u25BC Select an ore to mine:");
            infoLabel.setColor(ACCENT_BLUE);
            UISoundManager.playSelect();
        } else {
            fm.popContext();
            fm.focusFirst();
            updateInfo();
            UISoundManager.playClick(0.8f, 0.3f);
        }
        AnimationTicker.getInstance().start("mode_switch", 0f, 1f, 200, EasingType.EASE_OUT);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TICK — crop growth, mining progress, seasons
    // ═══════════════════════════════════════════════════════════════════
    @Override
    public void tick() {
        super.tick();
        tickCounter++;

        AnimationTicker.getInstance().tick();

        // Season cycle
        saveData.seasonTicks++;
        if (saveData.seasonTicks >= SEASON_TICKS[saveData.seasonIndex]) {
            saveData.seasonTicks = 0;
            saveData.seasonIndex = (saveData.seasonIndex + 1) % 4;
            seasonState.set(SEASONS[saveData.seasonIndex]);
            addLog(seasonSymbol() + " " + SEASONS[saveData.seasonIndex] + " has arrived!",
                    seasonColor());
            UISoundManager.playReady();
            tintManager.flash(ProceduralRenderer.withAlpha(seasonColor(), 0x30), 600);
        }

        // Crop growth
        float soilMult = 1.0f + (saveData.soilLevel * 0.2f);
        float irrigMult = 1.0f + (saveData.irrigationLevel * 0.15f);
        float seasonMult = SEASON_MULT[saveData.seasonIndex];
        float prestigeMult = 1.0f + (saveData.prestigeLevel * 0.15f);

        for (int i = 0; i < NUM_PLOTS; i++) {
            if (saveData.cropType[i] >= 0 && saveData.cropGrowth[i] < 1.0f) {
                float base = GROW_SPEEDS[saveData.cropType[i]];
                float waterMult = saveData.watered[i] ? 2.0f : 1.0f;
                float speed = base * soilMult * irrigMult * seasonMult * waterMult * prestigeMult;
                saveData.cropGrowth[i] = Math.min(1.0f, saveData.cropGrowth[i] + speed * 0.05f);
                growthBars[i].setProgress(saveData.cropGrowth[i]);

                if (saveData.cropGrowth[i] >= 1.0f) {
                    plotCells[i].setBackgroundColor(PLOT_READY);
                    plotCells[i].setBorderColor(ACCENT_GOLD);
                    growthBars[i].setBarColor(ACCENT_GOLD);
                    updatePlotLabel(i);
                    UISoundManager.playReady();
                    FloatingText.show("Plot " + (i + 1) + " ready!", FloatingText.Anchor.BOTTOM_CENTER,
                            ACCENT_GOLD, 1500);
                }
            }
        }

        // Water evaporation (every 200 ticks ≈ 10s)
        if (tickCounter % 200 == 0) {
            for (int i = 0; i < NUM_PLOTS; i++) {
                if (saveData.watered[i] && saveData.cropGrowth[i] < 1.0f) {
                    saveData.watered[i] = false;
                    growthBars[i].setBarColor(ACCENT_GREEN);
                }
            }
        }

        // Mining progress
        float pickMult = 1.0f + (saveData.pickaxeLevel * 0.25f);
        for (int i = 0; i < NUM_SHAFTS; i++) {
            if (saveData.mineOreType[i] >= 0 && saveData.mineProgress[i] < 1.0f) {
                float speed = MINE_SPEEDS[saveData.mineOreType[i]] * pickMult * prestigeMult;
                saveData.mineProgress[i] = Math.min(1.0f, saveData.mineProgress[i] + speed * 0.05f);
                mineBars[i].setProgress(saveData.mineProgress[i]);

                if (saveData.mineProgress[i] >= 1.0f) {
                    shaftCells[i].setBackgroundColor(MINE_DONE);
                    shaftCells[i].setBorderColor(ACCENT_GOLD);
                    mineBars[i].setBarColor(ACCENT_GOLD);
                    updateShaftLabel(i);
                    UISoundManager.playReady();
                    FloatingText.show("Shaft " + (i + 1) + " done!",
                            FloatingText.Anchor.BOTTOM_CENTER, ACCENT_GOLD, 1500);
                    ControllerHandler.getInstance().rumbleTap();
                }
            }
        }

        // Auto-save every 60s
        if (tickCounter % 1200 == 0) {
            saveData.saveToFile();
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  RENDER
    // ═══════════════════════════════════════════════════════════════════
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Dim background
        ProceduralRenderer.fillRect(ctx, 0, 0, this.width, this.height, 0x80000000);

        // Apply screen shake
        boolean shaking = shakeHelper.isActive();
        if (shaking) shakeHelper.apply(ctx);

        // Apply entrance/tab animation
        AnimationTicker anim = AnimationTicker.getInstance();
        float openAlpha = anim.get01("gg_open");
        float tabAlpha = anim.get01("tab_switch");

        // Render root panel and all children
        root.render(ctx, mouseX, mouseY, delta);

        // ── Season tint on panel ──
        int seasonTint = ProceduralRenderer.withAlpha(seasonColor(), 0x08);
        ProceduralRenderer.fillRoundedRect(ctx, px + 2, py + 2, PW - 4, PH - 4, 7, seasonTint);

        // ── Tab indicator (underline active tab) ──
        int tabW = 70, tabGap = 4;
        int tabRowW = 3 * tabW + 2 * tabGap;
        int tabX0 = px + PAD + (IW - tabRowW) / 2;
        int indicatorX = tabX0 + activeTab * (tabW + tabGap);
        int[] tabColors = {ACCENT_GREEN, ACCENT_BLUE, ACCENT_PURPLE};
        ProceduralRenderer.fillRect(ctx, indicatorX, py + TAB_DY + 14, tabW, 2, tabColors[activeTab]);

        // ── Plot selection highlight (farm tab) ──
        if (activeTab == 0 && !shopMode) {
            for (int i = 0; i < NUM_PLOTS; i++) {
                if (i == selectedPlot) {
                    int pulse = (int)(Math.sin(tickCounter * 0.1) * 15 + 25);
                    int glowColor = ProceduralRenderer.withAlpha(ACCENT_GOLD, pulse);
                    ProceduralRenderer.fillRoundedRect(ctx, cellXPos[i] - 2, cellYPos[i] - 2,
                            CELL_W + 4, CELL_H + 4, 6, glowColor);
                }
                // Sparkle effect on ready crops
                if (saveData.cropType[i] >= 0 && saveData.cropGrowth[i] >= 1.0f) {
                    int sparkle = (int)(Math.sin(tickCounter * 0.15 + i * 1.5) * 20 + 30);
                    ProceduralRenderer.fillRoundedRect(ctx, cellXPos[i], cellYPos[i],
                            CELL_W, CELL_H, 5, ProceduralRenderer.withAlpha(ACCENT_GOLD, sparkle));
                }
            }
        }

        // ── Shaft selection highlight (mine tab) ──
        if (activeTab == 1 && !shopMode) {
            for (int i = 0; i < NUM_SHAFTS; i++) {
                if (i == selectedShaft) {
                    int pulse = (int)(Math.sin(tickCounter * 0.1) * 15 + 25);
                    int glowColor = ProceduralRenderer.withAlpha(ACCENT_BLUE, pulse);
                    ProceduralRenderer.fillRoundedRect(ctx, shaftXPos[i] - 2, shaftYPos[i] - 2,
                            SHAFT_W + 4, SHAFT_H + 4, 6, glowColor);
                }
                // Glow on completed mining
                if (saveData.mineOreType[i] >= 0 && saveData.mineProgress[i] >= 1.0f) {
                    int sparkle = (int)(Math.sin(tickCounter * 0.15 + i * 1.5) * 20 + 30);
                    ProceduralRenderer.fillRoundedRect(ctx, shaftXPos[i], shaftYPos[i],
                            SHAFT_W, SHAFT_H, 5, ProceduralRenderer.withAlpha(ACCENT_GOLD, sparkle));
                }
            }
        }

        // ── Divider above log ──
        ProceduralRenderer.fillRect(ctx, px + PAD, py + LOG_DY - 4, IW, 1, DIVIDER_COL);

        // ── Activity Log ──
        int logY = py + LOG_DY;
        net.minecraft.client.font.TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        for (int i = 0; i < logCount; i++) {
            ProceduralRenderer.drawScaledText(ctx, tr, logText[i], px + PAD + 4, logY + i * 9,
                    logColor[i], 0.65f);
        }

        // ── Gold flash overlay ──
        float goldFlash = anim.get01("gold_flash");
        if (goldFlash > 0f) {
            int alpha = (int)(goldFlash * 40);
            ProceduralRenderer.fillRoundedRect(ctx, px + PAD, py + BAL_BG_DY,
                    IW / 3, 18, 4, ProceduralRenderer.withAlpha(ACCENT_GOLD, alpha));
        }

        // ── Screen tint ──
        tintManager.render(ctx, this.width, this.height);

        // ── Floating text toasts ──
        FloatingText.renderAll(ctx, this.width, this.height, delta);

        // ── Restore shake matrix ──
        if (shaking) shakeHelper.restore(ctx);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  INPUT HANDLING
    // ═══════════════════════════════════════════════════════════════════
    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean fromKeyboard) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        // Plot selection (farm tab)
        if (activeTab == 0 && !shopMode && !cropPickerMode) {
            for (int i = 0; i < NUM_PLOTS; i++) {
                if (mouseX >= cellXPos[i] && mouseX <= cellXPos[i] + CELL_W &&
                    mouseY >= cellYPos[i] && mouseY <= cellYPos[i] + CELL_H) {
                    selectedPlot = i;
                    updateInfo();
                    UISoundManager.playClick(0.9f, 0.3f);
                    ControllerHandler.getInstance().rumbleTap();
                }
            }
        }

        // Shaft selection (mine tab)
        if (activeTab == 1 && !shopMode && !orePickerMode) {
            for (int i = 0; i < NUM_SHAFTS; i++) {
                if (mouseX >= shaftXPos[i] && mouseX <= shaftXPos[i] + SHAFT_W &&
                    mouseY >= shaftYPos[i] && mouseY <= shaftYPos[i] + SHAFT_H) {
                    selectedShaft = i;
                    mineDepthBtn.setText("\u2193 Depth " + saveData.mineDepth[i]);
                    updateInfo();
                    UISoundManager.playClick(0.9f, 0.3f);
                    ControllerHandler.getInstance().rumbleTap();
                }
            }
        }

        return root.mouseClicked(mouseX, mouseY, button)
                || super.mouseClicked(click, fromKeyboard);
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.gui.Click click) {
        return root.mouseReleased(click.x(), click.y(), click.button())
                || super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double hAmount, double vAmount) {
        return root.mouseScrolled(mouseX, mouseY, hAmount, vAmount)
                || super.mouseScrolled(mouseX, mouseY, hAmount, vAmount);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput keyInput) {
        int keyCode = keyInput.key();
        int modifiers = keyInput.modifiers();
        FocusManager fm = FocusManager.getInstance();

        // Escape: exit modes or close
        if (keyCode == 256) { // GLFW_KEY_ESCAPE
            if (shopMode) { setShopMode(false); return true; }
            if (cropPickerMode) { setCropPickerMode(false); return true; }
            if (orePickerMode) { setOrePickerMode(false); return true; }
            close();
            return true;
        }

        // Tab: cycle focus
        if (keyCode == 258) { // GLFW_KEY_TAB
            if ((modifiers & 1) != 0) fm.navigatePrevious();
            else fm.navigateNext();
            return true;
        }

        // Arrow keys: spatial navigation
        if (keyCode == 262) { fm.navigateDirection(FocusManager.Direction.RIGHT); return true; }
        if (keyCode == 263) { fm.navigateDirection(FocusManager.Direction.LEFT);  return true; }
        if (keyCode == 264) { fm.navigateDirection(FocusManager.Direction.DOWN);  return true; }
        if (keyCode == 265) { fm.navigateDirection(FocusManager.Direction.UP);    return true; }

        // Enter/Space: activate focused
        if (keyCode == 257 || keyCode == 32) {
            if (fm.activateFocused()) return true;
        }

        // Number keys 1-6: select plot (farm) or shaft (mine)
        if (keyCode >= 49 && keyCode <= 54) { // 1-6
            int idx = keyCode - 49;
            if (activeTab == 0 && idx < NUM_PLOTS) {
                selectedPlot = idx;
                updateInfo();
                UISoundManager.playClick(0.9f, 0.3f);
                return true;
            }
            if (activeTab == 1 && idx < NUM_SHAFTS) {
                selectedShaft = idx;
                mineDepthBtn.setText("\u2193 Depth " + saveData.mineDepth[idx]);
                updateInfo();
                UISoundManager.playClick(0.9f, 0.3f);
                return true;
            }
        }

        // F/M/T: quick tab switch
        if (keyCode == 70) { switchTab(0); return true; } // F = Farm
        if (keyCode == 77) { switchTab(1); return true; } // M = Mine
        if (keyCode == 84) { switchTab(2); return true; } // T = Trade

        return root.keyPressed(keyCode, 0, modifiers)
                || super.keyPressed(keyInput);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  CLEANUP
    // ═══════════════════════════════════════════════════════════════════
    @Override
    public void removed() {
        super.removed();
        saveData.lastClosedTime = System.currentTimeMillis();
        saveData.saveToFile();

        FocusManager.getInstance().clear();
        FocusManager.getInstance().clearFocusChangeListeners();
        AnimationTicker.getInstance().cancel("gg_open");
        AnimationTicker.getInstance().cancel("tab_switch");
        AnimationTicker.getInstance().cancel("gold_flash");
        AnimationTicker.getInstance().cancel("mode_switch");
        ControllerHandler.getInstance().disable();
        FloatingText.clearAll();
        tintManager.clear();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  HELPER METHODS
    // ═══════════════════════════════════════════════════════════════════
    private void updatePlotVisuals(int i) {
        if (saveData.cropType[i] < 0) {
            clearPlot(i);
            return;
        }
        int ci = saveData.cropType[i];
        if (saveData.cropGrowth[i] >= 1.0f) {
            plotCells[i].setBackgroundColor(PLOT_READY);
            plotCells[i].setBorderColor(ACCENT_GOLD);
            growthBars[i].setBarColor(ACCENT_GOLD);
        } else {
            plotCells[i].setBackgroundColor(PLOT_PLANTED);
            growthBars[i].setBarColor(saveData.watered[i] ? ACCENT_BLUE : ACCENT_GREEN);
        }
        growthBars[i].setProgress(saveData.cropGrowth[i]);
        growthBars[i].snapTo(saveData.cropGrowth[i]);
        updatePlotLabel(i);
        plotCells[i].setTooltip(CROP_NAMES[ci] + " (" + (int)(saveData.cropGrowth[i] * 100) + "%)");
    }

    private void updatePlotLabel(int i) {
        int ci = saveData.cropType[i];
        if (ci < 0) {
            plotLabels[i].setText("\u2022 Empty");
            plotLabels[i].setColor(TEXT_DIM);
        } else {
            String status = saveData.cropGrowth[i] >= 1.0f ? " \u2714 Ready!" :
                    " " + (int)(saveData.cropGrowth[i] * 100) + "%";
            plotLabels[i].setText(CROP_SYMBOLS[ci] + " " + CROP_NAMES[ci] + status);
            plotLabels[i].setColor(saveData.cropGrowth[i] >= 1.0f ? ACCENT_GOLD : CROP_COLORS[ci]);
        }
    }

    private void updateShaftVisuals(int i) {
        if (saveData.mineOreType[i] < 0) {
            shaftCells[i].setBackgroundColor(MINE_IDLE);
            shaftCells[i].setBorderColor(DIVIDER_COL);
            shaftLabels[i].setText("Shaft " + (i + 1) + ": Idle");
            shaftLabels[i].setColor(TEXT_DIM);
            mineBars[i].setProgress(0f);
            mineBars[i].setBarColor(ACCENT_BLUE);
            return;
        }
        int oi = saveData.mineOreType[i];
        shaftCells[i].setBackgroundColor(MINE_ACTIVE);
        shaftCells[i].setBorderColor(ORE_COLORS[oi]);
        mineBars[i].setBarColor(ORE_COLORS[oi]);
        mineBars[i].setProgress(saveData.mineProgress[i]);
        mineBars[i].snapTo(saveData.mineProgress[i]);
        updateShaftLabel(i);
    }

    private void updateShaftLabel(int i) {
        int oi = saveData.mineOreType[i];
        if (oi < 0) {
            shaftLabels[i].setText("Shaft " + (i + 1) + ": Idle");
            shaftLabels[i].setColor(TEXT_DIM);
        } else {
            String status = saveData.mineProgress[i] >= 1.0f ? " \u2714 Done!" :
                    " " + (int)(saveData.mineProgress[i] * 100) + "%";
            shaftLabels[i].setText(ORE_SYMBOLS[oi] + " Shaft " + (i + 1) + ": " +
                    ORE_NAMES[oi] + status);
            shaftLabels[i].setColor(saveData.mineProgress[i] >= 1.0f ? ACCENT_GOLD : ORE_COLORS[oi]);
        }
    }

    private void updateInfo() {
        if (activeTab == 0) {
            int p = selectedPlot;
            if (saveData.cropType[p] < 0) {
                infoLabel.setText("\u25B6 Plot " + (p + 1) + ": Empty \u2014 Plant something!");
                infoLabel.setColor(TEXT_MUTED);
            } else {
                int ci = saveData.cropType[p];
                int pct = (int)(saveData.cropGrowth[p] * 100);
                String water = saveData.watered[p] ? " \u2602" : "";
                infoLabel.setText("\u25B6 Plot " + (p + 1) + ": " + CROP_NAMES[ci] + " " +
                        pct + "%" + water);
                infoLabel.setColor(saveData.cropGrowth[p] >= 1.0f ? ACCENT_GOLD : CROP_COLORS[ci]);
            }
        } else if (activeTab == 1) {
            int s = selectedShaft;
            if (saveData.mineOreType[s] < 0) {
                infoLabel.setText("\u25B6 Shaft " + (s + 1) + ": Idle (Depth " +
                        saveData.mineDepth[s] + ")");
                infoLabel.setColor(TEXT_MUTED);
            } else {
                int oi = saveData.mineOreType[s];
                int pct = (int)(saveData.mineProgress[s] * 100);
                infoLabel.setText("\u25B6 Shaft " + (s + 1) + ": Mining " + ORE_NAMES[oi] +
                        " " + pct + "%");
                infoLabel.setColor(saveData.mineProgress[s] >= 1.0f ? ACCENT_GOLD : ORE_COLORS[oi]);
            }
        } else {
            int bankTotal = 0;
            for (int i = 0; i < NUM_CROPS; i++) bankTotal += saveData.cropBank[i];
            for (int i = 0; i < NUM_ORES; i++) bankTotal += saveData.oreBank[i];
            infoLabel.setText("\u2696 Trading Hub | " + saveData.totalTrades + " trades | " +
                    bankTotal + " items banked");
            infoLabel.setColor(ACCENT_PURPLE);
        }
    }

    private void addLog(String text, int color) {
        // Shift entries up
        if (logCount < LOG_MAX) {
            logText[logCount] = text;
            logColor[logCount] = color;
            logCount++;
        } else {
            System.arraycopy(logText, 1, logText, 0, LOG_MAX - 1);
            System.arraycopy(logColor, 1, logColor, 0, LOG_MAX - 1);
            logText[LOG_MAX - 1] = text;
            logColor[LOG_MAX - 1] = color;
        }
    }

    private String seasonSymbol() {
        return switch (saveData.seasonIndex) {
            case 0 -> "\u2618";
            case 1 -> "\u2600";
            case 2 -> "\u2663";
            case 3 -> "\u2744";
            default -> "\u2605";
        };
    }

    private int seasonColor() {
        return switch (saveData.seasonIndex) {
            case 0 -> ACCENT_GREEN;
            case 1 -> ACCENT_GOLD;
            case 2 -> ACCENT_ORANGE;
            case 3 -> ACCENT_BLUE;
            default -> TEXT_MUTED;
        };
    }

    private String growthSpeedLabel(int cropIdx) {
        float s = GROW_SPEEDS[cropIdx];
        if (s >= 0.09f) return "Speed: \u2605\u2605\u2605 Fast";
        if (s >= 0.06f) return "Speed: \u2605\u2605 Medium";
        if (s >= 0.04f) return "Speed: \u2605 Slow";
        return "Speed: Very Slow";
    }

    private int upgCost(int baseCost, int level) {
        return baseCost + level * (baseCost / 2);
    }

    // Shop label helpers
    private String soilLabel() {
        return saveData.soilLevel >= MAX_UPG ? "\u2714 Soil MAX" :
                "\u2618 Soil Lv" + saveData.soilLevel + " " + upgCost(SOIL_BASE, saveData.soilLevel) + "g";
    }
    private String irrigLabel() {
        return saveData.irrigationLevel >= MAX_UPG ? "\u2714 Irrig MAX" :
                "\u2602 Irrig Lv" + saveData.irrigationLevel + " " + upgCost(IRRIGATE_BASE, saveData.irrigationLevel) + "g";
    }
    private String fertLabel() {
        return saveData.fertilizerLevel >= MAX_UPG ? "\u2714 Fert MAX" :
                "\u2B06 Fert Lv" + saveData.fertilizerLevel + " " + upgCost(FERT_BASE, saveData.fertilizerLevel) + "g";
    }
    private String pickLabel() {
        return saveData.pickaxeLevel >= MAX_UPG ? "\u2714 Pick MAX" :
                "\u26CF Pick Lv" + saveData.pickaxeLevel + " " + upgCost(PICK_BASE, saveData.pickaxeLevel) + "g";
    }
    private String depthLabel() {
        return saveData.maxDepthLevel >= MAX_UPG ? "\u2714 Depth MAX" :
                "\u2193 Depth Lv" + saveData.maxDepthLevel + " " + upgCost(DEPTH_BASE, saveData.maxDepthLevel) + "g";
    }
    private String finderLabel() {
        return saveData.oreFinderLevel >= MAX_UPG ? "\u2714 Finder MAX" :
                "\u2B50 Finder Lv" + saveData.oreFinderLevel + " " + upgCost(FINDER_BASE, saveData.oreFinderLevel) + "g";
    }
    private String luckyLabel() {
        return saveData.luckyLevel >= MAX_UPG ? "\u2714 Lucky MAX" :
                "\u2606 Lucky Lv" + saveData.luckyLevel + " " + upgCost(LUCKY_BASE, saveData.luckyLevel) + "g";
    }
    private void refreshShopLabels() {
        if (shopBtns[0] != null) shopBtns[0].setText(soilLabel());
        if (shopBtns[1] != null) shopBtns[1].setText(irrigLabel());
        if (shopBtns[2] != null) shopBtns[2].setText(fertLabel());
        if (shopBtns[3] != null) shopBtns[3].setText(pickLabel());
        if (shopBtns[4] != null) shopBtns[4].setText(depthLabel());
        if (shopBtns[5] != null) shopBtns[5].setText(finderLabel());
        if (shopBtns[6] != null) shopBtns[6].setText(luckyLabel());
        if (shopBtns[7] != null) shopBtns[7].setText(saveData.autoWater ? "\u2714 Auto Water" : "\u2602 Auto Water 60g");
        if (shopBtns[8] != null) shopBtns[8].setText(saveData.autoReplant ? "\u2714 Auto Replant" : "\u2618 Auto Replant 80g");
    }

    private void giveItem(net.minecraft.item.Item item, int count) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && mc.isIntegratedServerRunning()) {
            try {
                mc.player.getInventory().insertStack(new ItemStack(item, count));
            } catch (Exception ignored) {}
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  STATIC METHODS — called from entrypoint
    // ═══════════════════════════════════════════════════════════════════
    public static void resetAll() {
        saveData = null;
        try {
            Path dir = MinecraftClient.getInstance().runDirectory.toPath();
            Files.deleteIfExists(dir.resolve("goldengrounds_save.json"));
        } catch (Exception ignored) {}
    }

    /**
     * Background tick for crop growth and mining when UI is closed.
     * Returns a notification string if something completed, null otherwise.
     */
    public static String tickOffscreen() {
        if (saveData == null) return null;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof GoldenGroundsScreen) return null;

        offscreenTicks++;
        if (offscreenTicks % 4 != 0) return null; // Throttle

        String notification = null;

        // Crop growth
        float seasonMult = SEASON_MULT[saveData.seasonIndex];
        for (int i = 0; i < NUM_PLOTS; i++) {
            if (saveData.cropType[i] >= 0 && saveData.cropGrowth[i] < 1.0f) {
                float base = GROW_SPEEDS[saveData.cropType[i]];
                float soilM = 1.0f + saveData.soilLevel * 0.2f;
                float irrigM = 1.0f + saveData.irrigationLevel * 0.15f;
                float waterM = saveData.watered[i] ? 2.0f : 1.0f;
                float speed = base * soilM * irrigM * seasonMult * waterM * 0.05f;
                saveData.cropGrowth[i] = Math.min(1.0f, saveData.cropGrowth[i] + speed);
                if (saveData.cropGrowth[i] >= 1.0f) {
                    notification = CROP_NAMES[saveData.cropType[i]] + " on Plot " +
                            (i + 1) + " is ready to harvest!";
                }
            }
        }

        // Mining progress
        float pickM = 1.0f + saveData.pickaxeLevel * 0.25f;
        for (int i = 0; i < NUM_SHAFTS; i++) {
            if (saveData.mineOreType[i] >= 0 && saveData.mineProgress[i] < 1.0f) {
                float speed = MINE_SPEEDS[saveData.mineOreType[i]] * pickM * 0.05f;
                saveData.mineProgress[i] = Math.min(1.0f, saveData.mineProgress[i] + speed);
                if (saveData.mineProgress[i] >= 1.0f) {
                    notification = ORE_NAMES[saveData.mineOreType[i]] + " mining in Shaft " +
                            (i + 1) + " is complete!";
                }
            }
        }

        // Season ticking
        saveData.seasonTicks++;
        if (saveData.seasonTicks >= SEASON_TICKS[saveData.seasonIndex]) {
            saveData.seasonTicks = 0;
            saveData.seasonIndex = (saveData.seasonIndex + 1) % 4;
        }

        // Auto-save every 30s offscreen
        if (offscreenTicks % 600 == 0) saveData.saveToFile();

        return notification;
    }

    private static void catchUpOfflineGrowth() {
        if (saveData == null || saveData.lastClosedTime <= 0) return;
        long elapsed = System.currentTimeMillis() - saveData.lastClosedTime;
        if (elapsed < 5000) return; // skip if less than 5s

        // Simulate approximately (capped at 10 minutes)
        long simTicks = Math.min(elapsed / 50, 12000);
        for (long t = 0; t < simTicks; t++) {
            for (int i = 0; i < NUM_PLOTS; i++) {
                if (saveData.cropType[i] >= 0 && saveData.cropGrowth[i] < 1.0f) {
                    float base = GROW_SPEEDS[saveData.cropType[i]];
                    float speed = base * (1.0f + saveData.soilLevel * 0.2f) * 0.05f;
                    saveData.cropGrowth[i] = Math.min(1.0f, saveData.cropGrowth[i] + speed);
                }
            }
            float pickM = 1.0f + saveData.pickaxeLevel * 0.25f;
            for (int i = 0; i < NUM_SHAFTS; i++) {
                if (saveData.mineOreType[i] >= 0 && saveData.mineProgress[i] < 1.0f) {
                    float speed = MINE_SPEEDS[saveData.mineOreType[i]] * pickM * 0.05f;
                    saveData.mineProgress[i] = Math.min(1.0f, saveData.mineProgress[i] + speed);
                }
            }
        }
        saveData.lastClosedTime = 0;
    }
}

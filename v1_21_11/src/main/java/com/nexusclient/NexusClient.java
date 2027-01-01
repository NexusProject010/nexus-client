package com.nexusclient;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.registry.Registries;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NexusClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("nexusclient");
    private static boolean menuWasDown;
    private static boolean gammaKeyWasDown;
    private static boolean coordinatesHudEnabled = true;
    private static boolean statusIslandEnabled = true;
    private static boolean biomeHudEnabled = true;
    private static boolean playerStatusHudEnabled = true;
    private static boolean compassHudEnabled = true;
    private static boolean keystrokesHudEnabled = true;
    private static boolean effectsHudEnabled = true;
    private static boolean durabilityHudEnabled = true;
    private static boolean heldItemHudEnabled = true;
    private static boolean crosshairAccentEnabled = true;
    private static boolean attackCooldownHudEnabled = true;
    private static boolean lowHealthWarningEnabled = true;
    private static boolean totemCounterEnabled = true;
    private static boolean lowDurabilityWarningEnabled = true;
    private static boolean targetHudEnabled = true;
    private static boolean hitMarkerEnabled = true;
    private static boolean optimizationEnabled = false;
    private static int accentThemeIndex = 0;
    private static int hudPanelOpacityIndex = 2;
    private static int hudScaleIndex = 2;
    private static int crosshairSizeIndex = 1;
    private static final int[] CROSSHAIR_ARM = {5, 7, 9};
    private static final int[] CROSSHAIR_GAP = {2, 3, 4};
    private static final String[] CROSSHAIR_SIZE_LABELS = {"SMALL", "NORMAL", "LARGE"};
    private static String crosshairSizeLabel() { return CROSSHAIR_SIZE_LABELS[Math.floorMod(crosshairSizeIndex, CROSSHAIR_SIZE_LABELS.length)]; }
    private static final int[] HUD_SCALE_PERCENT = {75, 85, 100, 115, 125};
    private static String hudScaleLabel() { return HUD_SCALE_PERCENT[Math.floorMod(hudScaleIndex, HUD_SCALE_PERCENT.length)] + "%"; }
    private static float hudScaleFactor() { return HUD_SCALE_PERCENT[Math.floorMod(hudScaleIndex, HUD_SCALE_PERCENT.length)] / 100.0f; }
    private static final int[] HUD_PANEL_ALPHA = {0x80, 0xA0, 0xC0, 0xE0};
    private static final String[] HUD_PANEL_OPACITY_LABELS = {"50%", "63%", "75%", "88%"};
    private static int hudPanelBackgroundColor() { return (HUD_PANEL_ALPHA[Math.floorMod(hudPanelOpacityIndex, HUD_PANEL_ALPHA.length)] << 24) | 0x00101724; }
    private static String hudPanelOpacityLabel() { return HUD_PANEL_OPACITY_LABELS[Math.floorMod(hudPanelOpacityIndex, HUD_PANEL_OPACITY_LABELS.length)]; }
    private static final String[] ACCENT_THEME_NAMES = {"MINT", "PURPLE", "BLUE", "ROSE", "ORANGE", "ICE"};
    private static final int[] ACCENT_THEME_COLORS = {0xFF55D6BE, 0xFFB48CFF, 0xFF65A8FF, 0xFFFF7FA8, 0xFFFFAD66, 0xFFE8F0FF};
    private static final int[] ACCENT_THEME_SOFT_COLORS = {0xFFB8FFF0, 0xFFE0CCFF, 0xFFD0E4FF, 0xFFFFD2E0, 0xFFFFE0C2, 0xFFFFFFFF};
    private static final int[] ACCENT_THEME_DARK_COLORS = {0xFF286D63, 0xFF60418F, 0xFF315F9A, 0xFF8C405A, 0xFF925B2D, 0xFF657080};

    private static int accentColor() { return ACCENT_THEME_COLORS[Math.floorMod(accentThemeIndex, ACCENT_THEME_COLORS.length)]; }
    private static int accentSoftColor() { return ACCENT_THEME_SOFT_COLORS[Math.floorMod(accentThemeIndex, ACCENT_THEME_SOFT_COLORS.length)]; }
    private static int accentDarkColor() { return ACCENT_THEME_DARK_COLORS[Math.floorMod(accentThemeIndex, ACCENT_THEME_DARK_COLORS.length)]; }
    private static String accentThemeName() { return ACCENT_THEME_NAMES[Math.floorMod(accentThemeIndex, ACCENT_THEME_NAMES.length)]; }
    private static final Map<String, Object> optimizationOriginal = new LinkedHashMap<>();

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("nexus-client.properties");
    }

    private static void loadConfig() {
        Properties properties = new Properties();
        Path path = configPath();
        if (!Files.isRegularFile(path)) return;
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            coordinatesHudEnabled = Boolean.parseBoolean(properties.getProperty("coordinatesHud", "true"));
            statusIslandEnabled = Boolean.parseBoolean(properties.getProperty("statusIsland", "true"));
            biomeHudEnabled = Boolean.parseBoolean(properties.getProperty("biomeHud", "true"));
            playerStatusHudEnabled = Boolean.parseBoolean(properties.getProperty("playerStatusHud", "true"));
            compassHudEnabled = Boolean.parseBoolean(properties.getProperty("compassHud", "true"));
            keystrokesHudEnabled = Boolean.parseBoolean(properties.getProperty("keystrokesHud", "true"));
            effectsHudEnabled = Boolean.parseBoolean(properties.getProperty("effectsHud", "true"));
            durabilityHudEnabled = Boolean.parseBoolean(properties.getProperty("durabilityHud", "true"));
            heldItemHudEnabled = Boolean.parseBoolean(properties.getProperty("heldItemHud", "true"));
            crosshairAccentEnabled = Boolean.parseBoolean(properties.getProperty("crosshairAccent", "true"));
            attackCooldownHudEnabled = Boolean.parseBoolean(properties.getProperty("attackCooldownHud", "true"));
            lowHealthWarningEnabled = Boolean.parseBoolean(properties.getProperty("lowHealthWarning", "true"));
            totemCounterEnabled = Boolean.parseBoolean(properties.getProperty("totemCounter", "true"));
            lowDurabilityWarningEnabled = Boolean.parseBoolean(properties.getProperty("lowDurabilityWarning", "true"));
            targetHudEnabled = Boolean.parseBoolean(properties.getProperty("targetHud", "true"));
            hitMarkerEnabled = Boolean.parseBoolean(properties.getProperty("hitMarker", "true"));
            accentThemeIndex = Math.floorMod(Integer.parseInt(properties.getProperty("accentTheme", "0")), ACCENT_THEME_NAMES.length);
            hudPanelOpacityIndex = Math.floorMod(Integer.parseInt(properties.getProperty("hudPanelOpacity", "2")), HUD_PANEL_ALPHA.length);
            hudScaleIndex = Math.floorMod(Integer.parseInt(properties.getProperty("hudScale", "2")), HUD_SCALE_PERCENT.length);
            crosshairSizeIndex = Math.floorMod(Integer.parseInt(properties.getProperty("crosshairSize", "1")), CROSSHAIR_ARM.length);
        } catch (IOException exception) {
            LOGGER.warn("Could not load Nexus settings: {}", exception.toString());
        }
    }

    private static void saveConfig() {
        Properties properties = new Properties();
        properties.setProperty("coordinatesHud", Boolean.toString(coordinatesHudEnabled));
        properties.setProperty("statusIsland", Boolean.toString(statusIslandEnabled));
        properties.setProperty("biomeHud", Boolean.toString(biomeHudEnabled));
        properties.setProperty("playerStatusHud", Boolean.toString(playerStatusHudEnabled));
        properties.setProperty("compassHud", Boolean.toString(compassHudEnabled));
        properties.setProperty("keystrokesHud", Boolean.toString(keystrokesHudEnabled));
        properties.setProperty("effectsHud", Boolean.toString(effectsHudEnabled));
        properties.setProperty("durabilityHud", Boolean.toString(durabilityHudEnabled));
        properties.setProperty("heldItemHud", Boolean.toString(heldItemHudEnabled));
        properties.setProperty("crosshairAccent", Boolean.toString(crosshairAccentEnabled));
        properties.setProperty("attackCooldownHud", Boolean.toString(attackCooldownHudEnabled));
        properties.setProperty("lowHealthWarning", Boolean.toString(lowHealthWarningEnabled));
        properties.setProperty("totemCounter", Boolean.toString(totemCounterEnabled));
        properties.setProperty("lowDurabilityWarning", Boolean.toString(lowDurabilityWarningEnabled));
        properties.setProperty("targetHud", Boolean.toString(targetHudEnabled));
        properties.setProperty("hitMarker", Boolean.toString(hitMarkerEnabled));
        properties.setProperty("accentTheme", Integer.toString(accentThemeIndex));
        properties.setProperty("hudPanelOpacity", Integer.toString(hudPanelOpacityIndex));
        properties.setProperty("hudScale", Integer.toString(hudScaleIndex));
        properties.setProperty("crosshairSize", Integer.toString(crosshairSizeIndex));
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "Nexus Client settings");
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not save Nexus settings: {}", exception.toString());
        }
    }

    @Override
    public void onInitializeClient() {
        loadConfig();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            long handle = client.getWindow().getHandle();
            boolean menuDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            boolean gammaDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
            if (menuDown && !menuWasDown && client.currentScreen == null) client.setScreen(new NexusMenu());
            if (gammaDown && !gammaKeyWasDown && client.player != null) OptionModule.MAX_GAMMA.toggle(client);
            menuWasDown = menuDown;
            gammaKeyWasDown = gammaDown;
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;
            context.getMatrices().push();
            try {
                float scale = hudScaleFactor();
                float centerX = client.getWindow().getScaledWidth() / 2.0f;
                float centerY = client.getWindow().getScaledHeight() / 2.0f;
                context.getMatrices().translate(centerX, centerY, 0.0f);
                context.getMatrices().scale(scale, scale, 1.0f);
                context.getMatrices().translate(-centerX, -centerY, 0.0f);
            if (statusIslandEnabled) renderStatusIsland(client, context);
            if (playerStatusHudEnabled) renderPlayerStatusHud(client, context);
            if (compassHudEnabled) renderCompassHud(client, context);
            if (keystrokesHudEnabled) renderKeystrokesHud(client, context);
            if (effectsHudEnabled) renderEffectsHud(client, context);
            if (durabilityHudEnabled) renderDurabilityHud(client, context);
            if (heldItemHudEnabled) renderHeldItemHud(client, context);
            if (crosshairAccentEnabled) renderCrosshairAccent(client, context);
            if (attackCooldownHudEnabled) renderAttackCooldownHud(client, context);
            if (lowHealthWarningEnabled) renderLowHealthWarning(client, context);
            if (totemCounterEnabled) renderTotemCounter(client, context);
            if (lowDurabilityWarningEnabled) renderLowDurabilityWarning(client, context);
            if (targetHudEnabled) renderTargetHud(client, context);
            if (hitMarkerEnabled) renderHitMarker(client, context);
            if (coordinatesHudEnabled) {
                var pos = client.player.getBlockPos();
                String coordinates = String.format(java.util.Locale.ROOT, "XYZ  %d  /  %d  /  %d", pos.getX(), pos.getY(), pos.getZ());
                context.drawText(client.textRenderer, coordinates, 8, 8, 0xFFFFFFFF, true);
            }
            if (biomeHudEnabled) {
                var pos = client.player.getBlockPos();
                String biome = client.world.getBiome(pos).getKey()
                    .map(key -> key.getValue().getPath().replace('_', ' ')).orElse("unknown");
                String dimension = client.world.getRegistryKey().getValue().getPath().replace('_', ' ');
                context.drawText(client.textRenderer, "BIOME  " + biome + "  /  " + dimension,
                    8, coordinatesHudEnabled ? 20 : 8, 0xFFB9C7D9, true);
            }
            } finally {
                context.getMatrices().pop();
            }
        });
        LOGGER.info("Nexus Client loaded. Right Shift opens the menu; G toggles Max Gamma.");
    }

    private static java.util.UUID hitMarkerTargetId;
    private static float hitMarkerLastHealth = -1.0f;
    private static int hitMarkerFrames;

    private static void renderHitMarker(MinecraftClient client, DrawContext context) {
        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            java.util.UUID targetId = target.getUuid();
            float currentHealth = target.getHealth() + target.getAbsorptionAmount();
            if (!targetId.equals(hitMarkerTargetId)) {
                hitMarkerTargetId = targetId;
                hitMarkerLastHealth = currentHealth;
            } else {
                if (hitMarkerLastHealth >= 0.0f && currentHealth < hitMarkerLastHealth - 0.01f) {
                    hitMarkerFrames = 8;
                }
                hitMarkerLastHealth = currentHealth;
            }
        }
        if (hitMarkerFrames <= 0) return;
        hitMarkerFrames--;
        int centerX = client.getWindow().getScaledWidth() / 2;
        int centerY = client.getWindow().getScaledHeight() / 2;
        int alpha = 100 + hitMarkerFrames * 19;
        int color = (alpha << 24) | 0xFFFFFF;
        int shadow = 0xB9000000;
        for (int i = 0; i < 4; i++) {
            int offset = 5 + i;
            int x1 = centerX - offset;
            int x2 = centerX + offset;
            int y1 = centerY - offset;
            int y2 = centerY + offset;
            context.fill(x1 - 1, y1 - 1, x1 + 2, y1 + 2, shadow);
            context.fill(x2 - 1, y1 - 1, x2 + 2, y1 + 2, shadow);
            context.fill(x1 - 1, y2 - 1, x1 + 2, y2 + 2, shadow);
            context.fill(x2 - 1, y2 - 1, x2 + 2, y2 + 2, shadow);
            context.fill(x1, y1, x1 + 1, y1 + 1, color);
            context.fill(x2, y1, x2 + 1, y1 + 1, color);
            context.fill(x1, y2, x1 + 1, y2 + 1, color);
            context.fill(x2, y2, x2 + 1, y2 + 1, color);
        }
    }
    private static void renderTargetHud(MinecraftClient client, DrawContext context) {
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        String name = target.getDisplayName().getString();
        if (name.length() > 22) name = name.substring(0, 21) + "…";
        float health = Math.max(0.0f, target.getHealth());
        float maxHealth = Math.max(1.0f, target.getMaxHealth());
        float ratio = Math.max(0.0f, Math.min(1.0f, health / maxHealth));
        int centerX = client.getWindow().getScaledWidth() / 2;
        int x = centerX + 82;
        int y = client.getWindow().getScaledHeight() / 2 - 34;
        int width = 132;
        context.fill(x, y, x + width, y + 42, hudPanelBackgroundColor());
        context.fill(x, y, x + width, y + 2, accentColor());
        context.drawText(client.textRenderer, name, x + 9, y + 7, 0xFFE8EEF7, true);
        String healthText = String.format(java.util.Locale.ROOT, "%.1f / %.1f HP", health, maxHealth);
        context.drawText(client.textRenderer, healthText, x + 9, y + 20, 0xFF9BAABD, false);
        context.fill(x + 9, y + 33, x + width - 9, y + 37, 0xFF344154);
        int fill = Math.round((width - 18) * ratio);
        int color = ratio > 0.5f ? accentColor() : ratio > 0.25f ? 0xFFFFB65C : 0xFFE86B78;
        if (fill > 0) context.fill(x + 9, y + 33, x + 9 + fill, y + 37, color);
    }

    private static void renderLowDurabilityWarning(MinecraftClient client, DrawContext context) {
        try {
            List<String> warnings = new ArrayList<>();
            Object held = client.player.getClass().getMethod("getMainHandStack").invoke(client.player);
            collectDurabilityWarning(held, "HELD ITEM", warnings);
            Object inventory = client.player.getClass().getMethod("getInventory").invoke(client.player);
            Object armorRaw = inventory.getClass().getField("armor").get(inventory);
            if (armorRaw instanceof Iterable<?> armor) {
                int slot = 0;
                for (Object stack : armor) collectDurabilityWarning(stack, "ARMOR " + (++slot), warnings);
            }
            if (warnings.isEmpty()) return;
            String message = "LOW DURABILITY  ·  " + String.join("  /  ", warnings);
            if (message.length() > 52) message = message.substring(0, 49) + "...";
            int width = client.textRenderer.getWidth(message) + 22;
            int centerX = client.getWindow().getScaledWidth() / 2;
            int x = centerX - width / 2;
            int y = 91;
            long phase = System.currentTimeMillis() % 1200L;
            int alpha = 170 + (int) (55 * (0.5 + 0.5 * Math.sin(phase * Math.PI * 2.0 / 1200.0)));
            int accent = (alpha << 24) | 0xB66A35;
            context.fill(x, y, x + width, y + 23, hudPanelBackgroundColor());
            context.fill(x, y, x + width, y + 2, accent);
            context.drawText(client.textRenderer, message, x + 11, y + 8, 0xFFFFC078, true);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void collectDurabilityWarning(Object stack, String label, List<String> warnings)
            throws ReflectiveOperationException {
        if (stack == null) return;
        int maxDamage = ((Number) stack.getClass().getMethod("getMaxDamage").invoke(stack)).intValue();
        if (maxDamage <= 0) return;
        int damage = ((Number) stack.getClass().getMethod("getDamage").invoke(stack)).intValue();
        int remaining = Math.max(0, maxDamage - damage);
        if (remaining / (float) maxDamage > 0.15f) return;
        Object name = stack.getClass().getMethod("getName").invoke(stack);
        String itemName = String.valueOf(name.getClass().getMethod("getString").invoke(name));
        warnings.add(label + ": " + itemName + " " + Math.round(remaining * 100.0f / maxDamage) + "%");
    }

    private static void renderTotemCounter(MinecraftClient client, DrawContext context) {
        try {
            Object inventory = client.player.getClass().getMethod("getInventory").invoke(client.player);
            int count = 0;
            for (String fieldName : new String[] {"main", "offHand"}) {
                Object raw = inventory.getClass().getField(fieldName).get(inventory);
                if (!(raw instanceof Iterable<?> stacks)) continue;
                for (Object stack : stacks) {
                    Object item = stack.getClass().getMethod("getItem").invoke(stack);
                    if ("minecraft:totem_of_undying".equals(Registries.ITEM.getId((net.minecraft.item.Item) item).toString())) {
                        count += ((Number) stack.getClass().getMethod("getCount").invoke(stack)).intValue();
                    }
                }
            }
            String label = "TOTEMS  " + count;
            int screenWidth = client.getWindow().getScaledWidth();
            int x = screenWidth / 2 - 43;
            int y = client.getWindow().getScaledHeight() - 55;
            int width = client.textRenderer.getWidth(label) + 20;
            int accent = count > 0 ? accentColor() : 0xFFE86B78;
            context.fill(x, y, x + width, y + 22, hudPanelBackgroundColor());
            context.fill(x, y, x + width, y + 2, accent);
            context.drawText(client.textRenderer, label, x + 10, y + 8, 0xFFE8EEF7, true);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void renderLowHealthWarning(MinecraftClient client, DrawContext context) {
        float health = client.player.getHealth();
        if (health > 6.0f || client.player.isCreative() || client.player.isSpectator()) return;
        long phase = System.currentTimeMillis() % 1000L;
        int alpha = 150 + (int) (75.0 * (0.5 + 0.5 * Math.sin(phase * Math.PI * 2.0 / 1000.0)));
        int screenWidth = client.getWindow().getScaledWidth();
        int centerX = screenWidth / 2;
        int y = 48;
        String title = "LOW HEALTH";
        String detail = String.format(java.util.Locale.ROOT, "%.1f HP  ·  TAKE COVER", health);
        int width = Math.max(client.textRenderer.getWidth(title), client.textRenderer.getWidth(detail)) + 28;
        int left = centerX - width / 2;
        int tint = (alpha << 24) | 0x6D1824;
        context.fill(left, y, left + width, y + 37, hudPanelBackgroundColor());
        context.fill(left, y, left + width, y + 2, tint);
        context.fill(left, y + 2, left + 3, y + 37, tint);
        context.drawText(client.textRenderer, title, centerX - client.textRenderer.getWidth(title) / 2,
            y + 7, 0xFFFF7782, true);
        context.drawText(client.textRenderer, detail, centerX - client.textRenderer.getWidth(detail) / 2,
            y + 21, 0xFFE8EEF7, true);
    }

    private static void renderAttackCooldownHud(MinecraftClient client, DrawContext context) {
        float progress = Math.max(0.0f, Math.min(1.0f, client.player.getAttackCooldownProgress(0.0f)));
        int centerX = client.getWindow().getScaledWidth() / 2;
        int y = client.getWindow().getScaledHeight() / 2 + 14;
        int left = centerX - 22;
        int color = progress >= 0.99f ? accentColor() : progress >= 0.65f ? 0xFFFFB65C : 0xFFE86B78;
        context.fill(left - 2, y - 2, left + 46, y + 5, hudPanelBackgroundColor());
        context.fill(left, y, left + 42, y + 3, 0xFF344154);
        int fill = Math.round(42 * progress);
        if (fill > 0) context.fill(left, y, left + fill, y + 3, color);
        String label = "ATTACK " + Math.round(progress * 100) + "%";
        int textWidth = client.textRenderer.getWidth(label);
        context.drawText(client.textRenderer, label, centerX - textWidth / 2, y + 7, 0xFFE8EEF7, true);
    }

    private static void renderCrosshairAccent(MinecraftClient client, DrawContext context) {
        int centerX = client.getWindow().getScaledWidth() / 2;
        int centerY = client.getWindow().getScaledHeight() / 2;
        int arm = CROSSHAIR_ARM[Math.floorMod(crosshairSizeIndex, CROSSHAIR_ARM.length)];
        int gap = CROSSHAIR_GAP[Math.floorMod(crosshairSizeIndex, CROSSHAIR_GAP.length)];
        int color = accentColor();
        int thickness = crosshairSizeIndex == 0 ? 1 : 2;
        int[][] segments = {
            {centerX - thickness / 2, centerY - gap - arm, centerX + (thickness + 1) / 2, centerY - gap},
            {centerX - thickness / 2, centerY + gap, centerX + (thickness + 1) / 2, centerY + gap + arm},
            {centerX - gap - arm, centerY - thickness / 2, centerX - gap, centerY + (thickness + 1) / 2},
            {centerX + gap, centerY - thickness / 2, centerX + gap + arm, centerY + (thickness + 1) / 2}
        };
        for (int[] segment : segments) {
            context.fill(segment[0] - 1, segment[1] - 1, segment[2] + 1, segment[3] + 1, 0xD9000000);
            context.fill(segment[0], segment[1], segment[2], segment[3], color);
        }
        context.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, 0xFFFFFFFF);
    }

    private static void renderStatusIsland(MinecraftClient client, DrawContext context) {
        int screenWidth = client.getWindow().getScaledWidth();
        int x = screenWidth / 2 - 145;
        int y = 7;
        context.fill(x + 9, y, x + 281, y + 31, hudPanelBackgroundColor());
        context.fill(x + 3, y + 5, x + 287, y + 26, hudPanelBackgroundColor());
        context.fill(x + 9, y + 1, x + 281, y + 30, hudPanelBackgroundColor());
        int fps = client.getCurrentFps();
        int ping = -1;
        try {
            Object handler = client.getClass().getMethod("getNetworkHandler").invoke(client);
            if (handler != null) {
                Object entry = handler.getClass().getMethod("getPlayerListEntry", java.util.UUID.class).invoke(handler, client.player.getUuid());
                if (entry != null) ping = ((Number) entry.getClass().getMethod("getLatency").invoke(entry)).intValue();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        String kyiv = ZonedDateTime.now(ZoneId.of("Europe/Kyiv")).format(DateTimeFormatter.ofPattern("HH:mm"));
        String moscow = ZonedDateTime.now(ZoneId.of("Europe/Moscow")).format(DateTimeFormatter.ofPattern("HH:mm"));
        context.drawText(client.textRenderer, "NEXUS", x + 17, y + 12, accentColor(), false);
        context.drawText(client.textRenderer, "FPS " + fps, x + 78, y + 12, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, "PING " + (ping < 0 ? "--" : ping + "ms"), x + 129, y + 12, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, "KYIV " + kyiv, x + 201, y + 7, 0xFFB9C7D9, false);
        context.drawText(client.textRenderer, "MSK " + moscow, x + 201, y + 18, 0xFFB9C7D9, false);
    }

    private static void renderKeystrokesHud(MinecraftClient client, DrawContext context) {
        int x = client.getWindow().getScaledWidth() - 91;
        int y = client.getWindow().getScaledHeight() - 92;
        drawKey(client, context, "W", x + 30, y, client.options.forwardKey.isPressed());
        drawKey(client, context, "A", x, y + 30, client.options.leftKey.isPressed());
        drawKey(client, context, "S", x + 30, y + 30, client.options.backKey.isPressed());
        drawKey(client, context, "D", x + 60, y + 30, client.options.rightKey.isPressed());
        drawKey(client, context, "SPACE", x, y + 60, client.options.jumpKey.isPressed(), 90);
    }

    private static void drawKey(MinecraftClient client, DrawContext context, String label,
            int x, int y, boolean pressed) {
        drawKey(client, context, label, x, y, pressed, 28);
    }

    private static void drawKey(MinecraftClient client, DrawContext context, String label,
            int x, int y, boolean pressed, int width) {
        int background = pressed ? accentColor() : 0xD9101724;
        int foreground = pressed ? 0xFF101722 : 0xFFE8EEF7;
        context.fill(x, y, x + width, y + 26, background);
        context.fill(x, y, x + width, y + 1, pressed ? 0xFFB4FFF0 : 0xFF405067);
        int textWidth = client.textRenderer.getWidth(label);
        context.drawText(client.textRenderer, label, x + (width - textWidth) / 2, y + 9, foreground, false);
    }

    private static void renderEffectsHud(MinecraftClient client, DrawContext context) {
        try {
            Object raw = client.player.getClass().getMethod("getStatusEffects").invoke(client.player);
            if (!(raw instanceof Iterable<?> effects)) return;
            int x = client.getWindow().getScaledWidth() - 154;
            int y = 42;
            int row = 0;
            for (Object instance : effects) {
                if (row >= 8) break;
                Object entry = instance.getClass().getMethod("getEffectType").invoke(instance);
                Object effect = entry.getClass().getMethod("value").invoke(entry);
                Object name = effect.getClass().getMethod("getName").invoke(effect);
                String label = String.valueOf(name.getClass().getMethod("getString").invoke(name));
                int duration = ((Number) instance.getClass().getMethod("getDuration").invoke(instance)).intValue();
                int amplifier = ((Number) instance.getClass().getMethod("getAmplifier").invoke(instance)).intValue();
                String time = duration < 0 ? "∞" : String.format(java.util.Locale.ROOT, "%d:%02d", duration / 1200, (duration / 20) % 60);
                String level = amplifier > 0 ? " " + (amplifier + 1) : "";
                String line = label + level + "  " + time;
                int width = Math.min(148, client.textRenderer.getWidth(line) + 12);
                context.fill(x + 154 - width, y + row * 17 - 2, x + 154, y + row * 17 + 13, hudPanelBackgroundColor());
                context.drawText(client.textRenderer, line, x + 160 - width, y + row * 17, 0xFFE8EEF7, true);
                row++;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void renderHeldItemHud(MinecraftClient client, DrawContext context) {
        try {
            Object stack = client.player.getClass().getMethod("getMainHandStack").invoke(client.player);
            int maxDamage = ((Number) stack.getClass().getMethod("getMaxDamage").invoke(stack)).intValue();
            if (maxDamage <= 0) return;
            int damage = ((Number) stack.getClass().getMethod("getDamage").invoke(stack)).intValue();
            int remaining = Math.max(0, maxDamage - damage);
            Object name = stack.getClass().getMethod("getName").invoke(stack);
            String itemName = String.valueOf(name.getClass().getMethod("getString").invoke(name));
            int x = 8;
            int y = client.getWindow().getScaledHeight() - 54;
            float ratio = remaining / (float) maxDamage;
            int color = ratio > 0.5f ? accentColor() : ratio > 0.2f ? 0xFFFFB65C : 0xFFE86B78;
            context.fill(x - 4, y - 4, x + 184, y + 17, hudPanelBackgroundColor());
            context.drawText(client.textRenderer, itemName + "  " + remaining + " / " + maxDamage,
                x, y, 0xFFE8EEF7, true);
            context.fill(x, y + 11, x + 176, y + 14, 0xFF344154);
            context.fill(x, y + 11, x + Math.round(176 * ratio), y + 14, color);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void renderDurabilityHud(MinecraftClient client, DrawContext context) {
        try {
            Object inventory = client.player.getClass().getMethod("getInventory").invoke(client.player);
            Object armorRaw = inventory.getClass().getField("armor").get(inventory);
            if (!(armorRaw instanceof Iterable<?> armor)) return;
            int screenWidth = client.getWindow().getScaledWidth();
            int y = client.getWindow().getScaledHeight() - 112;
            int row = 0;
            for (Object stack : armor) {
                if (stack == null) continue;
                int maxDamage = ((Number) stack.getClass().getMethod("getMaxDamage").invoke(stack)).intValue();
                if (maxDamage <= 0) continue;
                int damage = ((Number) stack.getClass().getMethod("getDamage").invoke(stack)).intValue();
                int remaining = Math.max(0, maxDamage - damage);
                float ratio = remaining / (float) maxDamage;
                String label = "ARMOR " + remaining + " / " + maxDamage;
                int x = screenWidth - 142;
                int yy = y + row * 18;
                context.fill(x - 5, yy - 3, screenWidth - 8, yy + 13, hudPanelBackgroundColor());
                context.drawText(client.textRenderer, label, x, yy, 0xFFE8EEF7, true);
                int color = ratio > 0.5f ? accentColor() : ratio > 0.2f ? 0xFFFFB65C : 0xFFE86B78;
                context.fill(x, yy + 10, screenWidth - 14, yy + 12, 0xFF344154);
                context.fill(x, yy + 10, x + Math.round(122 * ratio), yy + 12, color);
                row++;
                if (row >= 4) break;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void renderCompassHud(MinecraftClient client, DrawContext context) {
        String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int index = Math.floorMod((int) Math.floor((client.player.getYaw() + 22.5f) / 45.0f), 8);
        String direction = directions[index];
        int x = client.getWindow().getScaledWidth() - 76;
        int y = 8;
        context.fill(x - 8, y - 5, x + 66, y + 22, hudPanelBackgroundColor());
        context.fill(x - 8, y - 5, x + 66, y - 4, accentColor());
        context.drawText(client.textRenderer, "FACING", x, y, 0xFF8494AA, false);
        int color = direction.equals("N") ? 0xFFFF777F : 0xFFE8EEF7;
        context.drawText(client.textRenderer, direction, x, y + 11, color, false);
    }

    private static void renderPlayerStatusHud(MinecraftClient client, DrawContext context) {
        int x = 8;
        int y = client.getWindow().getScaledHeight() - 31;
        float health = Math.max(0.0f, client.player.getHealth());
        float maxHealth = Math.max(1.0f, client.player.getMaxHealth());
        int food = client.player.getHungerManager().getFoodLevel();
        int armor = client.player.getArmor();
        context.fill(x - 4, y - 5, x + 278, y + 25, hudPanelBackgroundColor());
        context.fill(x - 4, y - 5, x + 278, y - 4, accentColor());
        drawStatusMeter(client, context, "HP", String.format(java.util.Locale.ROOT, "%.0f", health),
            health / maxHealth, x, y, 0xFFE86B78);
        drawStatusMeter(client, context, "FOOD", Integer.toString(food),
            food / 20.0f, x + 96, y, 0xFFFFB65C);
        drawStatusMeter(client, context, "ARMOR", Integer.toString(armor),
            armor / 20.0f, x + 192, y, 0xFF69A9F5);
    }

    private static void drawStatusMeter(MinecraftClient client, DrawContext context, String label,
            String value, float progress, int x, int y, int color) {
        context.drawText(client.textRenderer, label + " " + value, x, y, 0xFFE8EEF7, false);
        int barY = y + 12;
        context.fill(x, barY, x + 78, barY + 4, 0xFF344154);
        int fill = Math.max(0, Math.min(78, Math.round(78 * progress)));
        if (fill > 0) context.fill(x, barY, x + fill, barY + 4, color);
    }

    private static void applyOptimization(MinecraftClient client, boolean enable) {
        String[][] settings = {{"getViewDistance", "6"}, {"getEntityDistanceScaling", "0.5"}, {"getEntityShadows", "false"}, {"getBiomeBlendRadius", "0"}, {"getCloudRenderMode", "OFF"}};
        for (String[] setting : settings) {
            try {
                Object option = client.options.getClass().getMethod(setting[0]).invoke(client.options);
                Object current = option.getClass().getMethod("getValue").invoke(option);
                if (enable) optimizationOriginal.putIfAbsent(setting[0], current);
                Object desired = enable ? parseForType(setting[1], current) : optimizationOriginal.get(setting[0]);
                if (desired == null) continue;
                Method setter = null;
                for (Method method : option.getClass().getMethods()) if (method.getName().equals("setValue") && method.getParameterCount() == 1) { setter = method; break; }
                if (setter != null) setter.invoke(option, desired);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        if (!enable) optimizationOriginal.clear();
        optimizationEnabled = enable;
    }

    private static Object parseForType(String value, Object sample) {
        if (sample instanceof Boolean) return Boolean.parseBoolean(value);
        if (sample instanceof Integer) return Integer.parseInt(value);
        if (sample instanceof Double) return Double.parseDouble(value);
        if (sample instanceof Float) return Float.parseFloat(value);
        if (sample != null && sample.getClass().isEnum()) {
            for (Object constant : sample.getClass().getEnumConstants()) if (((Enum<?>) constant).name().equalsIgnoreCase(value)) return constant;
        }
        return null;
    }

    private enum Group { WORLD, CAMERA, HUD, QUALITY }

    /*
     * These modules deliberately use the Minecraft option API rather than
     * pretending that a visual-only button is a working render feature.
     * A module is shown as unavailable when the current game version does not
     * expose the option getter.
     */
    private enum OptionModule {
        MAX_GAMMA("Fullbright / Gamma", "getGamma", 16.0, Group.WORLD),
        VIEW_DISTANCE("View Distance", "getViewDistance", 16, Group.WORLD),
        ENTITY_DISTANCE("Entity Distance", "getEntityDistanceScaling", 2.0, Group.WORLD),
        HIDE_LIGHTNING("Hide Lightning Flashes", "getHideLightningFlashes", true, Group.WORLD),
        DARKNESS_EFFECT("Reduce Darkness", "getDarknessEffectScale", 0.0, Group.WORLD),

        FOV("Field of View", "getFov", 110, Group.CAMERA),
        VIEW_BOBBING("View Bobbing", "getBobView", false, Group.CAMERA),
        AUTO_JUMP("Auto Jump", "getAutoJump", false, Group.CAMERA),
        DISTORTION("Distortion Effect", "getDistortionEffectScale", 0.0, Group.CAMERA),
        DAMAGE_TILT("Damage Tilt", "getDamageTiltStrength", 0.0, Group.CAMERA),

        CHAT_OPACITY("Chat Opacity", "getChatOpacity", 1.0, Group.HUD),
        CHAT_SCALE("Chat Scale", "getChatScale", 1.0, Group.HUD),
        TEXT_BACKGROUND("Text Background", "getTextBackgroundOpacity", 0.5, Group.HUD),
        GUI_SCALE("GUI Scale", "getGuiScale", 3, Group.HUD),
        SPRINT_TOGGLE("Toggle Sprint", "getSprintToggled", true, Group.HUD),
        COORDINATES_HUD("Coordinates HUD", "", true, Group.HUD),
        STATUS_ISLAND("FPS / Ping / Clock Island", "", true, Group.HUD),
        BIOME_HUD("Biome / Dimension HUD", "", true, Group.HUD),
        PLAYER_STATUS_HUD("Health / Food / Armor HUD", "", true, Group.HUD),
        COMPASS_HUD("Direction / Compass HUD", "", true, Group.HUD),
        KEYSTROKES_HUD("WASD / Jump Keystrokes HUD", "", true, Group.HUD),
        EFFECTS_HUD("Active Effects HUD", "", true, Group.HUD),
        DURABILITY_HUD("Armor Durability HUD", "", true, Group.HUD),
        HELD_ITEM_HUD("Held Item Durability HUD", "", true, Group.HUD),
        CROSSHAIR_ACCENT("Custom Crosshair Accent", "", true, Group.HUD),
        CROSSHAIR_SIZE("Crosshair Size", "", true, Group.HUD),
        ATTACK_COOLDOWN_HUD("Attack Cooldown HUD", "", true, Group.HUD),
        LOW_HEALTH_WARNING("Low Health Warning", "", true, Group.HUD),
        TOTEM_COUNTER("Totem Counter HUD", "", true, Group.HUD),
        LOW_DURABILITY_WARNING("Low Durability Warning", "", true, Group.HUD),
        TARGET_HUD("Target HUD", "", true, Group.HUD),
        HIT_MARKER("Hit Marker", "", true, Group.HUD),
        COLOR_THEME("Accent Color Theme", "", true, Group.QUALITY),
        HUD_PANEL_OPACITY("HUD Panel Opacity", "", true, Group.HUD),
        HUD_SCALE("HUD Scale", "", true, Group.HUD),
        OPTIMIZATION("Low-End PC Optimization", "", true, Group.QUALITY),

        ENTITY_SHADOWS("Entity Shadows", "getEntityShadows", false, Group.QUALITY),
        GLINT_SPEED("Enchantment Glint Speed", "getGlintSpeed", 0.5, Group.QUALITY),
        GLINT_STRENGTH("Enchantment Glint Strength", "getGlintStrength", 0.5, Group.QUALITY),
        BIOME_BLEND("Biome Blend", "getBiomeBlendRadius", 5, Group.QUALITY),
        SNEAK_TOGGLE("Toggle Sneak", "getSneakToggled", true, Group.QUALITY),
        CLOUDS("Cloud Render", "getCloudRenderMode", "OFF", Group.QUALITY),
        PARTICLES("Particle Quality", "getParticles", "MINIMAL", Group.QUALITY),
        VSYNC("Vertical Sync", "getEnableVsync", false, Group.QUALITY),
        MAX_FPS("FPS Limit", "getMaxFps", 120, Group.QUALITY),
        MIPMAPS("Mipmap Levels", "getMipmapLevels", 4, Group.QUALITY),
        ENTITY_OUTLINES("Entity Outlines", "getEntityOutlines", true, Group.WORLD);

        final String label;
        final String getter;
        final Object target;
        final Group group;
        Object originalNumericValue;

        OptionModule(String label, String getter, Object target, Group group) {
            this.label = label;
            this.getter = getter;
            this.target = target;
            this.group = group;
        }

        private Object option(MinecraftClient client) throws ReflectiveOperationException {
            return client.options.getClass().getMethod(getter).invoke(client.options);
        }

        private Object value(MinecraftClient client) throws ReflectiveOperationException {
            Object option = option(client);
            return option.getClass().getMethod("getValue").invoke(option);
        }

        boolean supported(MinecraftClient client) {
            if (this == COORDINATES_HUD || this == STATUS_ISLAND || this == BIOME_HUD || this == PLAYER_STATUS_HUD || this == COMPASS_HUD || this == KEYSTROKES_HUD || this == EFFECTS_HUD || this == DURABILITY_HUD || this == HELD_ITEM_HUD || this == CROSSHAIR_ACCENT || this == CROSSHAIR_SIZE || this == ATTACK_COOLDOWN_HUD || this == LOW_HEALTH_WARNING || this == TOTEM_COUNTER || this == LOW_DURABILITY_WARNING || this == TARGET_HUD || this == HIT_MARKER || this == COLOR_THEME || this == HUD_PANEL_OPACITY || this == HUD_SCALE || this == OPTIMIZATION) return true;
            try {
                Object option = option(client);
                option.getClass().getMethod("getValue");
                for (Method method : option.getClass().getMethods()) {
                    if (method.getName().equals("setValue") && method.getParameterCount() == 1) return true;
                }
                return false;
            } catch (ReflectiveOperationException | RuntimeException exception) {
                return false;
            }
        }

        String displayValue(MinecraftClient client) {
            if (this == COORDINATES_HUD) return coordinatesHudEnabled ? "ON" : "OFF";
            if (this == STATUS_ISLAND) return statusIslandEnabled ? "ON" : "OFF";
            if (this == BIOME_HUD) return biomeHudEnabled ? "ON" : "OFF";
            if (this == PLAYER_STATUS_HUD) return playerStatusHudEnabled ? "ON" : "OFF";
            if (this == COMPASS_HUD) return compassHudEnabled ? "ON" : "OFF";
            if (this == KEYSTROKES_HUD) return keystrokesHudEnabled ? "ON" : "OFF";
            if (this == EFFECTS_HUD) return effectsHudEnabled ? "ON" : "OFF";
            if (this == DURABILITY_HUD) return durabilityHudEnabled ? "ON" : "OFF";
            if (this == HELD_ITEM_HUD) return heldItemHudEnabled ? "ON" : "OFF";
            if (this == CROSSHAIR_ACCENT) return crosshairAccentEnabled ? "ON" : "OFF";
            if (this == CROSSHAIR_SIZE) return crosshairSizeLabel();
            if (this == ATTACK_COOLDOWN_HUD) return attackCooldownHudEnabled ? "ON" : "OFF";
            if (this == LOW_HEALTH_WARNING) return lowHealthWarningEnabled ? "ON" : "OFF";
            if (this == TOTEM_COUNTER) return totemCounterEnabled ? "ON" : "OFF";
            if (this == LOW_DURABILITY_WARNING) return lowDurabilityWarningEnabled ? "ON" : "OFF";
            if (this == TARGET_HUD) return targetHudEnabled ? "ON" : "OFF";
            if (this == HIT_MARKER) return hitMarkerEnabled ? "ON" : "OFF";
            if (this == COLOR_THEME) return accentThemeName();
            if (this == HUD_PANEL_OPACITY) return hudPanelOpacityLabel();
            if (this == HUD_SCALE) return hudScaleLabel();
            if (this == OPTIMIZATION) return optimizationEnabled ? "ON" : "OFF";
            try {
                Object current = value(client);
                if (current instanceof Boolean b) return b ? "ON" : "OFF";
                if (current instanceof Number n) {
                    if (n.doubleValue() == Math.rint(n.doubleValue())) return String.valueOf(n.intValue());
                    return String.format(java.util.Locale.ROOT, "%.2f", n.doubleValue());
                }
                return String.valueOf(current);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                return "UNAVAILABLE";
            }
        }

        void toggle(MinecraftClient client) {
            if (this == COORDINATES_HUD) { coordinatesHudEnabled = !coordinatesHudEnabled; saveConfig(); return; }
            if (this == STATUS_ISLAND) { statusIslandEnabled = !statusIslandEnabled; saveConfig(); return; }
            if (this == BIOME_HUD) { biomeHudEnabled = !biomeHudEnabled; saveConfig(); return; }
            if (this == PLAYER_STATUS_HUD) { playerStatusHudEnabled = !playerStatusHudEnabled; saveConfig(); return; }
            if (this == COMPASS_HUD) { compassHudEnabled = !compassHudEnabled; saveConfig(); return; }
            if (this == KEYSTROKES_HUD) { keystrokesHudEnabled = !keystrokesHudEnabled; saveConfig(); return; }
            if (this == EFFECTS_HUD) { effectsHudEnabled = !effectsHudEnabled; saveConfig(); return; }
            if (this == DURABILITY_HUD) { durabilityHudEnabled = !durabilityHudEnabled; saveConfig(); return; }
            if (this == HELD_ITEM_HUD) { heldItemHudEnabled = !heldItemHudEnabled; saveConfig(); return; }
            if (this == CROSSHAIR_ACCENT) { crosshairAccentEnabled = !crosshairAccentEnabled; saveConfig(); return; }
            if (this == CROSSHAIR_SIZE) { crosshairSizeIndex = (crosshairSizeIndex + 1) % CROSSHAIR_ARM.length; saveConfig(); return; }
            if (this == ATTACK_COOLDOWN_HUD) { attackCooldownHudEnabled = !attackCooldownHudEnabled; saveConfig(); return; }
            if (this == LOW_HEALTH_WARNING) { lowHealthWarningEnabled = !lowHealthWarningEnabled; saveConfig(); return; }
            if (this == TOTEM_COUNTER) { totemCounterEnabled = !totemCounterEnabled; saveConfig(); return; }
            if (this == LOW_DURABILITY_WARNING) { lowDurabilityWarningEnabled = !lowDurabilityWarningEnabled; saveConfig(); return; }
            if (this == TARGET_HUD) { targetHudEnabled = !targetHudEnabled; saveConfig(); return; }
            if (this == HIT_MARKER) { hitMarkerEnabled = !hitMarkerEnabled; saveConfig(); return; }
            if (this == COLOR_THEME) { accentThemeIndex = (accentThemeIndex + 1) % ACCENT_THEME_NAMES.length; saveConfig(); return; }
            if (this == HUD_PANEL_OPACITY) { hudPanelOpacityIndex = (hudPanelOpacityIndex + 1) % HUD_PANEL_ALPHA.length; saveConfig(); return; }
            if (this == HUD_SCALE) { hudScaleIndex = (hudScaleIndex + 1) % HUD_SCALE_PERCENT.length; saveConfig(); return; }
            if (this == OPTIMIZATION) { applyOptimization(client, !optimizationEnabled); return; }
            try {
                Object option = option(client);
                Object current = option.getClass().getMethod("getValue").invoke(option);
                Object next;
                if (current instanceof Boolean b) {
                    next = !b;
                } else {
                    if (originalNumericValue == null) originalNumericValue = current;
                    boolean atPreset = current.equals(convert(target, current.getClass()));
                    next = atPreset ? originalNumericValue : convert(target, current.getClass());
                }

                Method setter = null;
                for (Method method : option.getClass().getMethods()) {
                    if (method.getName().equals("setValue") && method.getParameterCount() == 1) {
                        Class<?> parameter = method.getParameterTypes()[0];
                        if (next == null || parameter.isAssignableFrom(next.getClass())
                                || (parameter.isPrimitive() && next instanceof Number)) {
                            setter = method;
                            break;
                        }
                    }
                }
                if (setter == null) throw new NoSuchMethodException("compatible setValue method");
                setter.invoke(option, next);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                LOGGER.warn("Could not apply '{}': {}", label, exception.toString());
            }
        }

        private static Object convert(Object value, Class<?> type) {
            if (type.isEnum() && value instanceof String name) {
                for (Object constant : type.getEnumConstants()) {
                    if (((Enum<?>) constant).name().equalsIgnoreCase(name)) return constant;
                }
                return null;
            }
            if (!(value instanceof Number n)) return value;
            if (type == Integer.class || type == int.class) return n.intValue();
            if (type == Double.class || type == double.class) return n.doubleValue();
            if (type == Float.class || type == float.class) return n.floatValue();
            if (type == Long.class || type == long.class) return n.longValue();
            return value;
        }
    }

    private static final class NexusMenu extends Screen {
        private Group selected = Group.WORLD;
        private static final int W = 760;
        private static final int H = 430;
        private static final int SIDEBAR = 158;
        private int left, top, panelWidth, panelHeight, sidebarWidth, scroll;
        private String searchQuery = "";
        private boolean searchFocused;
        private boolean activeOnly;
        private static final int CARD_HEIGHT = 68;
        private static final int CARD_GAP = 10;

        NexusMenu() {
            super(Text.literal("Nexus Client"));
        }

        @Override
        protected void init() {
            panelWidth = Math.min(W, width - 32);
            panelHeight = Math.min(H, height - 32);
            left = (width - panelWidth) / 2;
            top = (height - panelHeight) / 2;
            sidebarWidth = Math.min(SIDEBAR, panelWidth / 4);
            scroll = 0;
            searchFocused = false;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, width, height, 0xA8000000);
            fill(context, left - 1, top - 1, left + panelWidth + 1, top + panelHeight + 1, 0xFF273447);
            fill(context, left, top, left + panelWidth, top + panelHeight, 0xF00D111B);
            fill(context, left, top, left + panelWidth, top + 62, 0xFF111927);
            fill(context, left, top + 61, left + panelWidth, top + 63, accentColor());
            fill(context, left, top + 63, left + sidebarWidth, top + panelHeight, 0xFF101722);
            fill(context, left + sidebarWidth, top + 63, left + sidebarWidth + 1, top + panelHeight, 0xFF263448);

            context.drawText(textRenderer, "N", left + 20, top + 16, accentColor(), false);
            context.drawText(textRenderer, "NEXUS", left + 42, top + 13, 0xFFF1F5FA, false);
            context.drawText(textRenderer, "VISUAL CLIENT", left + 42, top + 29, 0xFF8293A9, false);
            context.drawText(textRenderer, "MINECRAFT 1.21.x  /  FABRIC", left + panelWidth - 178, top + 22, 0xFF8293A9, false);

            context.drawText(textRenderer, "LIBRARY", left + 18, top + 80, 0xFF73849A, false);
            String[] names = {"WORLD", "CAMERA", "HUD", "QUALITY"};
            String[] icons = {"◈", "◎", "▦", "✦"};
            for (Group group : Group.values()) {
                int y = top + 96 + group.ordinal() * 42;
                boolean active = selected == group;
                boolean hover = mouseX >= left + 10 && mouseX <= left + sidebarWidth - 10
                    && mouseY >= y && mouseY <= y + 34;
                if (active) fill(context, left + 9, y, left + sidebarWidth - 9, y + 34, 0xFF203B43);
                else if (hover) fill(context, left + 9, y, left + sidebarWidth - 9, y + 34, 0xFF1A2635);
                context.drawText(textRenderer, icons[group.ordinal()], left + 20, y + 11,
                    active ? accentColor() : 0xFF8A9AB0, false);
                context.drawText(textRenderer, names[group.ordinal()], left + 43, y + 11,
                    active ? 0xFFEAFBF8 : 0xFF9BAABD, false);
                String groupCount = activeModuleCount(group) + "/" + moduleCount(group);
                int countColor = active ? accentSoftColor() : 0xFF687A90;
                context.drawText(textRenderer, groupCount, left + sidebarWidth - 38 - textRenderer.getWidth(groupCount) / 2,
                    y + 11, countColor, false);
                if (active) fill(context, left + sidebarWidth - 13, y + 9, left + sidebarWidth - 10, y + 25, accentColor());
            }

            fill(context, left + 14, top + panelHeight - 67, left + sidebarWidth - 14, top + panelHeight - 66, 0xFF263448);
            context.drawText(textRenderer, "NEXUS CLIENT", left + 18, top + panelHeight - 52, accentColor(), false);
            context.drawText(textRenderer, "Visuals / Performance", left + 18, top + panelHeight - 37, 0xFF718198, false);

            int contentX = left + sidebarWidth + 20;
            int contentRight = left + panelWidth - 18;
            int contentWidth = contentRight - contentX;
            String heading = searchQuery.isEmpty() ? selected.name() : "SEARCH RESULTS";
            if (activeOnly) heading = "ACTIVE MODULES";
            List<OptionModule> visible = visibleModules();
            context.drawText(textRenderer, heading, contentX, top + 82, 0xFFF0F4FA, false);
            context.drawText(textRenderer, visible.size() + " MODULES  ·  CLICK A CARD TO TOGGLE",
                contentX, top + 98, 0xFF8192A8, false);
            int searchX = contentRight - 205;
            int searchY = top + 80;
            int filterX = searchX - 96;
            fill(context, filterX, searchY, filterX + 88, searchY + 25,
                activeOnly ? 0xFF203B43 : 0xFF192433);
            fill(context, filterX, searchY, filterX + 88, searchY + 1,
                activeOnly ? accentColor() : 0xFF34465B);
            context.drawText(textRenderer, activeOnly ? "●  ACTIVE" : "○  ALL", filterX + 10, searchY + 9,
                activeOnly ? accentSoftColor() : 0xFF8A9AB0, false);
            fill(context, searchX, searchY, contentRight, searchY + 25, searchFocused ? 0xFF263B48 : 0xFF192433);
            fill(context, searchX, searchY, contentRight, searchY + 1, searchFocused ? accentColor() : 0xFF34465B);
            String shownQuery = searchQuery.length() > 18 ? searchQuery.substring(0, 18) + "…" : searchQuery;
            String searchLabel = searchQuery.isEmpty() ? "⌕  SEARCH MODULES" : "⌕  " + shownQuery;
            context.drawText(textRenderer, searchLabel, searchX + 9, searchY + 9,
                searchQuery.isEmpty() ? 0xFF71849B : 0xFFEAFBF8, false);
            if (!searchQuery.isEmpty()) context.drawText(textRenderer, "×", contentRight - 15, searchY + 8, 0xFF9BAABD, false);
            if (searchFocused) fill(context, searchX + 8 + textRenderer.getWidth(searchLabel), searchY + 7,
                searchX + 9 + textRenderer.getWidth(searchLabel), searchY + 18, accentColor());
            fill(context, contentX, top + 116, contentRight, top + 117, 0xFF263448);
            int columns = contentWidth >= 440 ? 2 : 1;
            int cardWidth = (contentWidth - (columns - 1) * 12) / columns;
            int rows = (visible.size() + columns - 1) / columns;
            int viewportTop = top + 128;
            int viewportBottom = top + panelHeight - 43;
            int maxScroll = Math.max(0, rows * (CARD_HEIGHT + CARD_GAP) - (viewportBottom - viewportTop));
            scroll = Math.max(0, Math.min(scroll, maxScroll));

            if (visible.isEmpty()) {
                String emptyTitle = activeOnly ? "NO ACTIVE MODULES" : "NO MATCHING MODULES";
                String emptyHint = searchQuery.isEmpty()
                    ? "Enable a module or switch back to ALL."
                    : "Try a different search or clear the current query.";
                int centerX = contentX + contentWidth / 2;
                int centerY = viewportTop + (viewportBottom - viewportTop) / 2;
                fill(context, centerX - 118, centerY - 31, centerX + 118, centerY + 31, 0xFF171F2B);
                fill(context, centerX - 118, centerY - 31, centerX + 118, centerY - 30, 0xFF34465B);
                context.drawText(textRenderer, emptyTitle,
                    centerX - textRenderer.getWidth(emptyTitle) / 2, centerY - 13, 0xFFE6ECF4, false);
                context.drawText(textRenderer, emptyHint,
                    centerX - textRenderer.getWidth(emptyHint) / 2, centerY + 6, 0xFF8293A9, false);
            }

            for (int i = 0; i < visible.size(); i++) {
                OptionModule module = visible.get(i);
                int column = i % columns;
                int row = i / columns;
                int x = contentX + column * (cardWidth + 12);
                int y = viewportTop + row * (CARD_HEIGHT + CARD_GAP) - scroll;
                if (y + CARD_HEIGHT < viewportTop || y > viewportBottom) continue;
                boolean available = module.supported(MinecraftClient.getInstance());
                String state = module.displayValue(MinecraftClient.getInstance());
                boolean enabled = "ON".equals(state) || module == OptionModule.COLOR_THEME || module == OptionModule.HUD_PANEL_OPACITY || module == OptionModule.HUD_SCALE || module == OptionModule.CROSSHAIR_SIZE;
                boolean hover = mouseX >= x && mouseX <= x + cardWidth && mouseY >= y && mouseY <= y + CARD_HEIGHT
                    && mouseY >= viewportTop && mouseY <= viewportBottom;
                fill(context, x, y, x + cardWidth, y + CARD_HEIGHT,
                    hover ? 0xFF202D3D : 0xFF171F2B);
                fill(context, x, y, x + 3, y + CARD_HEIGHT,
                    enabled ? accentColor() : 0xFF354357);
                context.drawText(textRenderer, module.label, x + 13, y + 13,
                    available ? 0xFFE6ECF4 : 0xFF78879A, false);
                String description = moduleDescription(module);
                context.drawText(textRenderer, description, x + 13, y + 27, 0xFF8798AD, false);
                String status = available ? (module == OptionModule.COLOR_THEME ? "COLOR  ·  " + state : module == OptionModule.HUD_PANEL_OPACITY ? "OPACITY  ·  " + state : module == OptionModule.HUD_SCALE ? "SCALE  ·  " + state : module == OptionModule.CROSSHAIR_SIZE ? "SIZE  ·  " + state : state) : "UNAVAILABLE";
                context.drawText(textRenderer, status, x + 13, y + 49,
                    enabled ? accentColor() : 0xFF8292A7, false);
                if (module == OptionModule.COLOR_THEME || module == OptionModule.HUD_PANEL_OPACITY || module == OptionModule.HUD_SCALE || module == OptionModule.CROSSHAIR_SIZE) {
                    fill(context, x + cardWidth - 38, y + 25, x + cardWidth - 20, y + 43, accentColor());
                    fill(context, x + cardWidth - 36, y + 27, x + cardWidth - 22, y + 41, module == OptionModule.COLOR_THEME ? accentSoftColor() : module == OptionModule.HUD_PANEL_OPACITY ? hudPanelBackgroundColor() : accentColor());
                } else {
                    int toggleX = x + cardWidth - 43;
                    int toggleY = y + 26;
                    fill(context, toggleX, toggleY, toggleX + 30, toggleY + 16,
                        !available ? 0xFF303947 : enabled ? accentDarkColor() : 0xFF344153);
                    fill(context, toggleX + (enabled ? 16 : 2), toggleY + 2,
                        toggleX + (enabled ? 28 : 14), toggleY + 14,
                        available && enabled ? accentSoftColor() : 0xFF9AA8B8);
                }
            }

            fill(context, left + sidebarWidth + 16, top + panelHeight - 32,
                left + panelWidth - 16, top + panelHeight - 31, 0xFF263448);
            context.drawText(textRenderer, "RIGHT SHIFT  MENU     ·     G  FULLBRIGHT",
                left + sidebarWidth + 20, top + panelHeight - 20, 0xFF718198, false);
            context.drawText(textRenderer, "ESC  CLOSE", left + panelWidth - 88,
                top + panelHeight - 20, 0xFF9AAABD, false);
        }

        private static void fill(DrawContext context, int x1, int y1, int x2, int y2, int color) {
            context.fill(x1, y1, x2, y2, color);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            int button = click.button();
            if (button != 0) return super.mouseClicked(click, doubled);
            if (mouseX < left || mouseX > left + panelWidth || mouseY < top || mouseY > top + panelHeight) {
                close();
                return true;
            }
            int searchX = left + panelWidth - 18 - 205;
            int searchY = top + 80;
            int filterX = searchX - 96;
            if (mouseX >= filterX && mouseX <= filterX + 88 && mouseY >= searchY && mouseY <= searchY + 25) {
                activeOnly = !activeOnly;
                scroll = 0;
                return true;
            }
            if (mouseX >= searchX && mouseX <= left + panelWidth - 18 && mouseY >= searchY && mouseY <= searchY + 25) {
                if (!searchQuery.isEmpty() && mouseX >= left + panelWidth - 38) {
                    searchQuery = "";
                    scroll = 0;
                    searchFocused = false;
                } else searchFocused = true;
                return true;
            }
            searchFocused = false;
            if (mouseX < left + sidebarWidth && mouseY >= top + 96 && mouseY < top + 96 + Group.values().length * 42) {
                int index = (int) ((mouseY - (top + 96)) / 42);
                if (index >= 0 && index < Group.values().length) {
                    selected = Group.values()[index];
                    scroll = 0;
                }
                return true;
            }
            int contentX = left + sidebarWidth + 20;
            int contentWidth = left + panelWidth - 18 - contentX;
            int columns = contentWidth >= 440 ? 2 : 1;
            int cardWidth = (contentWidth - (columns - 1) * 12) / columns;
            int viewportTop = top + 128;
            int viewportBottom = top + panelHeight - 43;
            if (mouseY >= viewportTop && mouseY <= viewportBottom && mouseX >= contentX) {
                List<OptionModule> visible = visibleModules();
                int column = Math.min(columns - 1, Math.max(0, (int) ((mouseX - contentX) / (cardWidth + 12))));
                int row = (int) ((mouseY - viewportTop + scroll) / (CARD_HEIGHT + CARD_GAP));
                int index = row * columns + column;
                if (index >= 0 && index < visible.size()) {
                    OptionModule module = visible.get(index);
                    if (module.supported(MinecraftClient.getInstance())) {
                        module.toggle(MinecraftClient.getInstance());
                    }
                }
                return true;
            }
            return true;
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
            scroll -= (int) (verticalAmount * 36);
            if (scroll < 0) scroll = 0;
            return true;
        }

        private int moduleCount(Group group) {
            int count = 0;
            for (OptionModule module : OptionModule.values()) if (module.group == group) count++;
            return count;
        }

        private int activeModuleCount(Group group) {
            int count = 0;
            MinecraftClient client = MinecraftClient.getInstance();
            for (OptionModule module : OptionModule.values()) {
                if (module.group == group && module.supported(client) && "ON".equals(module.displayValue(client))) count++;
            }
            return count;
        }

        private List<OptionModule> visibleModules() {
            List<OptionModule> result = new ArrayList<>();
            String query = searchQuery.toLowerCase(java.util.Locale.ROOT).trim();
            for (OptionModule module : OptionModule.values()) {
                String label = module.label.toLowerCase(java.util.Locale.ROOT);
                String description = moduleDescription(module).toLowerCase(java.util.Locale.ROOT);
                boolean matchesText = query.isEmpty() ? module.group == selected
                    : label.contains(query) || description.contains(query)
                        || module.group.name().toLowerCase(java.util.Locale.ROOT).contains(query);
                boolean enabled = "ON".equals(module.displayValue(MinecraftClient.getInstance()));
                if (matchesText && (!activeOnly || enabled)) result.add(module);
            }
            return result;
        }

        private String moduleDescription(OptionModule module) {
            return switch (module) {
                case MAX_GAMMA -> "Brightens dark areas using game gamma.";
                case VIEW_DISTANCE -> "Controls how far the world is rendered.";
                case ENTITY_DISTANCE -> "Adjusts the distance for entity rendering.";
                case HIDE_LIGHTNING -> "Reduces sudden lightning flash effects.";
                case DARKNESS_EFFECT -> "Changes the darkness overlay intensity.";
                case FOV -> "Sets the camera field of view.";
                case VIEW_BOBBING -> "Toggles camera movement while walking.";
                case AUTO_JUMP -> "Automatically jumps over small blocks.";
                case DISTORTION -> "Adjusts nausea and distortion effects.";
                case DAMAGE_TILT -> "Controls the camera tilt when hurt.";
                case COORDINATES_HUD -> "Displays your current XYZ position.";
                case STATUS_ISLAND -> "Shows FPS, ping and dual city clocks.";
                case BIOME_HUD -> "Displays biome and dimension information.";
                case PLAYER_STATUS_HUD -> "Shows health, food and armor meters.";
                case COMPASS_HUD -> "Displays the direction you are facing.";
                case KEYSTROKES_HUD -> "Shows live WASD and jump inputs.";
                case EFFECTS_HUD -> "Lists active effects and their duration.";
                case DURABILITY_HUD -> "Tracks the durability of equipped armor.";
                case HELD_ITEM_HUD -> "Tracks durability of your held tool.";
                case CROSSHAIR_ACCENT -> "Adds a clean mint-colored crosshair.";
                case CROSSHAIR_SIZE -> "Changes the custom crosshair arm length and spacing. Click to cycle Small, Normal and Large.";
                case ATTACK_COOLDOWN_HUD -> "Shows attack recharge below the crosshair.";
                case LOW_HEALTH_WARNING -> "Pulsing warning when health drops to three hearts.";
                case TOTEM_COUNTER -> "Counts totems in your inventory and offhand.";
                case LOW_DURABILITY_WARNING -> "Warns when held tools or armor drop below 15% durability.";
                case TARGET_HUD -> "Shows the name and health of the living entity under your crosshair.";
                case HIT_MARKER -> "Displays a brief cross-shaped marker when the targeted living entity is hurt.";
                case COLOR_THEME -> "Changes the accent color across the menu, crosshair and visual HUD elements. Click to cycle palettes.";
                case HUD_PANEL_OPACITY -> "Adjusts the transparency of custom HUD panel backgrounds. Click to cycle opacity levels.";
                case HUD_SCALE -> "Scales all custom HUD visuals together from 75% to 125%. Click to cycle sizes.";
                case OPTIMIZATION -> "Applies a reversible low-end preset.";
                case ENTITY_SHADOWS -> "Toggles shadows beneath entities.";
                case GLINT_SPEED -> "Changes the enchantment shimmer speed.";
                case GLINT_STRENGTH -> "Adjusts enchantment shimmer intensity.";
                case BIOME_BLEND -> "Smooths transitions between biome colors.";
                case SNEAK_TOGGLE -> "Changes sneak from hold to toggle mode.";
                case CLOUDS -> "Selects the cloud rendering mode.";
                case PARTICLES -> "Adjusts the particle rendering quality.";
                case VSYNC -> "Synchronizes frame output with the display.";
                case MAX_FPS -> "Sets the maximum frame rate.";
                case MIPMAPS -> "Controls distant texture detail levels.";
                case ENTITY_OUTLINES -> "Toggles entity outline rendering.";
                case CHAT_OPACITY -> "Adjusts chat background opacity.";
                case CHAT_SCALE -> "Changes the chat interface scale.";
                case TEXT_BACKGROUND -> "Adjusts text background opacity.";
                case GUI_SCALE -> "Changes the overall interface scale.";
                case SPRINT_TOGGLE -> "Changes sprint from hold to toggle mode.";
            };
        }

        @Override
        public boolean keyPressed(KeyInput input) {
            int keyCode = input.key();
            if (searchFocused && keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!searchQuery.isEmpty()) searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                scroll = 0;
                return true;
            }
            if (searchFocused && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
                searchFocused = false;
                return true;
            }
            if (searchFocused && keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
            return super.keyPressed(input);
        }

        @Override
        public boolean charTyped(CharInput input) {
            String typed = input.asString();
            if (searchFocused && input.isValidChar() && searchQuery.length() + typed.length() <= 40) {
                searchQuery += typed;
                scroll = 0;
                return true;
            }
            return super.charTyped(input);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
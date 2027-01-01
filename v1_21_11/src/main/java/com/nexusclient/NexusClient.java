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
import net.minecraft.client.gui.DrawContext;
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
    private static boolean optimizationEnabled = false;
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
            keystrokesHudEnabled = Boolean.parseBoolean(properties.getProperty("keystrokesHud", "true"));\n            effectsHudEnabled = Boolean.parseBoolean(properties.getProperty("effectsHud", "true"));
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
        properties.setProperty("keystrokesHud", Boolean.toString(keystrokesHudEnabled));\n        properties.setProperty("effectsHud", Boolean.toString(effectsHudEnabled));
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
            if (statusIslandEnabled) renderStatusIsland(client, context);
            if (playerStatusHudEnabled) renderPlayerStatusHud(client, context);
            if (compassHudEnabled) renderCompassHud(client, context);
            if (keystrokesHudEnabled) renderKeystrokesHud(client, context);\n            if (effectsHudEnabled) renderEffectsHud(client, context);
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
        });
        LOGGER.info("Nexus Client loaded. Right Shift opens the menu; G toggles Max Gamma.");
    }

    private static void renderStatusIsland(MinecraftClient client, DrawContext context) {
        int screenWidth = client.getWindow().getScaledWidth();
        int x = screenWidth / 2 - 145;
        int y = 7;
        context.fill(x + 9, y, x + 281, y + 31, 0xE8101724);
        context.fill(x + 3, y + 5, x + 287, y + 26, 0xE8101724);
        context.fill(x + 9, y + 1, x + 281, y + 30, 0xE8101724);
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
        context.drawText(client.textRenderer, "NEXUS", x + 17, y + 12, 0xFF55D6BE, false);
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
        int background = pressed ? 0xFF55D6BE : 0xD9101724;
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
                context.fill(x + 154 - width, y + row * 17 - 2, x + 154, y + row * 17 + 13, 0xB8101724);
                context.drawText(client.textRenderer, line, x + 160 - width, y + row * 17, 0xFFE8EEF7, true);
                row++;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void renderCompassHud(MinecraftClient client, DrawContext context) {
        String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int index = Math.floorMod((int) Math.floor((client.player.getYaw() + 22.5f) / 45.0f), 8);
        String direction = directions[index];
        int x = client.getWindow().getScaledWidth() - 76;
        int y = 8;
        context.fill(x - 8, y - 5, x + 66, y + 22, 0xB8101724);
        context.fill(x - 8, y - 5, x + 66, y - 4, 0xFF55D6BE);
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
        context.fill(x - 4, y - 5, x + 278, y + 25, 0xB8101724);
        context.fill(x - 4, y - 5, x + 278, y - 4, 0xFF55D6BE);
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
        KEYSTROKES_HUD("WASD / Jump Keystrokes HUD", "", true, Group.HUD),\n        EFFECTS_HUD("Active Effects HUD", "", true, Group.HUD),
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
            if (this == COORDINATES_HUD || this == STATUS_ISLAND || this == BIOME_HUD || this == PLAYER_STATUS_HUD || this == COMPASS_HUD || this == KEYSTROKES_HUD || this == EFFECTS_HUD || this == OPTIMIZATION) return true;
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
            if (this == KEYSTROKES_HUD) return keystrokesHudEnabled ? "ON" : "OFF";\n            if (this == EFFECTS_HUD) return effectsHudEnabled ? "ON" : "OFF";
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
            if (this == KEYSTROKES_HUD) { keystrokesHudEnabled = !keystrokesHudEnabled; saveConfig(); return; }\n            if (this == EFFECTS_HUD) { effectsHudEnabled = !effectsHudEnabled; saveConfig(); return; }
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
        private static final int W = 560;
        private static final int H = 356;
        private static final int SIDEBAR = 132;
        private int left;
        private int top;

        NexusMenu() {
            super(Text.literal("Nexus Client"));
        }

        @Override
        protected void init() {
            left = (width - W) / 2;
            top = (height - H) / 2;

            int navY = top + 78;
            for (Group group : Group.values()) {
                final Group choice = group;
                int y = navY + group.ordinal() * 38;
                addDrawableChild(ButtonWidget.builder(
                        Text.literal((selected == group ? "●  " : "   ") + group.name()),
                        button -> {
                            selected = choice;
                            clearAndInit();
                        })
                    .dimensions(left + 13, y, SIDEBAR - 25, 29)
                    .build());
            }

            MinecraftClient client = MinecraftClient.getInstance();
            List<OptionModule> visible = new ArrayList<>();
            for (OptionModule module : OptionModule.values()) {
                if (module.group == selected) visible.add(module);
            }

            int contentX = left + SIDEBAR + 18;
            for (int i = 0; i < visible.size(); i++) {
                OptionModule module = visible.get(i);
                int column = i % 2;
                int row = i / 2;
                int x = contentX + column * 196;
                int y = top + 82 + row * 48;
                boolean available = module.supported(client);
                String state = module.displayValue(client);
                String label = available ? module.label + "  ·  " + state : module.label + "  ·  N/A";
                ButtonWidget button = ButtonWidget.builder(Text.literal(label), b -> {
                    module.toggle(MinecraftClient.getInstance());
                    clearAndInit();
                }).dimensions(x, y, 184, 42).build();
                button.active = available;
                addDrawableChild(button);
            }

            addDrawableChild(ButtonWidget.builder(Text.literal("Close  ×"), b -> close())
                .dimensions(left + W - 92, top + H - 35, 78, 23)
                .build());
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, width, height, 0xB8000000);
            context.fill(left - 1, top - 1, left + W + 1, top + H + 1, 0xFF55D6BE);
            context.fill(left, top, left + W, top + H, 0xF0101520);
            context.fill(left, top, left + W, top + 54, 0xFF171F2D);
            context.fill(left, top + 53, left + W, top + 55, 0xFF55D6BE);
            context.fill(left, top + 55, left + SIDEBAR, top + H, 0xFF121A27);
            context.fill(left + SIDEBAR, top + 55, left + SIDEBAR + 1, top + H, 0xFF283447);

            context.drawText(textRenderer, "NEXUS", left + 18, top + 16, 0xFF55D6BE, false);
            context.drawText(textRenderer, "VISUAL CLIENT  /  SETTINGS", left + 76, top + 18, 0xFFE8EEF7, false);
            context.drawText(textRenderer, "FABRIC  /  1.21.x", left + W - 116, top + 18, 0xFF8494AA, false);
            context.drawText(textRenderer, "MODULES", left + 17, top + 62, 0xFF8494AA, false);
            context.drawText(textRenderer, "NEXUS CLIENT", left + 17, top + H - 52, 0xFF55D6BE, false);
            context.drawText(textRenderer, "Visuals  /  Performance", left + 17, top + H - 39, 0xFF718198, false);
            context.drawText(textRenderer, selected.name() + "  /  " + moduleCount(selected) + " OPTIONS",
                left + SIDEBAR + 18, top + 65, 0xFFB9C7D9, false);
            context.drawText(textRenderer, "Right Shift  ·  Open menu     G  ·  Fullbright",
                left + SIDEBAR + 18, top + H - 24, 0xFF718198, false);
            super.render(context, mouseX, mouseY, delta);
        }

        private int moduleCount(Group group) {
            int count = 0;
            for (OptionModule module : OptionModule.values()) if (module.group == group) count++;
            return count;
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}

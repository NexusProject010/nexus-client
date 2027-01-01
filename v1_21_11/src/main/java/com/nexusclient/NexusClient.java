package com.nexusclient;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.ClientModInitializer;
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

    @Override
    public void onInitializeClient() {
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
            if (!coordinatesHudEnabled || client.player == null || client.world == null || client.options.hudHidden) return;
            var pos = client.player.getBlockPos();
            String coordinates = String.format(java.util.Locale.ROOT, "XYZ  %d  /  %d  /  %d", pos.getX(), pos.getY(), pos.getZ());
            context.drawText(client.textRenderer, coordinates, 8, 8, 0xFFFFFFFF, true);
        });
        LOGGER.info("Nexus Client loaded. Right Shift opens the menu; G toggles Max Gamma.");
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

        ENTITY_SHADOWS("Entity Shadows", "getEntityShadows", false, Group.QUALITY),
        GLINT_SPEED("Enchantment Glint Speed", "getGlintSpeed", 0.5, Group.QUALITY),
        GLINT_STRENGTH("Enchantment Glint Strength", "getGlintStrength", 0.5, Group.QUALITY),
        BIOME_BLEND("Biome Blend", "getBiomeBlendRadius", 5, Group.QUALITY),
        SNEAK_TOGGLE("Toggle Sneak", "getSneakToggled", true, Group.QUALITY);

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
            if (this == COORDINATES_HUD) return true;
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
            if (this == COORDINATES_HUD) {
                coordinatesHudEnabled = !coordinatesHudEnabled;
                return;
            }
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
                int y = top + 82 + row * 66;
                boolean available = module.supported(client);
                String state = module.displayValue(client);
                String label = available ? module.label + "  ·  " + state : module.label + "  ·  N/A";
                ButtonWidget button = ButtonWidget.builder(Text.literal(label), b -> {
                    module.toggle(MinecraftClient.getInstance());
                    clearAndInit();
                }).dimensions(x, y, 184, 48).build();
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
            context.fill(left, top, left + W, top + H, 0xF0101520);
            context.fill(left, top, left + W, top + 54, 0xFF171F2D);
            context.fill(left, top + 53, left + W, top + 55, 0xFF55D6BE);
            context.fill(left, top + 55, left + SIDEBAR, top + H, 0xFF121A27);
            context.fill(left + SIDEBAR, top + 55, left + SIDEBAR + 1, top + H, 0xFF283447);

            context.drawText(textRenderer, "NEXUS", left + 18, top + 16, 0xFF55D6BE, false);
            context.drawText(textRenderer, "VISUAL CLIENT  /  SETTINGS", left + 76, top + 18, 0xFFE8EEF7, false);
            context.drawText(textRenderer, "MODULES", left + 17, top + 62, 0xFF8494AA, false);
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

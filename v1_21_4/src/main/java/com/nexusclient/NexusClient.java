package com.nexusclient;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Nexus Client's lightweight, version-tolerant visual settings menu.
 * Settings are applied to Minecraft's own client options, not server state.
 */
public final class NexusClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("nexusclient");
    private static boolean menuWasDown;
    private static boolean fullbrightWasDown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            long handle = client.getWindow().getHandle();
            boolean menuDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            boolean brightDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
            if (menuDown && !menuWasDown && client.currentScreen == null) {
                client.setScreen(new NexusMenu());
            }
            if (brightDown && !fullbrightWasDown && client.player != null) {
                VisualOption.MAX_GAMMA.toggle(client);
            }
            menuWasDown = menuDown;
            fullbrightWasDown = brightDown;
        });
        LOGGER.info("Nexus Client loaded. Right Shift opens the visual menu; G toggles Max Gamma.");
    }

    private enum Group { WORLD, CAMERA, HUD, QUALITY }

    private enum VisualOption {
        MAX_GAMMA("Max Gamma", "getGamma", 1.0, Group.WORLD),
        FOV_BOOST("Wide FOV", "getFov", 110, Group.CAMERA),
        VIEW_DISTANCE("View Distance", "getViewDistance", 16, Group.WORLD),
        ENTITY_DISTANCE("Entity Distance", "getEntityDistanceScaling", 2.0, Group.WORLD),
        ENTITY_SHADOWS("Entity Shadows", "getEntityShadows", false, Group.QUALITY),
        VIEW_BOBBING("View Bobbing", "getBobView", false, Group.CAMERA),
        AUTO_JUMP("Auto Jump", "getAutoJump", false, Group.CAMERA),
        HIDE_LIGHTNING("Hide Lightning Flashes", "getHideLightningFlashes", true, Group.WORLD),
        DISTORTION("No Distortion", "getDistortionEffectScale", 0.0, Group.CAMERA),
        DAMAGE_TILT("No Damage Tilt", "getDamageTiltStrength", 0.0, Group.CAMERA),
        DARKNESS_EFFECT("Reduce Darkness Effect", "getDarknessEffectScale", 0.0, Group.WORLD),
        GLINT_SPEED("Glint Speed", "getGlintSpeed", 0.5, Group.QUALITY),
        GLINT_STRENGTH("Glint Strength", "getGlintStrength", 0.5, Group.QUALITY),
        CHAT_OPACITY("Chat Opacity", "getChatOpacity", 1.0, Group.HUD),
        CHAT_SCALE("Chat Scale", "getChatScale", 1.0, Group.HUD),
        TEXT_BACKGROUND("Text Background", "getTextBackgroundOpacity", 0.5, Group.HUD),
        GUI_SCALE("GUI Scale", "getGuiScale", 3, Group.HUD),
        SPRINT_TOGGLE("Toggle Sprint", "getSprintToggled", true, Group.CAMERA),
        SNEAK_TOGGLE("Toggle Sneak", "getSneakToggled", true, Group.CAMERA),
        PARTICLE_DENSITY("Particle Setting", "getParticles", null, Group.QUALITY);

        final String label;
        final String getter;
        final Object target;
        final Group group;
        boolean enabled;
        Object original;

        VisualOption(String label, String getter, Object target, Group group) {
            this.label = label;
            this.getter = getter;
            this.target = target;
            this.group = group;
        }

        void toggle(MinecraftClient client) {
            try {
                Object option = client.options.getClass().getMethod(getter).invoke(client.options);
                Method getValue = option.getClass().getMethod("getValue");
                Object current = getValue.invoke(option);
                if (target == null) {
                    LOGGER.info("{} uses a version-specific enum and is not changed by this build.", label);
                    return;
                }
                if (!enabled) original = current;
                Object next = enabled ? original : convert(target, current.getClass());
                Method setter = findSetter(option.getClass(), current.getClass());
                setter.invoke(option, next);
                enabled = !enabled;
            } catch (ReflectiveOperationException | RuntimeException exception) {
                LOGGER.warn("Could not apply visual option '{}': {}", label, exception.toString());
            }
        }

        String state(MinecraftClient client) {
            try {
                Object option = client.options.getClass().getMethod(getter).invoke(client.options);
                Object value = option.getClass().getMethod("getValue").invoke(option);
                return String.valueOf(value);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                return "N/A";
            }
        }

        private static Method findSetter(Class<?> type, Class<?> valueType) throws NoSuchMethodException {
            for (Method method : type.getMethods()) {
                if (method.getName().equals("setValue") && method.getParameterCount() == 1
                    && (method.getParameterTypes()[0].isAssignableFrom(valueType)
                        || valueType.isAssignableFrom(method.getParameterTypes()[0]))) return method;
            }
            throw new NoSuchMethodException("setValue");
        }

        private static Object convert(Object value, Class<?> currentType) {
            if (currentType == Integer.class || currentType == int.class) return ((Number) value).intValue();
            if (currentType == Double.class || currentType == double.class) return ((Number) value).doubleValue();
            if (currentType == Float.class || currentType == float.class) return ((Number) value).floatValue();
            if (currentType == Boolean.class || currentType == boolean.class) return value;
            return value;
        }
    }

    private static final class NexusMenu extends Screen {
        private static final int PANEL_W = 430;
        private static final int PANEL_H = 300;
        private int panelX;
        private int panelY;
        private Group group = Group.WORLD;
        private boolean collapsed;
        private boolean dragging;
        private int dragX;
        private int dragY;

        NexusMenu() {
            super(Text.literal("Nexus Client"));
        }

        @Override
        protected void init() {
            panelX = (width - PANEL_W) / 2;
            panelY = (height - PANEL_H) / 2;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, width, height, 0x99070B13);
            int bottom = panelY + (collapsed ? 38 : PANEL_H);
            context.fill(panelX, panelY, panelX + PANEL_W, bottom, 0xF018202D);
            context.fill(panelX, panelY, panelX + PANEL_W, panelY + 38, 0xFF222E40);
            context.fill(panelX, panelY + 37, panelX + PANEL_W, panelY + 39, 0xFF55C2FF);
            context.drawText(textRenderer, "NEXUS CLIENT", panelX + 15, panelY + 13, 0xFFFFFFFF, false);
            context.drawText(textRenderer, collapsed ? "[ + ]" : "[ - ]   [ X ]", panelX + PANEL_W - 66, panelY + 13, 0xFFB9C9DC, false);
            if (collapsed) return;

            String[] tabs = {"WORLD", "CAMERA", "HUD", "QUALITY"};
            Group[] groups = Group.values();
            for (int i = 0; i < tabs.length; i++) {
                int x = panelX + 14 + i * 101;
                boolean selected = group == groups[i];
                context.fill(x, panelY + 51, x + 94, panelY + 78, selected ? 0xFF27658A : 0xFF293545);
                context.drawCenteredTextWithShadow(textRenderer, tabs[i], x + 47, panelY + 60, selected ? 0xFFFFFFFF : 0xFFB8C5D4);
            }

            int index = 0;
            for (VisualOption option : VisualOption.values()) {
                if (option.group != group) continue;
                int col = index % 2;
                int row = index / 2;
                int x = panelX + 14 + col * 201;
                int y = panelY + 91 + row * 36;
                context.fill(x, y, x + 190, y + 29, 0xFF293545);
                context.drawText(textRenderer, option.label, x + 8, y + 5, 0xFFE5EDF7, false);
                context.drawText(textRenderer, option.state(MinecraftClient.getInstance()), x + 8, y + 17, 0xFF78C9F2, false);
                index++;
            }
            context.drawText(textRenderer, "Click a setting to toggle/apply. Right Shift closes the menu.", panelX + 15, panelY + 278, 0xFF8999AD, false);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
            if (mouseY >= panelY && mouseY <= panelY + 38 && mouseX >= panelX && mouseX <= panelX + PANEL_W) {
                if (mouseX >= panelX + PANEL_W - 72) {
                    if (mouseX >= panelX + PANEL_W - 35) close();
                    else collapsed = !collapsed;
                    return true;
                }
                dragging = true;
                dragX = (int) mouseX - panelX;
                dragY = (int) mouseY - panelY;
                return true;
            }
            if (collapsed) return true;
            if (mouseY >= panelY + 51 && mouseY <= panelY + 78) {
                int tab = ((int) mouseX - panelX - 14) / 101;
                if (tab >= 0 && tab < Group.values().length) group = Group.values()[tab];
                return true;
            }
            if (mouseY >= panelY + 91 && mouseY <= panelY + 271) {
                int col = ((int) mouseX - panelX - 14) / 201;
                int row = ((int) mouseY - panelY - 91) / 36;
                if (col >= 0 && col < 2 && row >= 0 && row < 5) {
                    int wanted = row * 2 + col;
                    int seen = 0;
                    for (VisualOption option : VisualOption.values()) {
                        if (option.group == group) {
                            if (seen++ == wanted) {
                                option.toggle(MinecraftClient.getInstance());
                                return true;
                            }
                        }
                    }
                }
            }
            return true;
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
            if (dragging) {
                panelX = Math.max(0, Math.min(width - PANEL_W, (int) mouseX - dragX));
                panelY = Math.max(0, Math.min(height - (collapsed ? 38 : PANEL_H), (int) mouseY - dragY));
                return true;
            }
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            dragging = false;
            return super.mouseReleased(mouseX, mouseY, button);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}

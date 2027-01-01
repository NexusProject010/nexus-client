package com.nexusclient;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            long handle = client.getWindow().getHandle();
            boolean menuDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            boolean gammaDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
            if (menuDown && !menuWasDown && client.currentScreen == null) client.setScreen(new NexusMenu());
            if (gammaDown && !gammaKeyWasDown && client.player != null) VisualOption.MAX_GAMMA.toggle(client);
            menuWasDown = menuDown;
            gammaKeyWasDown = gammaDown;
        });
        LOGGER.info("Nexus Client loaded. Right Shift opens the menu; G toggles Max Gamma.");
    }

    private enum Group { WORLD, CAMERA, HUD, QUALITY }

    private enum VisualOption {
        MAX_GAMMA("Max Gamma", "getGamma", 16.0, Group.WORLD),
        VIEW_DISTANCE("View Distance", "getViewDistance", 16, Group.WORLD),
        ENTITY_DISTANCE("Entity Distance", "getEntityDistanceScaling", 2.0, Group.WORLD),
        HIDE_LIGHTNING("Hide Lightning Flashes", "getHideLightningFlashes", true, Group.WORLD),
        DARKNESS_EFFECT("Reduce Darkness Effect", "getDarknessEffectScale", 0.0, Group.WORLD),
        FOV("FOV", "getFov", 110, Group.CAMERA),
        VIEW_BOBBING("View Bobbing", "getBobView", false, Group.CAMERA),
        AUTO_JUMP("Auto Jump", "getAutoJump", false, Group.CAMERA),
        DISTORTION("No Distortion", "getDistortionEffectScale", 0.0, Group.CAMERA),
        DAMAGE_TILT("No Damage Tilt", "getDamageTiltStrength", 0.0, Group.CAMERA),
        CHAT_OPACITY("Chat Opacity", "getChatOpacity", 1.0, Group.HUD),
        CHAT_SCALE("Chat Scale", "getChatScale", 1.0, Group.HUD),
        TEXT_BACKGROUND("Text Background", "getTextBackgroundOpacity", 0.5, Group.HUD),
        GUI_SCALE("GUI Scale", "getGuiScale", 3, Group.HUD),
        SPRINT_TOGGLE("Toggle Sprint", "getSprintToggled", true, Group.HUD),
        ENTITY_SHADOWS("Entity Shadows", "getEntityShadows", false, Group.QUALITY),
        GLINT_SPEED("Glint Speed", "getGlintSpeed", 0.5, Group.QUALITY),
        GLINT_STRENGTH("Glint Strength", "getGlintStrength", 0.5, Group.QUALITY),
        BIOME_BLEND("Biome Blend", "getBiomeBlendRadius", 5, Group.QUALITY),
        SNEAK_TOGGLE("Toggle Sneak", "getSneakToggled", true, Group.QUALITY);

        final String label, getter;
        final Object target;
        final Group group;
        boolean enabled;
        Object original;

        VisualOption(String label, String getter, Object target, Group group) {
            this.label = label; this.getter = getter; this.target = target; this.group = group;
        }

        void toggle(MinecraftClient client) {
            try {
                Object option = client.options.getClass().getMethod(getter).invoke(client.options);
                Method getValue = option.getClass().getMethod("getValue");
                Object current = getValue.invoke(option);
                if (!enabled) original = current;
                Object next = enabled ? original : convert(target, current.getClass());
                Method setter = null;
                for (Method method : option.getClass().getMethods()) {
                    if (method.getName().equals("setValue") && method.getParameterCount() == 1) {
                        setter = method; break;
                    }
                }
                if (setter == null) throw new NoSuchMethodException("setValue");
                setter.invoke(option, next);
                enabled = !enabled;
            } catch (ReflectiveOperationException | RuntimeException exception) {
                LOGGER.warn("Could not apply '{}': {}", label, exception.toString());
            }
        }

        String state(MinecraftClient client) {
            try {
                Object option = client.options.getClass().getMethod(getter).invoke(client.options);
                return String.valueOf(option.getClass().getMethod("getValue").invoke(option));
            } catch (ReflectiveOperationException | RuntimeException exception) { return "Unavailable"; }
        }

        private static Object convert(Object value, Class<?> type) {
            if (value instanceof Number n) {
                if (type == Integer.class || type == int.class) return n.intValue();
                if (type == Double.class || type == double.class) return n.doubleValue();
                if (type == Float.class || type == float.class) return n.floatValue();
            }
            return value;
        }
    }

    private static final class NexusMenu extends Screen {
        private Group selected = Group.WORLD;
        private static final int W = 430, H = 300;
        private int left, top;

        NexusMenu() { super(Text.literal("Nexus Client")); }

        @Override
        protected void init() {
            left = (width - W) / 2; top = (height - H) / 2;
            for (Group group : Group.values()) {
                final Group choice = group;
                int x = left + 12 + group.ordinal() * 101;
                addDrawableChild(ButtonWidget.builder(Text.literal(group.name()), b -> {
                    selected = choice; clearAndInit();
                }).dimensions(x, top + 48, 96, 25).build());
            }
            List<VisualOption> visible = new ArrayList<>();
            for (VisualOption option : VisualOption.values()) if (option.group == selected) visible.add(option);
            for (int i = 0; i < visible.size(); i++) {
                VisualOption option = visible.get(i);
                int x = left + 14 + (i % 2) * 201;
                int y = top + 84 + (i / 2) * 35;
                addDrawableChild(ButtonWidget.builder(Text.literal(option.label + (option.enabled ? "  [ON]" : "  [OFF]")), b -> {
                    option.toggle(MinecraftClient.getInstance()); clearAndInit();
                }).dimensions(x, y, 190, 27).build());
            }
            addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(left + W - 82, top + H - 34, 68, 22).build());
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, width, height, 0x99070B13);
            context.fill(left, top, left + W, top + H, 0xF018202D);
            context.fill(left, top, left + W, top + 38, 0xFF222E40);
            context.fill(left, top + 37, left + W, top + 39, 0xFF55C2FF);
            context.drawText(textRenderer, "NEXUS CLIENT  /  VISUAL SETTINGS", left + 14, top + 14, 0xFFFFFFFF, false);
            context.drawText(textRenderer, "Right Shift: close    G: Max Gamma", left + 14, top + H - 50, 0xFF9BAEC2, false);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override public boolean shouldPause() { return false; }
    }
}

package com.nexusclient;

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
    private static boolean fullbrightWasDown;
    private static boolean fullbrightEnabled;
    private static double previousGamma = 1.0;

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
                toggleFullbright(client);
            }
            menuWasDown = menuDown;
            fullbrightWasDown = brightDown;
        });
        LOGGER.info("Nexus Client ready: Right Shift opens the menu; G toggles Fullbright.");
    }

    private static void toggleFullbright(MinecraftClient client) {
        fullbrightEnabled = !fullbrightEnabled;
        if (fullbrightEnabled) {
            previousGamma = client.options.getGamma().getValue();
            client.options.getGamma().setValue(16.0);
        } else {
            client.options.getGamma().setValue(previousGamma);
        }
    }

    private static final class NexusMenu extends Screen {
        protected NexusMenu() {
            super(Text.literal("Nexus Client"));
        }

        @Override
        protected void init() {
            int left = this.width / 2 - 100;
            int top = this.height / 2 - 12;
            this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Fullbright: " + (fullbrightEnabled ? "ON" : "OFF")),
                button -> {
                    toggleFullbright(MinecraftClient.getInstance());
                    button.setMessage(Text.literal("Fullbright: " + (fullbrightEnabled ? "ON" : "OFF")));
                }).dimensions(left, top, 200, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button ->
                MinecraftClient.getInstance().setScreen(null)
            ).dimensions(left, top + 28, 200, 20).build());
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 52, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Right Shift: menu    G: Fullbright"),
                this.width / 2, this.height / 2 - 32, 0xAAAAAA);
            super.render(context, mouseX, mouseY, delta);
        }
    }
}

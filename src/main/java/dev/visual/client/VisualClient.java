package dev.visual.client;

import dev.visual.client.fx.Fx;
import dev.visual.client.gui.ClickGuiScreen;
import dev.visual.client.hud.Hud;
import dev.visual.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualClient implements ClientModInitializer {
    public static final String ID = "visualclient";
    private boolean prevKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        // Sky tint ve duoi cung, HUD ve len tren
        HudElementRegistry.attachElementBefore(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(ID, "sky"), Hud::renderSky);
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(ID, "hud"), Hud::render);

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientTickEvents.END_CLIENT_TICK.register(Fx::tick);

        // Hit Sparks: chi hieu ung hat o phia client, khong doi ket qua danh
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) Fx.hit(entity);
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient mc) {
        if (mc.getWindow() == null) return;
        boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !prevKey) {
            if (mc.currentScreen == null && mc.player != null) {
                mc.setScreen(new ClickGuiScreen());
            } else if (mc.currentScreen instanceof ClickGuiScreen) {
                mc.setScreen(null);
            }
        }
        prevKey = down;
    }
}

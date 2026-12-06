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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisualClient implements ClientModInitializer {
    public static final String ID = "visualclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("VisualClient");
    private boolean prevKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        LOGGER.info("[VisualClient] loaded (v1.5.0). Menu key setting = {}", ModuleManager.THEME.num("Menu Key"));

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
        long win = mc.getWindow().getHandle();
        boolean rshift = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        boolean insert = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_INSERT) == GLFW.GLFW_PRESS;
        boolean down = switch ((int) ModuleManager.THEME.num("Menu Key")) {
            case 1 -> rshift;
            case 2 -> GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
            case 3 -> GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS;
            case 4 -> insert;
            case 5 -> GLFW.glfwGetKey(win, GLFW.GLFW_KEY_HOME) == GLFW.GLFW_PRESS;
            default -> rshift || insert;
        };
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

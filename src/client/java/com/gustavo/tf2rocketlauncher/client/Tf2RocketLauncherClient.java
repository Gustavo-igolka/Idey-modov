package com.gustavo.tf2rocketlauncher.client;

import com.gustavo.tf2rocketlauncher.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class Tf2RocketLauncherClient implements ClientModInitializer {
    private static KeyMapping openMercenaryMenu;
    private static KeyMapping reloadWeapon;
    private static KeyMapping openTeamMenu;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.ROCKET, ThrownItemRenderer::new);
        Tf2Hud.initialize();

        openMercenaryMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.tf2_rocket_launcher.open_mercenary_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.tf2_rocket_launcher"
        ));
        openTeamMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.tf2_rocket_launcher.open_team_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                "category.tf2_rocket_launcher"
        ));
        reloadWeapon = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.tf2_rocket_launcher.reload",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.tf2_rocket_launcher"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMercenaryMenu.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new MercenarySelectScreen());
                }
            }
            while (openTeamMenu.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new TeamSelectScreen());
                }
            }
            while (reloadWeapon.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.player.connection.sendCommand("mercenary reload");
                }
            }
        });
    }
}

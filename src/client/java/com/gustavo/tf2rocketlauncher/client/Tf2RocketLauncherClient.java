package com.gustavo.tf2rocketlauncher.client;

import com.gustavo.tf2rocketlauncher.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class Tf2RocketLauncherClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.ROCKET, ThrownItemRenderer::new);
        Tf2Hud.initialize();
    }
}

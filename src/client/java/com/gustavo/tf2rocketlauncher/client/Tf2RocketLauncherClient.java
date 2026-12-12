package com.gustavo.tf2rocketlauncher.client;

import com.gustavo.tf2rocketlauncher.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class Tf2RocketLauncherClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(ModEntities.ROCKET, ThrownItemRenderer::new);
    }
}

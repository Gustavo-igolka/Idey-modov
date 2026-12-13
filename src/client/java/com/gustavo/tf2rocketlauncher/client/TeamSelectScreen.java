package com.gustavo.tf2rocketlauncher.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TeamSelectScreen extends Screen {
    public TeamSelectScreen() {
        super(Component.literal("Выбор команды"));
    }

    @Override
    protected void init() {
        int x = width / 2;
        int y = height / 2;
        addRenderableWidget(Button.builder(Component.literal("RED"), button -> choose("red"))
                .bounds(x - 104, y - 4, 100, 26).build());
        addRenderableWidget(Button.builder(Component.literal("BLU"), button -> choose("blue"))
                .bounds(x + 4, y - 4, 100, 26).build());
    }

    private void choose(String team) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.connection.sendCommand("mercenary team " + team);
        }
        onClose();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = width / 2;
        int y = height / 2;
        graphics.fill(x - 126, y - 60, x + 126, y + 52, 0xD91B1B1B);
        graphics.fill(x - 126, y - 60, x + 126, y - 57, 0xFFB63B32);
        graphics.drawCenteredString(font, title, x, y - 39, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "Выберите сторону", x, y - 21, 0xFFFFD27A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

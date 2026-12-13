package com.gustavo.tf2rocketlauncher.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class MercenarySelectScreen extends Screen {
    public MercenarySelectScreen() {
        super(Component.literal("Выбор наёмника"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        addRenderableWidget(Button.builder(
                Component.literal("Солдат"),
                button -> selectMercenary("soldier")
        ).bounds(centerX - 100, centerY - 12, 200, 24).build());
    }

    private void selectMercenary(String mercenaryId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.connection.sendCommand("mercenary " + mercenaryId);
        }
        onClose();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Blur/darken the world first, then draw the menu panel once.
        // Screen.render() calls renderBackground() before rendering its widgets.
        super.renderBackground(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        graphics.fill(centerX - 132, this.height / 2 - 66,
                centerX + 132, this.height / 2 + 54, 0xD91B1B1B);
        graphics.fill(centerX - 132, this.height / 2 - 66,
                centerX + 132, this.height / 2 - 63, 0xFFB63B32);
        graphics.drawCenteredString(this.font, this.title, centerX, this.height / 2 - 48, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                "Доступные наёмники", centerX, this.height / 2 - 28, 0xFFFFD27A);
        graphics.drawCenteredString(this.font,
                "Новые классы появятся позже", centerX, this.height / 2 + 25, 0xFFB8B8B8);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

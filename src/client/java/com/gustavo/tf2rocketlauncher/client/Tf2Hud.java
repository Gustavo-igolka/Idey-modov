package com.gustavo.tf2rocketlauncher.client;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class Tf2Hud {
    private Tf2Hud() {}

    public static void initialize() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null) return;

            var player = minecraft.player;
            boolean hasMercenaryEquipment = player.getInventory().items.stream()
                    .anyMatch(stack -> isMercenaryWeapon(stack));
            if (!hasMercenaryEquipment && !isMercenaryWeapon(player.getMainHandItem())) return;

            renderHealth(graphics, player.getHealth(), player.getMaxHealth(),
                    player.getAbsorptionAmount(), graphics.guiWidth(), graphics.guiHeight());
            renderWeapon(graphics, player.getMainHandItem(), graphics.guiWidth(), graphics.guiHeight());
        });
    }

    private static boolean isMercenaryWeapon(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ModItems.ROCKET_LAUNCHER)
                || stack.is(ModItems.SHOTGUN) || stack.is(ModItems.SHOVEL));
    }

    private static void renderHealth(GuiGraphics graphics, float health, float maxHealth,
                                     float absorption, int width, int height) {
        int x = 12;
        int y = height - 38;
        int barWidth = 112;
        int barHeight = 8;
        graphics.fill(x - 4, y - 18, x + barWidth + 4, y + barHeight + 5, 0xB0101010);
        graphics.drawString(Minecraft.getInstance().font,
                "HP " + Math.ceil(health) + "/" + Math.ceil(maxHealth),
                x, y - 13, 0xFFFFFFFF, true);
        graphics.fill(x, y, x + barWidth, y + barHeight, 0xFF3A1717);
        int filled = Math.max(0, Math.min(barWidth, Math.round(barWidth * health / Math.max(1.0F, maxHealth))));
        graphics.fill(x, y, x + filled, y + barHeight, 0xFFE34B4B);
        if (absorption > 0.0F) {
            graphics.drawString(Minecraft.getInstance().font,
                    "+" + Math.ceil(absorption), x + barWidth + 5, y - 1, 0xFFFFD45A, true);
        }
    }

    private static void renderWeapon(GuiGraphics graphics, ItemStack held, int width, int height) {
        if (!isMercenaryWeapon(held)) return;
        String weaponName = held.getHoverName().getString();
        int panelWidth = Math.max(116, Minecraft.getInstance().font.width(weaponName) + 18);
        int x = width - panelWidth - 12;
        int y = height - 40;
        graphics.fill(x, y - 6, width - 8, height - 8, 0xB0101010);
        graphics.drawString(Minecraft.getInstance().font, weaponName,
                x + 8, y + 2, 0xFFFFFFFF, true);
        graphics.fill(x + 8, y + 17, width - 16, y + 19, 0xFFB8A77A);
    }
}

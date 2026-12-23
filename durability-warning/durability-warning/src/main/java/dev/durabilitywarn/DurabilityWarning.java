package dev.durabilitywarn;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class DurabilityWarning implements ClientModInitializer {
    /** Warn when this fraction of durability (or less) is left. */
    private static final double THRESHOLD = 0.10;

    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("durabilitywarn", "warning"),
            (graphics, delta) -> draw(graphics));
    }

    private static void draw(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int y = graphics.guiHeight() / 4;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (!stack.isDamageableItem()) continue;

            int left = stack.getMaxDamage() - stack.getDamageValue();
            if (left > stack.getMaxDamage() * THRESHOLD) continue;

            String text = stack.getHoverName().getString() + " is about to break (" + left + " left)";
            int x = (graphics.guiWidth() - mc.font.width(text)) / 2;
            graphics.text(mc.font, text, x, y, 0xFFFF5555, true);
            y += 12;
        }
    }
}

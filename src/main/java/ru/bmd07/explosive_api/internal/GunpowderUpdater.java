package ru.bmd07.explosive_api.internal;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
public class GunpowderUpdater {
    // Tooltip info
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        int power = GunpowderCounter.getExplosivePowerFromItem(stack);

        if (power > 0) {
            event.getToolTip().add(Component.literal("§6Explosive power: " + power * stack.getCount() + "G"));
        }
    }
}
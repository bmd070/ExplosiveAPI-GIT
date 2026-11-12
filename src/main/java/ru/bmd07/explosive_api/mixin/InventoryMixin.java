package ru.bmd07.explosive_api.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.bmd07.explosive_api.internal.GunpowderUpdater;

//Mixin for onAdd (when you pick up or /give item). There we check and recompute item
@Mixin(Inventory.class)
public class InventoryMixin {
    @Inject(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"))
    private void onAdd(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!stack.isEmpty()) {
            GunpowderUpdater.recomputeIfNull(stack);
        }
    }
}

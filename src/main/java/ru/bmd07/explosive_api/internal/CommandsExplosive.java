package ru.bmd07.explosive_api.internal;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class CommandsExplosive {
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("explosiveAPI")
                        .then(Commands.literal("getInfo")
                                .requires(source -> source.hasPermission(0))
                                .executes(CommandsExplosive::getInfo)
                        )
                        .then(Commands.literal("reload")
                                .requires(source -> source.hasPermission(2))
                                .executes(CommandsExplosive::reload)
                        )
        );
    }

    // Just info of item in hand
    private static int getInfo(CommandContext<CommandSourceStack> context) {
        var player = context.getSource().getPlayer();
        if (player == null) return 0;

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            context.getSource().sendFailure(Component.literal("§cHand is empty!"));
            return 1;
        }

        String itemName = stack.getHoverName().getString();

        double gPower = GunpowderCounter.getRoundedExplosivePower(stack);

        boolean hasG = gPower > 0;

        double totalDblGpower = gPower * stack.getCount();
        long totalLongGpower = (long) gPower * stack.getCount();

        context.getSource().sendSuccess(
                () -> Component.literal("§8===== Explosive Info ====="),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("§7Item: §f" + itemName),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("§7Exist G: " + (hasG ? "§2YES" : "§4NO")),
                false
        );
        if (hasG) {
            context.getSource().sendSuccess(
                    () -> Component.literal("§7Power in one item: §c" + + gPower),
                    false
            );
            context.getSource().sendSuccess(
                    () -> Component.literal("§7All power: §c" + (
                            totalLongGpower > Integer.MAX_VALUE ?
                            String.valueOf(totalLongGpower) :
                            String.valueOf(totalDblGpower)
                    )),
                    false
            );
        }

        return 1;
    }

    // This command reload Map of explosive items values
    private static int reload(CommandContext<CommandSourceStack> context) {
        var player = context.getSource().getPlayer();
        if (player == null) return 0;

        GunpowderCounter.recomputeCache(player.level());
        context.getSource().sendSuccess(
                () -> Component.literal("§aCache recomputed! " + GunpowderCounter.getPowerCache().size() + " items updated"),
                true
        );
        return 1;
    }
}

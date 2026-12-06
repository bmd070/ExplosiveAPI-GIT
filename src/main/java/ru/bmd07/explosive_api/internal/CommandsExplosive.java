package ru.bmd07.explosive_api.internal;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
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
            context.getSource().sendFailure(
                    Component.translatable("command.explosive_api.info.empty")
                            .withStyle(ChatFormatting.WHITE)
            );
            return 1;
        }

        String itemName = stack.getHoverName().getString();

        double gPower = GunpowderCounter.getExplosivePower(stack);
        String sGpower = GunpowderCounter.getStringExplosivePower(stack);

        boolean hasG = gPower > 0;

        String totalGpower = GunpowderCounter.getStringTotalExplosivePower(stack);

        context.getSource().sendSuccess(
                () -> Component.translatable("command.explosive_api.info.header")
                        .withStyle(ChatFormatting.DARK_GRAY),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.translatable(
                        "command.explosive_api.info.item",
                        Component.literal(itemName).withStyle(ChatFormatting.WHITE)
                ).withStyle(ChatFormatting.GRAY),
                false
        );

        Component statusText = hasG
                ? Component.translatable("command.explosive_api.info.yes").withStyle(ChatFormatting.DARK_GREEN)
                : Component.translatable("command.explosive_api.info.no").withStyle(ChatFormatting.DARK_RED);

        context.getSource().sendSuccess(
                () -> Component.translatable("command.explosive_api.info.exist_g", statusText)
                        .withStyle(ChatFormatting.GRAY),
                false
        );

        if (hasG) {
            context.getSource().sendSuccess(
                    () -> Component.translatable(
                            "command.explosive_api.info.power_one",
                            Component.literal(sGpower + "G").withStyle(ChatFormatting.RED)
                    ).withStyle(ChatFormatting.GRAY),
                    false
            );
            context.getSource().sendSuccess(
                    () -> Component.translatable(
                            "command.explosive_api.info.power_all",
                            Component.literal(totalGpower + "G").withStyle(ChatFormatting.RED)
                    ).withStyle(ChatFormatting.GRAY),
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
                () -> Component.translatable("command.explosive_api.info.cache_recomputed",
                        GunpowderCounter.getPowerCache().size())
                        .withStyle(ChatFormatting.GREEN),
                true
        );
        return 1;
    }
}

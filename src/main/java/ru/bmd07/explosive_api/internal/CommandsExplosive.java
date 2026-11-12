package ru.bmd07.explosive_api.internal;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import ru.bmd07.explosive_api.init.ExplosiveDataRegister;
import ru.bmd07.explosive_api.server_packets.SyncMapPayload;

public class CommandsExplosive {
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("explosiveAPI")
                        .then(Commands.literal("getInfo")
                                .requires(source -> source.hasPermission(0))
                                .executes(CommandsExplosive::getInfo)
                        )
                        .then(Commands.literal("recomputeExplosiveItems")
                                .requires(source -> source.hasPermission(2))
                                .executes(CommandsExplosive::recomputeExplosiveItems)
                        )
                        .then(Commands.literal("reloadGpower")
                                .requires(source -> source.hasPermission(2))
                                .executes(CommandsExplosive::reloadGpower)
                        )
                        .then(Commands.literal("forceReloadGpower")
                                .requires(source -> source.hasPermission(2))
                                .executes(CommandsExplosive::forceReloadGpower)
                        )
        );
    }

    //Just info of item in hand
    private static int getInfo(CommandContext<CommandSourceStack> context) {
        var player = context.getSource().getPlayer();
        if (player == null) return 0;

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            context.getSource().sendFailure(Component.literal("§cHand is empty!"));
            return 1;
        }

        String itemName = stack.getDisplayName().getString();

        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());

        Integer componentValue = GunpowderCounter.getExplosivePowerFromItem(stack);

        int cacheValue = GunpowderCounter.getPowerFromCache(id);

        boolean hasComponent = stack.getOrDefault(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get(), 0) > 0 ? true : false;

        context.getSource().sendSuccess(
                () -> Component.literal("§8===== Explosive Info ====="),
                true
        );
        context.getSource().sendSuccess(
                () -> Component.literal("§7Item: §f" + itemName),
                true
        );
        context.getSource().sendSuccess(
                () -> Component.literal("§7Exist G: " + (hasComponent ? "§2YES" : "§4NO")),
                true
        );
        context.getSource().sendSuccess(
                () -> Component.literal("§7Power in item: §b" + (componentValue != null ? componentValue : "§cnull")),
                true
        );
        context.getSource().sendSuccess(
                () -> Component.literal("§7Power from cache: §b" + cacheValue),
                true
        );

        return 1;
    }

    //This command reload Map of explosive items values
    private static int recomputeExplosiveItems(CommandContext<CommandSourceStack> context) {
        var player = context.getSource().getPlayer();
        if (player == null) return 0;

        GunpowderCounter.recomputeCache(player.level());
        context.getSource().sendSuccess(
                () -> Component.literal("§aCache recomputed! " + GunpowderCounter.getPowerCache().size() + " items updated"),
                true
        );
        return 1;
    }

    //This command for reload G power of ALL items in ALL containers in game IF G POWER WAS NOT COMPUTED
    private static int reloadGpower(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        var player = context.getSource().getPlayer();
        if (player == null) return 0;

        GunpowderUpdater.recomputeALL(level, false);

        PacketDistributor.sendToAllPlayers(new SyncMapPayload(GunpowderCounter.getPowerCache()));

        context.getSource().sendSuccess(
                () -> Component.literal("§aG power of ALL items recomputed!"),
                true
        );
        return 1;
    }

    //This command for reload G power of ALL items in ALL containers in game AND FORCE RECOMPUTE ANYWAY (all custom G power from /give will be equated to standard value)
    private static int forceReloadGpower(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        var player = context.getSource().getPlayer();
        if (player == null) return 0;

        GunpowderUpdater.recomputeALL(level, true);

        PacketDistributor.sendToAllPlayers(new SyncMapPayload(GunpowderCounter.getPowerCache()));

        context.getSource().sendSuccess(
                () -> Component.literal("§aALL items force recomputed!"),
                true
        );
        return 1;
    }
}

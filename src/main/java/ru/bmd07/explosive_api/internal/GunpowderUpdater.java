package ru.bmd07.explosive_api.internal;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import ru.bmd07.explosive_api.init.ExplosiveDataRegister;

import static ru.bmd07.explosive_api.Explosive_api.LOGGER;

public class GunpowderUpdater {
    // Start update G power of items
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();
        updateAllItemsOnALLPlayer(server, false);
    }

    // Update player's inventory
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        for (ItemStack stack : event.getEntity().getInventory().items) {
            if (!stack.isEmpty()) {
                recomputeIfNull(stack);
            }
        }
    }

    // Tooltip info
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        int power = GunpowderCounter.getExplosivePowerFromItem(stack);
        //int power = stack.getOrDefault(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get(), 0);

        if (power > 0) {
            event.getToolTip().add(Component.literal("§6Explosive power: " + power * stack.getCount() + "G"));
        }
    }

    // Update items in loaded chunks
    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) return;
        if (!GunpowderCounter.isCacheLoaded()) return;

        if (event.getChunk() instanceof LevelChunk levelChunk) {
            processChunkContainers(levelChunk);
        }
    }

    // Update items in opened containers
    @SubscribeEvent
    public void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!GunpowderCounter.isCacheLoaded()) return;

        AbstractContainerMenu menu = event.getContainer();
        for (Slot slot : menu.slots) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
                recomputeIfNull(stack);
            }
        }
    }

    // Check and recompute ALL slots in ALL containers
    private static void RecomputeALLcontainers(ServerLevel level, boolean isForce) {
        for (Entity entity : level.getEntities().getAll()) {
            if (entity instanceof Container container) {
                if (container instanceof RandomizableContainer randomizable
                        && randomizable.getLootTable() != null){
                    continue;
                }

                for (int slot = 0; slot < container.getContainerSize(); slot++){
                    ItemStack stack = container.getItem(slot);
                    if (!stack.isEmpty()) {
                        if (isForce) recomputeForce(stack);
                        else recomputeIfNull(stack);
                    }
                }
            }
        }

        LOGGER.info("All containers force updated");
    }

    // Check and recompute ALL slots in ALL player
    private static void updateAllItemsOnALLPlayer(MinecraftServer server, boolean isForce) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Player player : level.players()) {
                for (ItemStack stack : player.getInventory().items) {
                    if (isForce) recomputeForce(stack);
                    else recomputeIfNull(stack);
                }
            }
        }

        LOGGER.info("All players updated");
    }

    // Check ALL container in chunk
    private static void processChunkContainers(LevelChunk chunk) {
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (be instanceof Container container) {
                if (be instanceof RandomizableContainer randomizable
                        && randomizable.getLootTable() != null) {
                            continue;
                }
                processContainer(container);
            }
        }
    }

    // Check and recompute if G power is NULL in ALL slots in container
    private static void processContainer(Container container) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (!stack.isEmpty()) {
                recomputeIfNull(stack);
            }
        }
    }

    // Recompute G power if G power is NULL but this is not true
    public static void recomputeIfNull(ItemStack stack) {
        int currentPower = stack.getOrDefault(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get(), 0);

        if (currentPower <= 0) {
            int defaultPower = GunpowderCounter.getExplosivePowerFromItem(stack);

            if (defaultPower > 0) {
                stack.set(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get(), defaultPower);
            }
        }
    }

    // Recompute G power ANYWAY
    public static void recomputeForce(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        int power = GunpowderCounter.getPowerFromCache(id);
        stack.set(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get(), power);
    }

    // Check and recompute ALL players and ALL container
    public static void recomputeALL(ServerLevel level, boolean isForce) {
        GunpowderCounter.recomputeCache(level);
        updateAllItemsOnALLPlayer(level.getServer(), isForce);
        RecomputeALLcontainers(level, isForce);
    }
}
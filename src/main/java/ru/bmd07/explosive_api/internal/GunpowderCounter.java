package ru.bmd07.explosive_api.internal;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import ru.bmd07.explosive_api.data.Node;
import ru.bmd07.explosive_api.server_packets.SyncMapPayload;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static ru.bmd07.explosive_api.Explosive_api.LOGGER;

public class GunpowderCounter {
    // Format to round G power
    private static final DecimalFormat POWER_FORMAT = new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.US));
    static {
        POWER_FORMAT.setRoundingMode(RoundingMode.HALF_UP);
    }

    // List of recipes
    private static final Map<ResourceLocation, Node> ALL_NODES = new HashMap<>();
    // My Map with id-gPower
    private static final Map<ResourceLocation, Double> EXPLOSIVE_MAP = new ConcurrentHashMap<>();
    // My map with id-gPower for ALL items
    private static final Map<ResourceLocation, Double> COMPUTED_RECIPES = new ConcurrentHashMap<>();

    // Bool for to know is analyze started
    private static boolean isAnalyzed = false;

    // Analyze All recipes on server starting
    @SubscribeEvent
    private void onServerStarting(ServerStartedEvent event) {
        analyzeAllRecipes(event.getServer().getLevel(Level.OVERWORLD));
    }

    // Send actual explosive map to players on joining to server
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new SyncMapPayload(EXPLOSIVE_MAP));
        }
    }

    // Main method of analyzer
    public static void analyzeAllRecipes(Level level) {
        // Maybe it helps sometimes
        if (isAnalyzed) return;
        LOGGER.info("Starting scanning all recipes...");
        // Just start time
        long startTime = System.currentTimeMillis();

        // Clear ALL maps and lists
        EXPLOSIVE_MAP.clear();
        ALL_NODES.clear();
        COMPUTED_RECIPES.clear();

        // In Map put ALL G power from config
        EXPLOSIVE_MAP.putAll(ConfigWorker.getAllBaseValues());
        // Copy gPower map in map of items with gPower
        COMPUTED_RECIPES.putAll(EXPLOSIVE_MAP);

        buildRecipeGraph(level);

        // ALL recipes needed in analyze of gPower
        for (Node n : ALL_NODES.values()) {
            analyzeRecipe(n);
        }

        // Just end time
        long endTime = System.currentTimeMillis();

        // Our elapsed time
        long resultTime = endTime - startTime;

        // Analyze ended
        isAnalyzed = true;

        LOGGER.info("Time on analyze spent: " + resultTime + " ms");
    }

    // Main analyzer
    private static void analyzeRecipe(Node root) {
        if (COMPUTED_RECIPES.containsKey(root.getId())) return;

        Deque<Node> stack = new ArrayDeque<>(); // Analyzer stack
        Set<ResourceLocation> visiting = new HashSet<>(); // Loop defender

        stack.push(root);
        visiting.add(root.getId());

        while (!stack.isEmpty()) {
            Node current = stack.peek(); // Current result
            ResourceLocation currentId = current.getId(); // Current id

            // If we computed
            if (COMPUTED_RECIPES.containsKey(currentId)) {
                stack.pop();
                visiting.remove(currentId);
                continue;
            }

            // If this item has no recipe
            if (current.getNext().isEmpty()) {
                COMPUTED_RECIPES.put(currentId, 0.0);
                stack.pop();
                visiting.remove(currentId);
                continue;
            }

            boolean canCompute = true; // Can we compute G POWER!!!

            // Check ingredients
            for (Node child : current.getNext()) {
                ResourceLocation childId = child.getId(); // Ingredient id
                if (COMPUTED_RECIPES.containsKey(childId)) continue; // If computed we continue
                if (visiting.contains(childId)) continue; // If it there again, continue

                // Else if we don't know how many G power there, we compute it
                canCompute = false;
                stack.push(child);
                visiting.add(childId);
                break;
            }

            // If we know G power of all ingredient...
            if (canCompute) {
                double gPower = 0; // G... POWEEER!!!!
                int countOfOutput = current.getOutputCount(); // Count of output
                int countOfRecipes = Math.max(1, current.getCountOfRecipes()); // Count of recipes

                // Sum of all recipe
                for (Node child : current.getNext()) {
                    gPower += COMPUTED_RECIPES.getOrDefault(child.getId(), 0.0);
                }

                gPower /= countOfOutput; // divide by the count of output
                gPower /= countOfRecipes; // divide by the quantity count of recipes

                if (gPower > 0) EXPLOSIVE_MAP.put(currentId, gPower); // Put in explosive map
                COMPUTED_RECIPES.put(currentId, gPower); // Put in computed map

                stack.pop();
                visiting.remove(currentId);
            }
        }
    }

    // Recipe graph builder
    private static void buildRecipeGraph(Level level) {
        RecipeManager recipeManager = level.getRecipeManager();
        var registryAccess = level.registryAccess();

        // Index ALL recipes
        Map<ResourceLocation, List<Recipe<?>>> recipesByResult = new HashMap<>(); // Local recipe map
        Map<ResourceLocation, Integer> outputCounts = new HashMap<>(); // Saver of count of output

        for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
            Recipe<?> recipe = holder.value(); // The recipe
            if (recipe == null) continue;

            ItemStack result = recipe.getResultItem(registryAccess); // Output item
            if (result.isEmpty()) continue;

            ResourceLocation resultId = BuiltInRegistries.ITEM.getKey(result.getItem()); // Id
            recipesByResult.computeIfAbsent(resultId, k -> new ArrayList<>()).add(recipe); // Add to map item-recipes if needed
            outputCounts.putIfAbsent(resultId, result.getCount()); // Save count of output
        }

        // Build the graph
        for (Map.Entry<ResourceLocation, List<Recipe<?>>> entry : recipesByResult.entrySet()) {
            ResourceLocation resultId = entry.getKey(); // id
            List<Recipe<?>> recipes = entry.getValue(); // Its recipes

            Node parentNode = ALL_NODES.computeIfAbsent(resultId, Node::new); // Start point
            parentNode.setCountOfRecipes(recipes.size()); // Link count of recipes
            parentNode.setOutputCount(outputCounts.getOrDefault(resultId, 1)); // Link count of output

            // Check ALL recipes
            for (Recipe<?> recipe : recipes) {
                for (Ingredient ingredient : recipe.getIngredients()) {
                    ItemStack[] items = ingredient.getItems();
                    if (items.length == 0) continue;

                    for (ItemStack item : items) {
                        ResourceLocation ingredientId = BuiltInRegistries.ITEM.getKey(item.getItem()); // Id
                        if (ingredientId.equals(resultId)) continue; // If we saw it, continue

                        Node childNode = ALL_NODES.computeIfAbsent(ingredientId, Node::new); // Ingredient
                        parentNode.add(childNode); // Link ingredient
                    }
                }
            }
        }
    }

    // Check bool of analyze
    public static boolean isCacheLoaded() {
        return isAnalyzed;
    }

    // Public methods for other classes
    // Returns G power of item
    public static double getExplosivePower(ItemStack stack ) {
        if (stack == null || stack.isEmpty()) return 0;

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        double power = EXPLOSIVE_MAP.getOrDefault(itemId, 0.0);

        return power;
    }

    // Returns G power of items but in format 'x.xxxG'. Don't use in big loops
    public static String getStringExplosivePower(ItemStack stack) {
        double power = getExplosivePower(stack);
        if (power <= 0) return "0";

        return POWER_FORMAT.format(power);
    }

    // Same but G power in slot
    public static String getStringTotalExplosivePower(ItemStack stack) {
        double total = getExplosivePower(stack) * stack.getCount();
        if (total <= 0) return "0";

        if (total > Integer.MAX_VALUE) {
            return String.valueOf((long) total);
        }

        return POWER_FORMAT.format(total);
    }

    // Returns copy of Map with id-gPower
    public static Map<ResourceLocation, Double> getPowerCache() {
        return new HashMap<>(EXPLOSIVE_MAP);
    }

    // Starts new analyze
    public static void recomputeCache(Level level) {
        ConfigWorker.updateCache();
        isAnalyzed = false;
        analyzeAllRecipes(level);

        if (!level.isClientSide()) {
            PacketDistributor.sendToAllPlayers(new SyncMapPayload(new HashMap<>(EXPLOSIVE_MAP)));
        }
    }

    // Update client map
    public static void updateClientMap(Map<ResourceLocation, Double> newData) {
        EXPLOSIVE_MAP.clear();
        EXPLOSIVE_MAP.putAll(newData);
    }
}
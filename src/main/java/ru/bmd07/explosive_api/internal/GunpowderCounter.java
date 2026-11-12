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
import ru.bmd07.explosive_api.init.ExplosiveDataRegister;
import ru.bmd07.explosive_api.server_packets.SyncMapPayload;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static ru.bmd07.explosive_api.Explosive_api.LOGGER;

public class GunpowderCounter {
    // List of recipes
    private static final Map<Node, Integer> ALL_RECIPES = new ConcurrentHashMap<>();
    // My Map with id-gPower
    private static final Map<ResourceLocation, Integer> EXPLOSIVE_MAP = new ConcurrentHashMap<>();
    // My map with id-gPower for ALL items
    private static final Map<ResourceLocation, Integer> COMPUTED_RECIPES = new ConcurrentHashMap<>();

    // Bool for to know is analyze started
    private static boolean isAnalyzed = false;

    // Analyze All recipes on server starting
    @SubscribeEvent
    private void onServerStarting(ServerStartedEvent event) {
        analyzeAllRecipes(event.getServer().getLevel(Level.OVERWORLD));
    }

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
        ALL_RECIPES.clear();
        COMPUTED_RECIPES.clear();

        // In Map put ALL G power from config
        EXPLOSIVE_MAP.putAll(ConfigWorker.getAllBaseValues());
        // Copy gPower map in map of items with gPower
        COMPUTED_RECIPES.putAll(EXPLOSIVE_MAP);

        buildRecipeList(level);

        // ALL recipes needed in analyze of gPower
        for (Map.Entry<Node, Integer> e : ALL_RECIPES.entrySet()) {
            Node n = e.getKey();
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

    // Recipe builder
    private static void buildRecipeList(Level level) {
        RecipeManager recipeManager = level.getRecipeManager();

        // Check ALL items in game
        for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
            Recipe<?> recipe = holder.value();
            ItemStack result = recipe.getResultItem(level.registryAccess());
            if (result.isEmpty()) continue;

            ResourceLocation resultId = BuiltInRegistries.ITEM.getKey(result.getItem());

            // Create our 'Node' id(result)-list_of_other_id(recipe) (check class if interested)
            Node tree = new Node(resultId, null);

            // Make tree of recipe of this id
            buildTree(tree, level);

            // This tree we put into map
            ALL_RECIPES.put(tree, result.getCount());
        }
    }

    // Main analyzer
    private static void analyzeRecipe(Node recipe) {
        Deque<Node> stack = new ArrayDeque<>();
        stack.push(recipe);

        while (!stack.isEmpty()) {
            Node current = stack.peek(); // current id in tree
            boolean canICompute = true; // flag to start computing gPower

            if (COMPUTED_RECIPES.containsKey(current.getId())) {
                stack.pop();
                continue;
            }

            if (current.getNext().isEmpty()) {
                COMPUTED_RECIPES.put(current.getId(), 0);
                stack.pop();
                continue;
            }

            // Check ALL id in ingredients
            for (Node node : current.getNext()) {
                if (!COMPUTED_RECIPES.containsKey(node.getId())) {
                    canICompute = false;
                    stack.push(node);
                    break;
                }
            }

            // Computing
            if (canICompute) {
                int gPower = 0; // G power
                int countOfOutput = ALL_RECIPES.getOrDefault(current, 0); // Get count of items in output
                int countOfRecipes = current.getCountOfRecipes();

                for (Node node : current.getNext()) {
                    gPower += COMPUTED_RECIPES.get(node.getId());
                }

                if (countOfOutput > 0) {
                    gPower /= countOfOutput;
                    gPower /= countOfRecipes;
                }

                // Put G power into the map of G power if it > 0
                if (gPower > 0) EXPLOSIVE_MAP.put(current.getId(), gPower);
                // Put G power into the map of G power of ALL items anyway
                COMPUTED_RECIPES.put(current.getId(), gPower);
                // Stop calculating him
                stack.pop();
            }
        }
    }

    // Tree of recipe builder
    private static void buildTree(Node tree, Level level) {
        Queue<Node> queue = new LinkedList<>();
        Set<ResourceLocation> visited = new HashSet<>(); //Loop checker

        queue.add(tree);

        while (!queue.isEmpty()) {
            Node current = queue.poll(); // Current id in tree
            List<Recipe<?>> recipes = getRecipe(current.getId(), level); // All its recipes

            // Skip if we saw it
            if (visited.contains(current.getId())) {
                continue;
            }

            // Add id in checker
            visited.add(current.getId());

            // Check all recipes
            for (Recipe<?> recipe : recipes) {
                if (recipe == null) continue;

                for (Ingredient ingredients : recipe.getIngredients()) {
                    ItemStack[] items = ingredients.getItems();
                    if (items.length <= 0) continue;

                    ItemStack item = items[0];

                    ResourceLocation childId = BuiltInRegistries.ITEM.getKey(item.getItem());

                    Node child = new Node(childId, current);
                    current.add(child);

                    queue.add(child);
                }
            }

            current.setCountOfRecipes(recipes.size());
        }
    }

    // Getting recipes from id
    private static List<Recipe<?>> getRecipe(ResourceLocation id, Level level) {
        return level.getRecipeManager().getRecipes().stream()
                .filter(holder -> {
                    var resultStack = holder.value().getResultItem(level.registryAccess());
                    ResourceLocation resultId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(resultStack.getItem());
                    return resultId.equals(id);
                })
                .map(RecipeHolder::value)
                .collect(Collectors.<Recipe<?>>toList());
    }

    // Check bool of analyze
    public static boolean isCacheLoaded() {
        return isAnalyzed;
    }

    // Public methods for other classes
    // Returns G power of item
    public static int getExplosivePowerFromItem(ItemStack stack) {
        if (stack.isEmpty()) return 0;

        Integer data = stack.get(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get());

        if (data != null && data > 0) {
            return data;
        }

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        int power = EXPLOSIVE_MAP.getOrDefault(itemId, 0);

        if (power > 0) {
            stack.set(ExplosiveDataRegister.GPOWER_EXPLOSIVEAPI_PROPERTIES.get(), power);
        }

        return power;
    }

    // Returns copy of Map with id-gPower
    public static Map<ResourceLocation, Integer> getPowerCache() {
        return new HashMap<>(EXPLOSIVE_MAP);
    }

    // Starts new analyze
    public static void recomputeCache(Level level) {
        ConfigWorker.updateCache();
        isAnalyzed = false;
        analyzeAllRecipes(level);
    }

    // Returns G power from Map
    public static int getPowerFromCache(ResourceLocation id) {
        return EXPLOSIVE_MAP.getOrDefault(id, 0);
    }

    // Update client map
    public static void updateClientMap(Map<ResourceLocation, Integer> newData) {
        EXPLOSIVE_MAP.clear();
        EXPLOSIVE_MAP.putAll(newData);
    }
}
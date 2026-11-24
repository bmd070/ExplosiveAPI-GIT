package ru.bmd07.explosive_api.data;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public class Node {
    private int countOfRecipes; // Count of recipes
    private ResourceLocation id; // Item id
    private int outputCount = 1; // Output count

    private final List<Node> next = new ArrayList<>(); // Next Nodes (ingredients)

    // Just constructor
    public Node(ResourceLocation id) {
        this.id = Objects.requireNonNull(id, "ResourceLocation id cannot be null");
    }

    // Getters
    public List<Node> getNext() {
        return Collections.unmodifiableList(next);
    }

    public ResourceLocation getId() { return id; }

    // Add in list of Nodes (next)
    public void add(Node n) {
        if (n != null) {
            next.add(n);
        }
    }

    // Set count of recipes :^)
    public void setCountOfRecipes(int count) {
        countOfRecipes = count;
    }

    // Get count of recipe
    public int getCountOfRecipes() {
        return countOfRecipes;
    }

    // Set count of items on output
    public void setOutputCount(int outputCount) {
        this.outputCount = Math.max(1, outputCount);
    }

    // Get count of items on output
    public int getOutputCount() {
        return outputCount;
    }
}

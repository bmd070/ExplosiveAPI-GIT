package ru.bmd07.explosive_api.data;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public class Node {
    private int countOfRecipes; // Count of recipes
    private ResourceLocation id; // Item id
    private Node prev; // Previous Node with id etc
    private final List<Node> next = new ArrayList<>(); // Next Nodes (ingredients)

    // Just constructor
    public Node(ResourceLocation id, Node pr) {
        this.id = Objects.requireNonNull(id, "ResourceLocation id cannot be null");
        this.prev = pr;
    }

    // Getters
    public ResourceLocation getId() {
        return id;
    }

    public Node getPrev() {
        return prev;
    }

    public List<Node> getNext() {
        return Collections.unmodifiableList(next);
    }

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
}

package com.example.mcp_shopping_list;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ShoppingCart {

    public record ShoppingItem(String name, int qty) {
    }
    //records are immutable data class

    private final Map<String, ShoppingItem> shoppingList = new ConcurrentHashMap<>();

    /**
     * Adds an item to the shopping list or updates the quantity if it already exists.
     *
     * @param name The name of the item.
     * @param qty The quantity to add.
     * @return A confirmation message.
     */

    @Tool(name = "addItem", description = "Add an item to the shopping list or update its quantity. Specify item name and quantity.")
    public String addItem(String name, int qty) {
        if (name == null || name.trim().isEmpty() || qty <= 0) {
            return "Error: Invalid item name or qty";
        }

        shoppingList.compute(name.toLowerCase(), (key, existingItem) -> {
            if (existingItem == null) {
                return new ShoppingItem(name, qty);
            } else {
                return new ShoppingItem(existingItem.name(), existingItem.qty() + qty);
            }
        });
        return "Added " + qty + "of " + name + "to the shopping list";
    }

    /**
     * Gets all items currently in the shopping list.
     *
     * @return A list of all shopping items.
     */
    @Tool(name = "getItems", description = "Get all items currently in the shopping list. Returns a list of items with their names and quantities.")
    public List<ShoppingItem> getItems() {
        return new ArrayList<>(shoppingList.values());
    }

    /**
     * Removes a specified quantity of an item from the shopping list, or removes the item entirely.
     *
     * @param name The name of the item to remove.
     * @param qty The quantity to remove.
     * @return A confirmation or error message.
     */
    @Tool(name = "removeItem", description = "Remove a specified quantity of an item from the shopping list. Specify item name and quantity to remove. If quantity is not specified or is greater than item quantity, the item is removed.")
    public String removeItem(String name, int qty) {

        // - Handle null/empty name.
        if (name == null || name.trim().isEmpty()) {
            return "Error: Invalid item name.";
        }

        // - Find item (case-insensitive).
        String lowerCaseName = name.toLowerCase();
        ShoppingItem item = shoppingList.get(lowerCaseName);

        // - If item not found, return error.
        if (item == null) {
            return "Error: Item '" + name + "' not found in the shopping list.";
        }

        // - If quantity to remove is invalid or >= current quantity, remove item.
        // - Otherwise, decrement quantity.
        // - Return confirmation.
        if (qty <= 0 || qty >= item.qty()) {
            shoppingList.remove(lowerCaseName);
            return "Removed '" + name + "' from the shopping list.";
        } else {
            shoppingList.put(lowerCaseName, new ShoppingItem(item.name(), item.qty() - qty));
            return "Removed " + qty + " of '" + name + "'. Remaining quantity: "
                    + shoppingList.get(lowerCaseName).qty() + ".";
        }
    }

}

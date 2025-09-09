package com.es.mcp.example.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import com.es.mcp.example.rcords.ShoppingItem;

@Service
public class ShoppingCartService {

    // ~ CONSTANT(S) ----------------------------------------------------------

    private static final String ADD_ITEM_TOOL_NAME = "addItem";
    private static final String ADD_ITEM_TOOL_DESC = "Add an item to the shopping list or update its quantity. Specify item name and quantity.";
    private static final String GET_ITEMS_TOOL_NAME = "getItems";
    private static final String GET_ITEMS_TOOL_DESC = "Get all items currently in the shopping list. Returns a list of items with their names and quantities.";
    private static final String REMOVE_ITEM_TOOL_NAME = "removeItem";
    private static final String REMOVE_ITEM_TOOL_DESC = "Remove a specified quantity of an item from the shopping list. Specify item name and quantity to remove. If quantity is not specified or is greater than item quantity, the item is removed.";
    private static final String MSG_ITEM_ADDED_SUCCESS = "Added %d of %s to the shopping list.";
    private static final String MSG_ITEM_REMOVED_SUCCESS = "Removed '%s' from the shopping list.";
    private static final String MSG_ITEM_PARTIALLY_REMOVED_SUCCESS = "Removed %d of '%s'. Remaining quantity: %d.";
    private static final String ERROR_INVALID_ITEM_OR_QUANTITY = "Error: Invalid item name or quantity.";
    private static final String ERROR_INVALID_ITEM_NAME = "Error: Invalid item name.";
    private static final String ERROR_ITEM_NOT_FOUND = "Error: Item '%s' not found in the shopping list.";

    // ~ ATTRIBUTE(S) ---------------------------------------------------------

    private final Map<String, ShoppingItem> shoppingList = new ConcurrentHashMap<>();

    // ~ TOOL(S) --------------------------------------------------------------

    @Tool(name = ADD_ITEM_TOOL_NAME, description = ADD_ITEM_TOOL_DESC)
    public String addItem(String name, int quantity) {
        if (name == null || name.trim().isEmpty() || quantity <= 0) {
            return ERROR_INVALID_ITEM_OR_QUANTITY;
        }

        shoppingList.compute(name.toLowerCase(), (key, existingItem) -> {
            if (existingItem == null) {
                return new ShoppingItem(name, quantity);
            } else {
                int newQuantity = existingItem.quantity() + quantity;
                return new ShoppingItem(existingItem.name(), newQuantity);
            }
        });

        return String.format(MSG_ITEM_ADDED_SUCCESS, quantity, name);
    }

    @Tool(name = GET_ITEMS_TOOL_NAME, description = GET_ITEMS_TOOL_DESC)
    public List<ShoppingItem> getItems() {
        return new ArrayList<>(shoppingList.values());
    }

    @Tool(name = REMOVE_ITEM_TOOL_NAME, description = REMOVE_ITEM_TOOL_DESC)
    public String removeItem(String name, int quantity) {
        if (name == null || name.trim().isEmpty()) {
            return ERROR_INVALID_ITEM_NAME;
        }

        final String lowerCaseName = name.toLowerCase();
        final ShoppingItem currentItem = shoppingList.get(lowerCaseName);

        if (currentItem == null) {
            return String.format(ERROR_ITEM_NOT_FOUND, name);
        }

        final boolean removeItemCompletely = quantity <= 0 || quantity >= currentItem.quantity();

        if (removeItemCompletely) {
            shoppingList.remove(lowerCaseName);
            return String.format(MSG_ITEM_REMOVED_SUCCESS, name);
        } else {
            int newQuantity = currentItem.quantity() - quantity;
            shoppingList.put(lowerCaseName, new ShoppingItem(currentItem.name(), newQuantity));
            return String.format(MSG_ITEM_PARTIALLY_REMOVED_SUCCESS, quantity, name, newQuantity);
        }
    }
}
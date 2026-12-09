
package com.example.campusbite;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class CartManager {

    private static final Map<String, Integer> cart = new LinkedHashMap<>();
    private static final Map<String, Integer> prices = new LinkedHashMap<>();

    private static SharedPreferences preferences;

    private static final String PREF_NAME = "CampusBiteCart";
    private static final String CART_KEY = "cart_items";

    static {
        prices.put("Classic Veg Burger", 80);
        prices.put("Cheese Pizza", 120);
    }

    // Initialize persistent storage and load saved cart
    public static void initialize(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        loadCart();
    }

    // Load previously saved cart
    private static void loadCart() {

        cart.clear();

        if (preferences == null) {
            return;
        }

        String savedCart = preferences.getString(CART_KEY, "{}");

        try {
            JSONObject jsonObject = new JSONObject(savedCart);
            Iterator<String> keys = jsonObject.keys();

            while (keys.hasNext()) {

                String itemName = keys.next();

                if (prices.containsKey(itemName)) {
                    int quantity = jsonObject.getInt(itemName);

                    if (quantity > 0) {
                        cart.put(itemName, quantity);
                    }
                }
            }

        } catch (Exception e) {
            cart.clear();
        }
    }

    // Save current cart
    private static void saveCart() {

        if (preferences == null) {
            return;
        }

        JSONObject jsonObject = new JSONObject();

        try {
            for (Map.Entry<String, Integer> item : cart.entrySet()) {
                jsonObject.put(item.getKey(), item.getValue());
            }

            preferences.edit()
                    .putString(CART_KEY, jsonObject.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add item
    public static void addItem(String itemName) {

        if (!prices.containsKey(itemName)) {
            return;
        }

        int quantity = cart.containsKey(itemName)
                ? cart.get(itemName) : 0;

        cart.put(itemName, quantity + 1);

        saveCart();
    }

    // Increase quantity
    public static void increaseQuantity(String itemName) {

        if (cart.containsKey(itemName)) {
            cart.put(itemName, cart.get(itemName) + 1);
            saveCart();
        }
    }

    // Decrease quantity
    public static void decreaseQuantity(String itemName) {

        if (cart.containsKey(itemName)) {

            int quantity = cart.get(itemName) - 1;

            if (quantity <= 0) {
                cart.remove(itemName);
            } else {
                cart.put(itemName, quantity);
            }

            saveCart();
        }
    }

    // Remove entire item
    public static void removeItem(String itemName) {

        cart.remove(itemName);
        saveCart();
    }

    // Get cart items
    public static Map<String, Integer> getCart() {
        return cart;
    }

    // Get total bill
    public static int getTotal() {

        int total = 0;

        for (Map.Entry<String, Integer> item : cart.entrySet()) {

            int price = prices.get(item.getKey());

            total += price * item.getValue();
        }

        return total;
    }

    // Get quantity
    public static int getQuantity(String itemName) {

        return cart.containsKey(itemName)
                ? cart.get(itemName) : 0;
    }

    // Get item price
    public static int getPrice(String itemName) {
        return prices.get(itemName);
    }

    // Clear cart and saved data
    public static void clearCart() {

        cart.clear();
        saveCart();
    }
}

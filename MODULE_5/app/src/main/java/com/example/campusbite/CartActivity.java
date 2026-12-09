
package com.example.campusbite;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

public class CartActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "CampusBiteOrderPrefs";
    private static final String KEY_ORDER_ID = "order_id";
    private static final String KEY_ORDER_AMOUNT = "order_amount";
    private static final String KEY_ORDER_STATUS = "order_status";

    private LinearLayout cartItemsContainer;
    private TextView textCartTotal;
    private TextView textEmptyCart;
    private Button buttonCheckout;

    private String currentOrderId;
    private int currentOrderAmount;
    private int orderStatus;

    // 0 = Placed, 1 = Preparing, 2 = Ready

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        try {
            cartItemsContainer = findViewById(R.id.cartItemsContainer);
            textCartTotal = findViewById(R.id.textCartTotal);
            textEmptyCart = findViewById(R.id.textEmptyCart);

            Button buttonBack = findViewById(R.id.buttonBack);
            Button buttonClearCart = findViewById(R.id.buttonClearCart);
            buttonCheckout = findViewById(R.id.buttonCheckout);

            buttonBack.setOnClickListener(v -> finish());

            buttonClearCart.setOnClickListener(v -> clearCart());

            buttonCheckout.setOnClickListener(v -> placeOrder());

            loadOrder();
            displayCart();
            updateCheckoutButton();

            if (currentOrderId != null) {
                showOrderStatusControls();
            }

        } catch (Exception e) {
            showError("Unable to load your cart.");
            android.util.Log.e("CampusBite", "Cart initialization error", e);
        }
    }

    // Display an error message
    private void showError(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    // Save order details safely
    private boolean saveOrder() {
        try {
            SharedPreferences preferences =
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            return preferences.edit()
                    .putString(KEY_ORDER_ID, currentOrderId)
                    .putInt(KEY_ORDER_AMOUNT, currentOrderAmount)
                    .putInt(KEY_ORDER_STATUS, orderStatus)
                    .commit();

        } catch (Exception e) {
            android.util.Log.e("CampusBite", "Order saving error", e);
            return false;
        }
    }

    // Restore saved order
    private void loadOrder() {
        try {
            SharedPreferences preferences =
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            currentOrderId = preferences.getString(KEY_ORDER_ID, null);

            currentOrderAmount = preferences.getInt(
                    KEY_ORDER_AMOUNT, 0
            );

            orderStatus = preferences.getInt(
                    KEY_ORDER_STATUS, 0
            );

            // Validate restored order information
            if (currentOrderId == null || currentOrderId.trim().isEmpty()) {
                currentOrderId = null;
                currentOrderAmount = 0;
                orderStatus = 0;
            }

            if (orderStatus < 0 || orderStatus > 2) {
                orderStatus = 0;
            }

            if (currentOrderAmount < 0) {
                currentOrderAmount = 0;
            }

        } catch (Exception e) {
            android.util.Log.e("CampusBite", "Order loading error", e);

            currentOrderId = null;
            currentOrderAmount = 0;
            orderStatus = 0;

            showError("Could not restore your previous order.");
        }
    }

    // Prevent checkout while an order is active
    private void updateCheckoutButton() {
        if (buttonCheckout == null) {
            return;
        }

        boolean activeOrder =
                currentOrderId != null && orderStatus < 2;

        buttonCheckout.setEnabled(!activeOrder);

        if (activeOrder) {
            buttonCheckout.setText("Complete Current Order First");
        } else {
            buttonCheckout.setText("Proceed to Checkout");
        }
    }

    // Clear cart safely
    private void clearCart() {
        try {
            CartManager.clearCart();
            displayCart();

            Toast.makeText(
                    this,
                    "Cart cleared!",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            android.util.Log.e("CampusBite", "Cart clearing error", e);
            showError("Unable to clear the cart. Please try again.");
        }
    }

    // Place a new order
    private void placeOrder() {

        try {
            // Duplicate checkout protection
            if (currentOrderId != null && orderStatus < 2) {
                showError("Please complete your current order first!");
                return;
            }

            Map<String, Integer> cart = CartManager.getCart();

            if (cart == null || cart.isEmpty()) {
                showError("Your cart is empty!");
                return;
            }

            int total = CartManager.getTotal();

            if (total <= 0) {
                showError("Invalid order amount. Please check your cart.");
                return;
            }

            // Preserve previous order information in case saving fails
            String previousOrderId = currentOrderId;
            int previousAmount = currentOrderAmount;
            int previousStatus = orderStatus;

            currentOrderAmount = total;

            currentOrderId = "CB-" +
                    UUID.randomUUID().toString()
                            .substring(0, 6)
                            .toUpperCase();

            orderStatus = 0;

            // Save order before clearing the cart
            if (!saveOrder()) {
                currentOrderId = previousOrderId;
                currentOrderAmount = previousAmount;
                orderStatus = previousStatus;

                updateCheckoutButton();
                showError("Unable to save your order. Please try again.");
                return;
            }

            // Order successfully saved
            try {
                NotificationHelper.showOrderNotification(
                        this,
                        currentOrderId,
                        currentOrderAmount
                );
            } catch (Exception e) {
                android.util.Log.e(
                        "CampusBite",
                        "Order notification error",
                        e
                );
            }

            Toast.makeText(
                    this,
                    "Order " + currentOrderId +
                            " placed successfully! Total: ₹" +
                            currentOrderAmount,
                    Toast.LENGTH_LONG
            ).show();

            try {
                CartManager.clearCart();
            } catch (Exception e) {
                android.util.Log.e(
                        "CampusBite",
                        "Cart clearing after checkout failed",
                        e
                );

                showError("Order saved, but the cart could not be cleared.");
            }

            displayCart();
            showOrderStatusControls();
            updateCheckoutButton();

        } catch (Exception e) {
            android.util.Log.e("CampusBite", "Checkout error", e);
            showError("Something went wrong during checkout. Please try again.");
        }
    }

    // Get readable order status
    private String getOrderStatusText() {
        if (orderStatus == 1) {
            return "Preparing";
        }

        if (orderStatus == 2) {
            return "Ready for Pickup";
        }

        return "Order Placed";
    }

    // Display order information and status controls
    private void showOrderStatusControls() {

        if (currentOrderId == null || cartItemsContainer == null) {
            return;
        }

        try {
            TextView orderDetails = new TextView(this);

            orderDetails.setText(
                    "Your Order: " + currentOrderId +
                            "\nAmount: ₹" + currentOrderAmount +
                            "\nStatus: " + getOrderStatusText()
            );

            orderDetails.setTextSize(18);
            orderDetails.setTextColor(0xFF252238);
            orderDetails.setPadding(12, 24, 12, 16);

            cartItemsContainer.addView(orderDetails);

            Button buttonPreparing = new Button(this);

            buttonPreparing.setText(
                    orderStatus >= 1
                            ? "Preparing Started"
                            : "Start Preparing"
            );

            Button buttonReady = new Button(this);

            buttonReady.setText(
                    orderStatus == 2
                            ? "Order Ready"
                            : "Ready for Pickup"
            );

            buttonPreparing.setEnabled(orderStatus == 0);
            buttonReady.setEnabled(orderStatus == 1);

            // Start preparing
            buttonPreparing.setOnClickListener(v -> {

                if (orderStatus != 0) {
                    return;
                }

                orderStatus = 1;

                if (!saveOrder()) {
                    orderStatus = 0;
                    showError("Could not update order status.");
                    return;
                }

                orderDetails.setText(
                        "Your Order: " + currentOrderId +
                                "\nAmount: ₹" + currentOrderAmount +
                                "\nStatus: " + getOrderStatusText()
                );

                buttonPreparing.setText("Preparing Started");
                buttonPreparing.setEnabled(false);
                buttonReady.setEnabled(true);

                updateCheckoutButton();

                try {
                    NotificationHelper.showPreparingNotification(
                            this,
                            currentOrderId
                    );
                } catch (Exception e) {
                    android.util.Log.e(
                            "CampusBite",
                            "Preparing notification error",
                            e
                    );
                }

                Toast.makeText(
                        this,
                        "Order preparation started!",
                        Toast.LENGTH_SHORT
                ).show();
            });

            // Mark order as ready
            buttonReady.setOnClickListener(v -> {

                if (orderStatus != 1) {
                    return;
                }

                orderStatus = 2;

                if (!saveOrder()) {
                    orderStatus = 1;
                    showError("Could not update order status.");
                    return;
                }

                orderDetails.setText(
                        "Your Order: " + currentOrderId +
                                "\nAmount: ₹" + currentOrderAmount +
                                "\nStatus: " + getOrderStatusText()
                );

                buttonReady.setText("Order Ready");
                buttonReady.setEnabled(false);

                updateCheckoutButton();

                try {
                    NotificationHelper.showReadyNotification(
                            this,
                            currentOrderId
                    );
                } catch (Exception e) {
                    android.util.Log.e(
                            "CampusBite",
                            "Ready notification error",
                            e
                    );
                }

                Toast.makeText(
                        this,
                        "Your order is ready for pickup!",
                        Toast.LENGTH_LONG
                ).show();
            });

            cartItemsContainer.addView(buttonPreparing);
            cartItemsContainer.addView(buttonReady);

        } catch (Exception e) {
            android.util.Log.e(
                    "CampusBite",
                    "Order status display error",
                    e
            );

            showError("Unable to display order status controls.");
        }
    }

    // Display cart items
    private void displayCart() {

        try {
            cartItemsContainer.removeAllViews();

            Map<String, Integer> cart = CartManager.getCart();

            if (cart == null || cart.isEmpty()) {
                textEmptyCart.setVisibility(View.VISIBLE);
            } else {
                textEmptyCart.setVisibility(View.GONE);
            }

            if (cart != null) {
                for (String itemName : new ArrayList<>(cart.keySet())) {

                    int quantity = CartManager.getQuantity(itemName);
                    int price = CartManager.getPrice(itemName);

                    LinearLayout itemLayout = new LinearLayout(this);
                    itemLayout.setOrientation(LinearLayout.VERTICAL);
                    itemLayout.setPadding(16, 16, 16, 16);
                    itemLayout.setBackgroundColor(0xFFEDEAF5);

                    LinearLayout.LayoutParams itemParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    itemParams.setMargins(0, 0, 0, 16);
                    itemLayout.setLayoutParams(itemParams);

                    TextView name = new TextView(this);
                    name.setText(itemName);
                    name.setTextSize(18);
                    name.setTextColor(0xFF252238);

                    TextView details = new TextView(this);
                    details.setText(
                            "₹" + price + " × " + quantity +
                                    " = ₹" + (price * quantity)
                    );

                    details.setTextSize(15);
                    details.setTextColor(0xFF6549A5);

                    LinearLayout quantityLayout = new LinearLayout(this);
                    quantityLayout.setOrientation(LinearLayout.HORIZONTAL);
                    quantityLayout.setGravity(Gravity.CENTER_VERTICAL);
                    quantityLayout.setPadding(0, 8, 0, 8);

                    Button buttonDecrease = new Button(this);
                    buttonDecrease.setText("−");

                    Button buttonIncrease = new Button(this);
                    buttonIncrease.setText("+");

                    TextView quantityText = new TextView(this);
                    quantityText.setText("  " + quantity + "  ");
                    quantityText.setTextSize(18);
                    quantityText.setTextColor(0xFF252238);
                    quantityText.setGravity(Gravity.CENTER);

                    buttonDecrease.setOnClickListener(v -> {
                        try {
                            CartManager.decreaseQuantity(itemName);
                            displayCart();
                        } catch (Exception e) {
                            android.util.Log.e(
                                    "CampusBite",
                                    "Quantity decrease error",
                                    e
                            );
                            showError("Unable to update item quantity.");
                        }
                    });

                    buttonIncrease.setOnClickListener(v -> {
                        try {
                            CartManager.increaseQuantity(itemName);
                            displayCart();
                        } catch (Exception e) {
                            android.util.Log.e(
                                    "CampusBite",
                                    "Quantity increase error",
                                    e
                            );
                            showError("Unable to update item quantity.");
                        }
                    });

                    quantityLayout.addView(buttonDecrease);
                    quantityLayout.addView(quantityText);
                    quantityLayout.addView(buttonIncrease);

                    Button removeButton = new Button(this);
                    removeButton.setText("Remove Item");

                    removeButton.setOnClickListener(v -> {
                        try {
                            CartManager.removeItem(itemName);
                            displayCart();

                            Toast.makeText(
                                    this,
                                    "Item removed!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } catch (Exception e) {
                            android.util.Log.e(
                                    "CampusBite",
                                    "Item removal error",
                                    e
                            );
                            showError("Unable to remove this item.");
                        }
                    });

                    itemLayout.addView(name);
                    itemLayout.addView(details);
                    itemLayout.addView(quantityLayout);
                    itemLayout.addView(removeButton);

                    cartItemsContainer.addView(itemLayout);
                }
            }

            textCartTotal.setText(
                    "Total: ₹" + CartManager.getTotal()
            );

        } catch (Exception e) {
            android.util.Log.e(
                    "CampusBite",
                    "Cart display error",
                    e
            );

            textEmptyCart.setVisibility(View.VISIBLE);
            textCartTotal.setText("Total: ₹0");
            showError("Unable to display cart items.");
        }
    }
}

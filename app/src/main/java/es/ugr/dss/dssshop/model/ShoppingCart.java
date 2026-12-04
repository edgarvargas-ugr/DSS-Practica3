package es.ugr.dss.dssshop.model;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();
    private static ShoppingCart instance;

    private static final String PREFS = "dssshop_cart";
    private static final String KEY = "items";
    private SharedPreferences prefs;

    public static synchronized ShoppingCart getInstance() {
        if (instance == null) {
            instance = new ShoppingCart();
        }
        return instance;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void addProducts(Product p) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(p.getId())) {
                item.increase();
                save();
                return;
            }
        }
        items.add(new CartItem(p));
        save();
    }

    public void removeProducts(int position) {
        CartItem item = items.get(position);
        item.decrease();
        if (item.getQuantity() == 0) {
            items.remove(position);
        }
        save();
    }

    public double sumarProducts() {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        return total;
    }

    public void clear() {
        items.clear();
        save();
    }
    public void init(Context ctx) {
        if (prefs != null) return;
        prefs = ctx.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY, null);
        if (json != null) {
            List<CartItem> saved = new Gson().fromJson(json,
                    new TypeToken<List<CartItem>>() {}.getType());
            if (saved != null) {
                items.clear();
                items.addAll(saved);
            }
        }
    }

    private void save() {
        if (prefs != null) {
            prefs.edit().putString(KEY, new Gson().toJson(items)).apply();
        }
    }
}

package es.ugr.dss.dssshop.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();
    private static ShoppingCart instance;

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
                item.increase();          // ya estaba: suma 1
                return;
            }
        }
        items.add(new CartItem(p));       // nuevo: cantidad 1
    }

    public void removeProducts(int position) {
        CartItem item = items.get(position);
        item.decrease();
        if (item.getQuantity() == 0) {
            items.remove(position);
        }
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
    }
}

package ci553.happyshop.catalogue;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class Trolley {
    private final Map<String, Product> products = new TreeMap<>();
       @return

    public boolean add(Product product) {
        if (product == null) {
            return false;
        }

        Product existing = products.get(product.getProductId());
        int requestedQuantity = product.getOrderedQuantity();
        int currentQuantity = existing == null ? 0 : existing.getOrderedQuantity();
        if (currentQuantity + requestedQuantity > product.getStockQuantity()) {
            return false;
        }

        if (existing == null) {
            products.put(product.getProductId(), copyProduct(product));
        } else {
            existing.setOrderedQuantity(currentQuantity + requestedQuantity);
        }
        return true;
    }

    public boolean increase(String productId) {
        Product product = products.get(productId);
        if (product == null || product.getOrderedQuantity() >= product.getStockQuantity()) {
            return false;
        }
        product.setOrderedQuantity(product.getOrderedQuantity() + 1);
        return true;
    }

    public boolean decrease(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            return false;
        }
        if (product.getOrderedQuantity() == 1) {
            products.remove(productId);
        } else {
            product.setOrderedQuantity(product.getOrderedQuantity() - 1);
        }
        return true;
    }

    public boolean remove(String productId) {
        return products.remove(productId) != null;
    }

    public void clear() {
        products.clear();
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    public ArrayList<Product> getProducts() {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            result.add(copyProduct(product));
        }
        return result;
    }

    private Product copyProduct(Product product) {
        Product copy = new Product(
                product.getProductId(),
                product.getProductDescription(),
                product.getProductImageName(),
                product.getUnitPrice(),
                product.getStockQuantity()
        );
        copy.setOrderedQuantity(product.getOrderedQuantity());
        return copy;
    }
}

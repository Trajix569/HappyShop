package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.utility.InputValidator;
import ci553.happyshop.utility.ProductListFormatter;
import ci553.happyshop.utility.StorageLocation;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;




public class CustomerModel {
    public CustomerView cusView;
    public DatabaseRW databaseRW;

    private Product theProduct;
    private final Trolley trolley = new Trolley();

    private String imageName = "imageHolder.jpg";
    private String displayLaSearchResult = "No Product was searched yet";
    private String displayTaTrolley = "";
    private String displayTaReceipt = "";

    void search() throws SQLException {
        String productId = cusView.tfId.getText().trim();
        if (productId.isEmpty()) {
            theProduct = null;
            displayLaSearchResult = "Please enter a product ID";
        } else if (!InputValidator.isProductId(productId)) {
            theProduct = null;
            displayLaSearchResult = "Product ID must be exactly 4 digits";
        } else {
            theProduct = databaseRW.searchByProductId(productId);
            if (theProduct != null && theProduct.getStockQuantity() > 0) {
                double unitPrice = theProduct.getUnitPrice();
                String description = theProduct.getProductDescription();
                int stock = theProduct.getStockQuantity();

                String baseInfo = String.format(
                        "Product_Id: %s%n%s,%nPrice: £%.2f",
                        productId,
                        description,
                        unitPrice
                );
                String quantityInfo = stock < 100 ? String.format("%n%d units left.", stock) : "";
                displayLaSearchResult = baseInfo + quantityInfo;
            } else {
                theProduct = null;
                displayLaSearchResult = "No Product was found with ID " + productId;
            }
        }
        updateView();
    }

    void addToTrolley() {
        if (theProduct != null) {
            if (!trolley.add(theProduct)) {
                displayLaSearchResult = "The trolley quantity cannot exceed the available stock";
            }
            refreshTrolleyDisplay();
        } else {
            displayLaSearchResult = "Please search for an available product before adding it to the trolley";
        }
        displayTaReceipt = "";
        updateView();
    }

    void increaseTrolleyQuantity() {
        changeTrolleyQuantity("increase");
    }

    void decreaseTrolleyQuantity() {
        changeTrolleyQuantity("decrease");
    }

    void removeFromTrolley() {
        String productId = getValidTrolleyProductId();
        if (productId == null) {
            updateView();
            return;
        }
        if (!trolley.remove(productId)) {
            displayLaSearchResult = "Product " + productId + " is not in the trolley";
        }
        refreshTrolleyDisplay();
        updateView();
    }

    private void changeTrolleyQuantity(String change) {
        String productId = getValidTrolleyProductId();
        if (productId == null) {
            updateView();
            return;
        }
        boolean changed = change.equals("increase")
                ? trolley.increase(productId)
                : trolley.decrease(productId);
        if (!changed) {
            displayLaSearchResult = "Unable to " + change + " product " + productId;
        }
        refreshTrolleyDisplay();
        updateView();
    }

    private String getValidTrolleyProductId() {
        String productId = cusView.getTrolleyProductId();
        if (!InputValidator.isProductId(productId)) {
            displayLaSearchResult = "Enter the 4-digit product ID to change a trolley item";
            return null;
        }
        return productId;
    }

    private void refreshTrolleyDisplay() {
        displayTaTrolley = trolley.isEmpty()
                ? ""
                : ProductListFormatter.buildString(trolley.getProducts());
    }

    void checkOut() throws IOException, SQLException {
        if (!trolley.isEmpty()) {
            ArrayList<Product> trolleyProducts = trolley.getProducts();
            ArrayList<Product> insufficientProducts = databaseRW.purchaseStocks(trolleyProducts);

            if (insufficientProducts.isEmpty()) {
                OrderHub orderHub = OrderHub.getOrderHub();
                Order theOrder = orderHub.newOrder(trolleyProducts);
                trolley.clear();
                displayTaTrolley = "";
                displayTaReceipt = String.format(
                        "Order_ID: %s%nOrdered_Date_Time: %s%n%s",
                        theOrder.getOrderId(),
                        theOrder.getOrderedDateTime(),
                        ProductListFormatter.buildString(theOrder.getProductList())
                );
            } else {
                StringBuilder errorMsg = new StringBuilder();
                for (Product product : insufficientProducts) {
                    errorMsg.append("• ").append(product.getProductId()).append(", ")
                            .append(product.getProductDescription()).append(" (Only ")
                            .append(product.getStockQuantity()).append(" available, ")
                            .append(product.getOrderedQuantity()).append(" requested)")
                            .append(System.lineSeparator());
                }
                theProduct = null;
                displayLaSearchResult =
                        "Checkout failed due to insufficient stock for the following products:"
                                + System.lineSeparator() + errorMsg;
            }
        } else {
            displayTaTrolley = "Your trolley is empty";
        }
        updateView();
    }

    void cancel() {
        trolley.clear();
        displayTaTrolley = "";
        updateView();
    }

    void closeReceipt() {
        displayTaReceipt = "";
    }

    void updateView() {
        if (theProduct != null) {
            imageName = theProduct.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + imageName;
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            imageName = imageFullPath.toUri().toString();
        } else {
            imageName = "imageHolder.jpg";
        }
        cusView.update(imageName, displayLaSearchResult, displayTaTrolley, displayTaReceipt);
    }

    public ArrayList<Product> getTrolley() {
        return trolley.getProducts();
    }
}

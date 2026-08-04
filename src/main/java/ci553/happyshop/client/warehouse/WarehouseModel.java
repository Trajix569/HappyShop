package ci553.happyshop.client.warehouse;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.storageAccess.DerbyRW;
import ci553.happyshop.storageAccess.ImageFileManager;
import ci553.happyshop.utility.InputValidator;
import ci553.happyshop.utility.StorageLocation;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class WarehouseModel {
    public WarehouseView view;
    public DatabaseRW databaseRW; 
                         

    private ArrayList<Product> productList = new ArrayList<>(); 
    private Product theSelectedPro; 
    private String theNewProId;

    
    String displayIdEdit="";
    String displayPriceEdit="";
    String displayStockEdit="";
    String displayDescriptionEdit="";
    String displayImageUrlEdit ="WarehouseImageHolder.jpg";

    public HistoryWindow historyWindow;
    public AlertSimulator alertSimulator;
    private String displayInputErrorMsg =""; 
    private ArrayList<String> displayManageHistory = new ArrayList<>(); 
                                                               
    private enum ManageProductType{
        Edited,
        Deleted,
        New
    }

    private enum UpdateForAction{
        
        BtnSearch,  
        BtnEdit,
        BtnDelete,

        
        BtnChangeStockBy, 
        BtnSummitEdit,
        BtnCancelEdit,

        
        BtnCancelNew,
        BtnSummitNew,

        
        ShowInputErrorMsg
    }

    void doSearch() throws SQLException {
        String keyword = view.tfSearchKeyword.getText().trim();
        if (keyword.isEmpty()) {
            productList.clear();
            displayInputErrorMsg = "Enter a product ID or name before searching.";
            updateView(UpdateForAction.BtnSearch);
            updateView(UpdateForAction.ShowInputErrorMsg);
            return;
        }
        productList = databaseRW.searchProduct(keyword);
        updateView(UpdateForAction.BtnSearch);
    }

    void doDelete() throws SQLException, IOException {
        System.out.println("delete gets called in model");
        Product pro  = view.obrLvProducts.getSelectionModel().getSelectedItem();
        if (pro != null ) {
            theSelectedPro = pro;
            productList.remove(theSelectedPro); 

            
            databaseRW.deleteProduct(theSelectedPro.getProductId());

            
            String imageName = theSelectedPro.getProductImageName(); 
            ImageFileManager.deleteImageFile(StorageLocation.imageFolder, imageName);

            updateView(UpdateForAction.BtnDelete);
            theSelectedPro = null;
        }
        else{
            System.out.println("No product was selected");
        }
    }

    void doEdit() {
        System.out.println("Edit gets called in model");
        Product pro = view.obrLvProducts.getSelectionModel().getSelectedItem();
        if (pro != null) {
            theSelectedPro = pro;
            displayIdEdit = theSelectedPro.getProductId();
            displayPriceEdit = String.format("%.2f", theSelectedPro.getUnitPrice());
            displayStockEdit = String.valueOf (theSelectedPro.getStockQuantity());
            displayDescriptionEdit = theSelectedPro.getProductDescription();

            String relativeImageUri = StorageLocation.imageFolder + theSelectedPro.getProductImageName();
            Path imageFullPath = Paths.get(relativeImageUri).toAbsolutePath();
            displayImageUrlEdit = imageFullPath.toUri().toString(); 

            System.out.println("get new pro image name: " + displayImageUrlEdit);
            updateView(UpdateForAction.BtnEdit);
        }
        else{
            System.out.println("No product was selected");
        }

    }

    void doCancel(){
       if(view.theProFormMode.equals("EDIT")){
           updateView(UpdateForAction.BtnCancelEdit);
           theSelectedPro = null;
       }
       if(view.theProFormMode.equals("NEW")){
           updateView(UpdateForAction.BtnCancelNew);
           theNewProId = null;
       }
    }
    void doSummit() throws SQLException, IOException {
        if(view.theProFormMode.equals("EDIT")){
            doSubmitEdit();
        }
        if(view.theProFormMode.equals("NEW")){
            doSubmitNew();
        }
    }

    private void doSubmitEdit() throws IOException, SQLException {
        System.out.println("ok edit is called");
        if(theSelectedPro!=null) {
            String id=theSelectedPro.getProductId();
            System.out.println("theSelectedPro " + id); 
            String imageName = theSelectedPro.getProductImageName();

            String textPrice =view.tfPriceEdit.getText().trim();
            String textStock =view.tfStockEdit.getText().trim();
            String description = view.taDescriptionEdit.getText().trim();

            if(view.isUserSelectedImageEdit == true){  
                ImageFileManager.deleteImageFile(StorageLocation.imageFolder, imageName); 
                
                
                String newImageNameWithExtension = ImageFileManager.copyFileToDestination(view.userSelectedImageUriEdit, StorageLocation.imageFolder,id);
                imageName = newImageNameWithExtension;
            }

            if(validateInputEditChild(textPrice,textStock,description)==false){
                updateView(UpdateForAction.ShowInputErrorMsg);
            }
            else{
                double price = Double.parseDouble(textPrice);
                int stock= Integer.parseInt(textStock);
                
                databaseRW.updateProduct(id,description,price,imageName,stock);

                updateView(UpdateForAction.BtnSummitEdit);
                theSelectedPro=null;
            }
        }
        else{
            System.out.println("No Product Selected");
        }
    }

    void doChangeStockBy(String addOrSub) throws SQLException {
        int oldStock = Integer.parseInt(view.tfStockEdit.getText().trim());
        String textChangeBy = view.tfChangeByEdit.getText().trim();
        if (!InputValidator.isPositiveInteger(textChangeBy)) {
            displayInputErrorMsg = "Stock change must be a positive whole number.";
            updateView(UpdateForAction.ShowInputErrorMsg);
            return;
        }

        int changeBy = Integer.parseInt(textChangeBy);
        if (addOrSub.equals("sub") && changeBy > oldStock) {
            displayInputErrorMsg = "Stock cannot be reduced below zero.";
            updateView(UpdateForAction.ShowInputErrorMsg);
            return;
        }

        int newStock = addOrSub.equals("add")
                ? oldStock + changeBy
                : oldStock - changeBy;
        displayStockEdit = String.valueOf(newStock);
        updateView(UpdateForAction.BtnChangeStockBy);
    }

    private void doSubmitNew() throws SQLException, IOException {
        System.out.println("Adding new Pro in model");

        
        theNewProId = view.tfIdNewPro.getText().trim();
        String textPrice = view.tfPriceNewPro.getText().trim();
        String textStock = view.tfStockNewPro.getText().trim();
        String description = view.taDescriptionNewPro.getText().trim();
        String iPath = view.imageUriNewPro; 

        
        if (validateInputNewProChild(theNewProId, textPrice, textStock, description, iPath) ==false) {
            updateView(UpdateForAction.ShowInputErrorMsg);
        } else {
            
            
            String imageNameWithExtension = ImageFileManager.copyFileToDestination(view.imageUriNewPro, StorageLocation.imageFolder,theNewProId);
            double price = Double.parseDouble(textPrice);
            int stock = Integer.parseInt(textStock);

            
            
            databaseRW.insertNewProduct(theNewProId,description,price,imageNameWithExtension,stock);
            updateView(UpdateForAction.BtnSummitNew);
            theNewProId = null;
        }
    }

    private  boolean validateInputEditChild(String txPrice, String txStock,
                                         String description) throws SQLException {

        StringBuilder errorMessage = new StringBuilder();

        if (!InputValidator.isPositivePrice(txPrice))
            errorMessage.append("\u2022 Price must be positive with no more than two decimal places.\n");

        
        if(!view.tfChangeByEdit.getText().trim().isEmpty()){
            errorMessage.append("\u2022 Change stock by not applied.\n");
        }

        if (!InputValidator.isNonNegativeInteger(txStock))
            errorMessage.append("\u2022 Stock quantity must be a non-negative whole number.\n");

        
        if (description.isEmpty())
            errorMessage.append("\u2022 Product description cannot be empty.");

        
        if (errorMessage.length() > 0) {
            displayInputErrorMsg = errorMessage.toString();
            return false;
        }
        return true;
    }

    private  boolean validateInputNewProChild(String id, String txPrice, String txStock,
                                   String description, String imageUri) throws SQLException {

        StringBuilder errorMessage = new StringBuilder();
        
        boolean validProductId = InputValidator.isProductId(id);
        if (!validProductId)
            errorMessage.append("\u2022 Product ID must be exactly 4 digits.\n");

        
        if(validProductId && !databaseRW.isProIdAvailable(id))
            errorMessage.append("\u2022 Product ID " + id + " is not available.\n");

        if (!InputValidator.isPositivePrice(txPrice))
            errorMessage.append("\u2022 Price must be positive with no more than two decimal places.\n");

        if (!InputValidator.isNonNegativeInteger(txStock))
            errorMessage.append("\u2022 Stock quantity must be a non-negative whole number.\n");

        
        if (description.isEmpty())
            errorMessage.append("\u2022 Product description cannot be empty.\n");

        
        if (imageUri == null )
            errorMessage.append("\u2022 An image must be selected.");

        
        if (errorMessage.length() > 0) {
            displayInputErrorMsg = errorMessage.toString();
            return false;
        }
        return true;
    }


    private void updateView(UpdateForAction updateFor){
        switch (updateFor) {
            case UpdateForAction.BtnSearch:
                view.updateObservableProductList(productList);
                break;
            case UpdateForAction.BtnEdit:
                view.updateEditProductChild(displayIdEdit,displayPriceEdit,displayStockEdit,displayDescriptionEdit,displayImageUrlEdit);
                break;
            case UpdateForAction.BtnDelete:
                view.updateObservableProductList(productList); 
                showManageStockHistory(ManageProductType.Deleted);
                view.resetEditChild();
                alertSimulator.closeAlertSimulatorWindow(); 
                break;

            case UpdateForAction.BtnChangeStockBy:
                view.updateBtnAddSub(displayStockEdit);
                alertSimulator.closeAlertSimulatorWindow(); 
                break;

            case UpdateForAction.BtnCancelEdit:
                view.resetEditChild();
                alertSimulator.closeAlertSimulatorWindow(); 
                break;

            case UpdateForAction.BtnSummitEdit:
                showManageStockHistory(ManageProductType.Edited);
                view.resetEditChild();
                alertSimulator.closeAlertSimulatorWindow(); 
                break;

            case UpdateForAction.BtnCancelNew:
                view.resetNewProChild();
                alertSimulator.closeAlertSimulatorWindow(); 
                break;

            case UpdateForAction.BtnSummitNew:
                showManageStockHistory(ManageProductType.New );
                view.resetNewProChild();
                alertSimulator.closeAlertSimulatorWindow(); 
                break;

            case UpdateForAction.ShowInputErrorMsg:
                alertSimulator.showErrorMsg(displayInputErrorMsg);
        }
    }

    private void showManageStockHistory(ManageProductType type){
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String record="";
        switch (type) {
            case ManageProductType.Edited:
                record = theSelectedPro.getProductId() + " edited successfully, " + dateTime;
                break;
            case ManageProductType.Deleted:
                record = theSelectedPro.getProductId() + " deleted successfully, " + dateTime;
                break;
            case ManageProductType.New :
                record = theNewProId + " added to database successfully, " + dateTime;
        }
        if(!record.equals(""))
            displayManageHistory.add(record);
        historyWindow.showManageHistory(displayManageHistory);
    }

}

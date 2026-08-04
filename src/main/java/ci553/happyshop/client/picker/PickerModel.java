package ci553.happyshop.client.picker;

import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.orderManagement.OrderState;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

public class PickerModel {
    public PickerView pickerView;
    private OrderHub orderHub = OrderHub.getOrderHub();

    
    private String displayTaOrderMap="";
    private String displayTaOrderDetail ="";

    
    private static TreeMap<Integer, OrderState> orderMap = new TreeMap<>();

    private int theOrderId=0; 
                              
    private OrderState theOrderState;


    public boolean doProgressing() throws IOException {
        for (Map.Entry<Integer, OrderState> entry : orderMap.entrySet()) {
            int orderId = entry.getKey();
            if (entry.getValue() == OrderState.Ordered && OrderLockRegistry.tryLock(orderId)) {
                theOrderId = orderId; 
                theOrderState = OrderState.Progressing;
                try {
                    notifyOrderHub(); 
                    updatePickerView(); 
                    return true; 
                } catch (IOException exception) {
                    OrderLockRegistry.unlock(orderId);
                    theOrderId = 0;
                    theOrderState = null;
                    throw exception;
                }
            }
        }
        displayTaOrderMap = buildOrderMapString()
                + "\nNo unassigned orders available.";
        updatePickerView();
        return false;
    }

    public void doCollected() throws IOException {
        if(theOrderId!=0 && OrderLockRegistry.isLocked(theOrderId)){
            int completedOrderId = theOrderId;
            theOrderState = OrderState.Collected;
            notifyOrderHub(); 
            displayTaOrderDetail = "";
            theOrderId=0;  
            theOrderState = null;
            OrderLockRegistry.unlock(completedOrderId);
            updatePickerView(); 
        }
    }

    
    
    public void registerWithOrderHub(){
        OrderHub orderHub = OrderHub.getOrderHub();
        orderHub.registerPickerModel(this);
    }

    
    
    
    private void notifyOrderHub() throws IOException {
        orderHub.changeOrderStateMoveFile(theOrderId, theOrderState);
        if (theOrderState == OrderState.Progressing) {
            
            displayTaOrderDetail = orderHub.getOrderDetailForPicker(theOrderId);
        }
    }

    
    
    public void setOrderMap(TreeMap<Integer,OrderState> om) {
        orderMap.clear();
        orderMap.putAll(om);
        displayTaOrderMap= buildOrderMapString();
        updatePickerView();
    }

    
    
    private String buildOrderMapString() {
        StringBuilder sb = new StringBuilder();
        for(Map.Entry<Integer, OrderState> entry : orderMap.entrySet()) {
            int orderId = entry.getKey();
            OrderState orderState = entry.getValue();
            sb.append(orderId).append(" ".repeat(8)).append(orderState).append("\n");
        }
        return sb.toString();
    }

    private void updatePickerView()
    {
        pickerView.update(displayTaOrderMap,displayTaOrderDetail);
    }
}

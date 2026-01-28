package StartLib;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import DenomLib.Denomination;
import ItemSelectLib.PresetItem;
import Models.DenominationItem;
import Models.Maintenance;
import Models.Money;
import Models.Order;
import Models.SellingOperator;
import Models.VM_Factory;
import Models.VM_Item;
import Models.VM_Regular;
import Models.VM_Slot;
import Models.VM_Special;
import Models.VM_StockedInfo;
/**
 * This class is responsible for storing the data that is found in the Vending Machine
 *
 * @author Paul Josef P. Agbuya
 * @author Vince Kenneth D. Rojo
 */
public class AppModel 
{
    public AppModel()
    {
        this.factory = new VM_Factory();
        this.seller = null;
        this.maintainer = null;
        this.itemOrder = new ArrayList<String>();
        this.vendingMachines = new ArrayList<VM_Regular>();
        this.currInd = -1;
        this.currSlotCap = 8;
        this.currItemCap = 10;
        this.currItemSlot = 0;
    }
    public ArrayList<Order> getOrderList()
    {
        return this.maintainer.getOrderHistory();
    }
    public boolean isEmptyVM()
    {
        if(currInd == -1)
            return true;
        return false;
    }
    public void addVM(String vmType, String name, int nOfSlots, int nOfItems)
    {

        
        if(currInd >= 0)
        {
            this.factory.sendOutVM();
        }
        currInd++;
        this.vendingMachines.add(this.factory.createBlankVM(vmType.substring(0, 1), 
                                                            name, nOfSlots, 
                                                            nOfItems));
        this.currSlotCap = nOfSlots;
        this.currItemCap = nOfItems;
        this.seller = getVendingMachine().getOperator();
        this.maintainer = getVendingMachine().getMaintenance();
    

    }
    public void updateVendingRepriceRestock(LinkedHashMap<String, Integer> restockInfo,
                                            LinkedHashMap<String, Double> repriceInfo)
    {
        int slotNum = 1;



        for(Map.Entry<String, Integer> entryRestock : restockInfo.entrySet())
        {


            this.maintainer.replaceItemStock(entryRestock.getKey(), entryRestock.getValue(),
                                                slotNum);

            slotNum++;

            
        }
        for(Map.Entry<String, Double> entryReprice: repriceInfo.entrySet())
        {
            this.maintainer.repriceItems(entryReprice.getKey(), entryReprice.getValue());
           
        }

    }
    public void recordCurrentInventory()
    {
        this.maintainer.recordCurrentInventory();
    }
    public ArrayList<VM_StockedInfo> getStockedInfos()
    {
       return this.maintainer.getStockedInfos();

    }
    public VM_StockedInfo getStockedInfos(int i)
    {
       return this.maintainer.getStockedInfos().get(i);

    }
    public int findSlotNumInVM(String name) {
        VM_Slot[] slots = getVendingMachine().getSlots();
        int ind = -1;


        for(int i = 0; i< slots.length; i++)
        {
            if(slots[i] != null &&
               slots[i].getSlotItemName() != null && 
               slots[i].getSlotItemName().equalsIgnoreCase(name))
            {
                ind = i+1;
                return ind;

            }

        }
        return ind;

    }
    public String findSlotNameInVM(int num) {
        if(getVendingMachine().getSlot(num-1) != null)
            return getVendingMachine().getSlot(num-1).getSlotItemName();
        return null;
    }
    public String findSlotCaloriesInVM(int num) {
        if(getVendingMachine().getSlot(num-1) != null)
            return "" + getVendingMachine().getSlot(num-1).getItems().get(0).getItemCalories();
        return null;
    }
    public String findSlotPriceInVM(int num) {
        if(getVendingMachine().getSlot(num-1) != null)
            return "" + getVendingMachine().getSlot(num-1).getItems().get(0).getItemPrice();
        return null;
    }
    public String findSlotStockInVM(int num) {
        if(getVendingMachine().getSlot(num-1) != null)
            return "" + getVendingMachine().getSlot(num-1).getItems().size();
        return null;
    }
    public LinkedHashMap<String, ArrayList<DenominationItem>> getCashReserves()
    {
        return getVendingMachine().getCurrentMoney().getDenominations();
    }
    //Selling
    public String addToRegOrder(int slotNum, int qty) 
    {
        
        this.seller.createNewOrder();
        return this.seller.addToOrder(slotNum,qty);

    }
    public void resetSellVar()
    {
        this.seller.resetDefaults();
    }
    public void discontinueTransaction()
    {
        this.seller.discontinueTransaction();
        this.seller.resetDefaults();
        
    }

    public double getTotalChangeAfterPayment()
    {
        return this.seller.getChangeDue();
    }
    public LinkedHashMap<String, ArrayList<DenominationItem>> getChangeAfterPayment()
    {
        return getVendingMachine().getChange().getDenominations();
    }
    public String addToPayment(String moneyName) 
    {
        return this.seller.addToPayment(moneyName);

    }
    public String subToPayment(String moneyName) 
    {
        return this.seller.subtractFromPayment(moneyName);

    }
    public String proceedTransaction() 
    {
        String msg;
        this.seller.calculateBasicInformation();
        msg = this.seller.validateTransaction();
        if(msg == null)
        {
            this.seller.proceedTransaction();
            soldItems = this.seller.getSoldItems();

            
            
        }
        
        return msg;

    }

    public String addToSpOrder(int slotNum, int qty) 
    {
        this.seller.createNewOrder();
        return this.seller.addToOrder(slotNum,qty);
    }
    public boolean isVendingMachineReservesEmpty()
    {

        for(ArrayList<DenominationItem> count : vendingMachines.get(currInd).getCurrentMoney().getDenominations().values())
        {
            if(count.size() != 0)
                return false;
        }
        return true;
    }

    public boolean isVendingMachineSlotEmpty() {
        
        return vendingMachines.get(currInd).getSlots().length == 0;
    }
    
    public boolean isSpecialVM() {
        return this.vendingMachines.get(currInd) instanceof VM_Special;
    }

    public void replenishReserves(String denom, int qty)
    {
        this.maintainer.replenishDenominations(denom, qty);
    }
    public void collectReserves(String denom, int qty)
    {
        this.maintainer.collectCashReserves(denom, qty);
    }
    public void addReservesToVM(String denom, int count) {
        this.factory.specifyInitialCashReserves(denom, count);
    }
    
    public void addReservesToVM(LinkedHashMap<String, Integer> setReservesInfo) {
       for(Map.Entry<String, Integer> item : setReservesInfo.entrySet())
        {
            itemOrder.add(item.getKey());
            addReservesToVM(item.getKey(), item.getValue());
    
        }
    }
    
    public void repriceItem(LinkedHashMap<String, Double> repriceItems) 
    {

        for(Map.Entry<String, Double> item : repriceItems.entrySet())
        {

            this.maintainer.repriceItems(item.getKey(), item.getValue());
    
        }   
       
    }
    
    public void repriceItem(String itemName, double itemPrice) 
    {
        this.maintainer.repriceItems(itemName, itemPrice);
    }
    
    public String addItemToVM(String itemName, int qty) 
    {
        return this.factory.specifyInitialStocks(itemName, qty);
    }
    
    public void addItemToVM(LinkedHashMap<String, Integer> itemInfo, ArrayList<String> order) {


        for(String item: order) { 
            addItemToVM(item, itemInfo.get(item));
        }
    }

    public String createNewItem(String name, int calories)
    {
        String msg;
        msg = this.maintainer.createCustomItem(name, calories);
        this.factory.addAsPossibleItem(name, calories);
  

        return msg;
    }
    
    public void restartModel() {
        this.factory.defaultItems();

    }
    
    public VM_Regular getVendingMachine() {
        return vendingMachines.get(currInd);
    }

    public int getCurrItemCap() {
        return currItemCap;
    }
    
    public int getCurrSlotCap() {
        return currSlotCap;
    }



    
    private VM_Factory factory;
    private ArrayList<VM_Item> soldItems;
    private ArrayList<VM_Regular> vendingMachines;
    private ArrayList<String> itemOrder;
    private VM_Regular previousItemStock;
    private VM_Regular currentItemStock;
    private SellingOperator seller;
    private Maintenance maintainer;
    private int currSlotCap;
    private int currItemCap;
    private int currItemSlot;
    private int currInd;
    
}

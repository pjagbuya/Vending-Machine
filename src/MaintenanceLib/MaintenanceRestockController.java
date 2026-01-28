package MaintenanceLib;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import Boxes.AlertBox;
import Boxes.ItemNameBox;
import DenomLib.DenomSetSection;
import DenomLib.SetDenomPaneView;
import ItemSelectLib.ItemSectionPane;
import ItemSelectLib.PresetItem;
import ItemSelectLib.SetItemPaneView;
import Models.VM_Slot;
import StartLib.AppController;
import StartLib.AppModel;
import StartLib.AppView;
import StartLib.CreateRegTopBarView;
import VMLib.VMachineModelPaneView;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;

public class MaintenanceRestockController {
    public MaintenanceRestockController(AppController appController, 
                                        SetItemPaneView setItemPaneView, 
                                        VMachineModelPaneView vMachineModelPaneView)
    {
        

        ItemNameBox itemNameBox = new ItemNameBox();


        this.itemAndStock = new LinkedHashMap<String, Integer>();
        // The collection of general controllers and scenes
        this.appModel = appController.getAppModel();
        this.appView = appController.getAppView();
        this.addedItemLabel = new ArrayList<Label>();

        this.setItemPaneView = setItemPaneView;
        this.vMachineModelPaneView = vMachineModelPaneView;
        this.itemAndStock = new LinkedHashMap<String, Integer>();
        this.repriceInfo = new LinkedHashMap<String, Double>();



        this.alertBox = new AlertBox();
        
        this.setItemPaneView.setActionEventCreateBtn(e->
        {
            itemNameBox.display("Name Setup", "Name of your item");

        });

        itemNameBox.setCalTxtFieldFilter(KeyEvent.KEY_TYPED, event->{
            if (!event.getCharacter().matches("\\d")) {  // "\\d" matches any digit, equivalent to [0-9]
                event.consume();  
            }
        });
        itemNameBox.addActionEventOkBtn(e->
        {
            String msg;
            String name;
            int cal;

            if(itemNameBox.getNameTextField().getText().isEmpty() || 
             itemNameBox.getCalorieTextField().getText().isEmpty()
            )
                alertBox.display("ERROR", "Please enter a name and calories or close the window if you don't want to create");
            else
            {
                name = itemNameBox.getNameTextField().getText();
                cal = Integer.parseInt(itemNameBox.getCalorieTextField().getText());
                msg = this.appModel.createNewItem(name, cal );       

                if(msg == null || msg.isEmpty())
                {
                    this.setItemPaneView.createNewItem(itemNameBox.getNameTextField().getText(), 
                                                       itemNameBox.getCalorieTextField().getText());
                    
                    this.appModel.createNewItem(name, cal);

                    setupSetItemSectionListeners();
                }
                else
                {
                    alertBox.display("ERROR", msg);
                }

                itemNameBox.getNameTextField().setText("");
                itemNameBox.getCalorieTextField().setText("");
                itemNameBox.getWindow().close();
                


            }
            

        });
        

    }
    public void setupSetItemSectionListeners()
    {
        DecimalFormat df = new DecimalFormat("0.00");
        VM_Slot[] slots = this.appModel.getVendingMachine().getSlots();
        ArrayList<String> presetItems;
        presetItems = new ArrayList<String>();
        this.itemSectionPanes = this.setItemPaneView.getItemSectionGridPanes();
        for(int i = 0; i < slots.length; i++)
        {
            if(slots[i] != null && slots[i].getItems() != null)
            {
                itemAndStock.put(slots[i].getSlotItemName(), slots[i].getSlotItemStock());
                repriceInfo.put(slots[i].getSlotItemName(), slots[i].getPrice());
            }
        }

        for(PresetItem presetItem : PresetItem.values())
        {
            presetItems.add(presetItem.getName());
        }
        
        for(int i = 0; i < this.itemSectionPanes.size(); i++)
        {
            
            TextField stockField;
            TextField priceField;
            ItemSectionPane itemSectionPane;
            Label itemNameLabel;
            String itemNameInLabel;
            Image image;
            int trackedIndex = i;

            AlertBox alertBox = new AlertBox();


            itemSectionPane = itemSectionPanes.get(i);
            stockField = itemSectionPane.getStockField();
            priceField = itemSectionPane.getPriceField();
            itemNameLabel = itemSectionPane.getItemNameLabel();
            itemNameInLabel = itemNameLabel.getText();
            image = itemSectionPane.getImage();


            if(presetItems.contains(itemNameInLabel))
            {
                
                if(repriceInfo.get(toTitleCase(toTitleCase(itemNameInLabel))) != null)
                {
                    stockField.setText("" + itemAndStock.get(toTitleCase(itemNameInLabel)));
                    priceField.setText("" + df.format(repriceInfo.get(toTitleCase(itemNameInLabel))));
                }
                    
            }
            else{
                
                if(repriceInfo.get(itemNameInLabel) != null)
                {
                    priceField.setText("" + df.format(repriceInfo.get(itemNameInLabel)));
                    stockField.setText("" + itemAndStock.get(itemNameInLabel));
                }
                    


            }



            itemSectionPane.setActionEventAddBtn(e->
            {
                String msg;
                double finalPrice = itemSectionPane.getFinalPrice();
                String itemNameString= normalizePresetText(itemNameLabel.getText());
                int maxCap = this.appModel.getCurrItemCap();

                if(priceField.getText().length()==0)
                {
                    priceField.setText(df.format(finalPrice));
                }

                if(stockField.getText().length()==0 )
                {
                    stockField.setText("1");
                    



                }
                else
                {
                    if(Integer.parseInt(stockField.getText())+1 <= maxCap)
                    {
                        stockField.setText(Integer.parseInt(stockField.getText())+1+"");


                    }
                    else
                    {
                        stockField.setText(maxCap + "");
                        alertBox.display("ERROR", "Your at full item capacity, your given item cap: " + maxCap);
                    }


                      
                }
                

            });


            itemSectionPane.setActionEventSubBtn( e->
            {
                int stock;
                double finalPrice = itemSectionPane.getFinalPrice();
                String itemNameString= normalizePresetText(itemNameLabel.getText());
                try
                {
                    stock = Integer.parseInt(stockField.getText());
                }
                catch(NumberFormatException err)
                {
                    stock = -1;
                }

                if(stockField.getText().length()>0 && stock > 0)
                {
                    stockField.setText(stock-1 +"");
 
                    
                    if(stock-1 == 0)
                    {
                        if(!priceField.getText().isEmpty())
                        {
                            itemSectionPane.setFinalPrice(finalPrice);

                        }
                        itemAndStock.put(itemNameString, stock-1);  
                        this.vMachineModelPaneView.removeItemToView(itemNameString);
                        this.vMachineModelPaneView.rearrangeItems();

                    }

                }


                

            });
        
            
            itemSectionPane.setPriceTxtFieldListener((observable, oldValue, newValue) -> {

                double doubleNum;
                double finalPrice = itemSectionPane.getFinalPrice();
                int maxCap = this.appModel.getCurrItemCap();
                String itemNameString= normalizePresetText(itemNameLabel.getText());


                if (newValue.matches("\\d*(\\.\\d*)?")) {

                    try{
                        doubleNum = Double.parseDouble(priceField.getText());
                    } 
                    catch(NumberFormatException e)
                    {
                        doubleNum = -1;
                    }

                    if(!oldValue.equalsIgnoreCase(newValue) && newValue.length() != 0)
                    {
                        itemSectionPane.setFinalPrice(Double.parseDouble(newValue));
                        repriceInfo.put(itemNameString, Double.parseDouble(newValue));  
                  

                    }
                    if(doubleNum > 0 && priceField.getText().length() != 0 && 
                        (stockField.getText().length() != 0) &&
                        (!priceField.getText().equalsIgnoreCase("0") &&
                        (!stockField.getText().equalsIgnoreCase("0") ))) 
                    {
                        repriceInfo.put(itemNameString, doubleNum);
                        if(Integer.parseInt(stockField.getText()) <= maxCap)
                        {

                            this.vMachineModelPaneView.addItemToView(itemNameString, 
                                                                     this.appModel.findSlotNumInVM(itemNameString));
                        }
                        else
                        {
                            stockField.setText(maxCap + "");
                            alertBox.display("ERROR", "Your at full item capacity, your given item cap: " + maxCap);
                        }
                        itemAndStock.put(itemNameString, Integer.parseInt(stockField.getText()));  
                  
 
                    }
                    else if((doubleNum == 0 || 
                            (stockField.getText().length() == 0) || 
                            stockField.getText().equalsIgnoreCase("0")))
                    {
                        this.vMachineModelPaneView.removeItemToView(itemNameString);
                        this.vMachineModelPaneView.rearrangeItems();
                        itemAndStock.put(itemNameString, Integer.parseInt(stockField.getText()));  
                  

                    }
                    
                }
                else
                {
                    priceField.setText("");
                }
                

            });

            itemSectionPane.setStockTxtFieldListener((observable, oldValue, newValue) -> {

                double doubleNum;
                double finalPrice = itemSectionPane.getFinalPrice();
                String itemNameString= normalizePresetText(itemNameLabel.getText());
                int maxCap = this.appModel.getCurrItemCap();
                if (newValue.matches("\\d*")) {
                    try{
                        doubleNum = Double.parseDouble(priceField.getText());
                    } 
                    catch(NumberFormatException e)
                    {
                        doubleNum = -1;
                    }
                    
    
                    if(doubleNum > 0 && priceField.getText().length() != 0 && 
                        (stockField.getText().length() != 0))
                    {

                            
                        if(Integer.parseInt(newValue) <= maxCap)
                        {

                            
                            this.vMachineModelPaneView.addItemToView(itemNameString, 
                                                                     this.appModel.findSlotNumInVM(itemNameString));

                        }
                        else
                        {
                            stockField.setText(maxCap + "");
                            alertBox.display("ERROR", "Your at full item capacity, your given item cap: " + maxCap);
                        }

                        itemAndStock.put(itemNameString, Integer.parseInt(stockField.getText()));  


                    }
                    else if((doubleNum <= 0 || 
                            (stockField.getText().length() == 0) ||
                            stockField.getText().equalsIgnoreCase("0")))
                    {

                        this.vMachineModelPaneView.removeItemToView(itemNameString);
                        this.vMachineModelPaneView.rearrangeItems();
                        itemAndStock.put(itemNameString, Integer.parseInt(stockField.getText()));  
                  

                    }
                    
                }


            });


            // Prevent other characters int the stock field
            itemSectionPane.addStockTxtFieldsEventFilter( KeyEvent.KEY_TYPED, event-> {
                if(!event.getCharacter().matches("\\d*"))
                {
                    event.consume();
                }
            });


        }

    }
    

    public void resetForm() 
    {

        
        this.setItemPaneView.resetStockTxtFields();
        this.vMachineModelPaneView.setUpVendMachView(null, null);
        this.vMachineModelPaneView.reset();
        itemAndStock.clear();
        repriceInfo.clear();


    }

    public LinkedHashMap<String, Integer> getItemAndStock() {
        return itemAndStock;
    }
    public LinkedHashMap<String, Double> getRepriceInfo() {
        return repriceInfo;
    }
    
    private String normalizePresetText(String itemNameInLabel)
    {
        String newStr;
        newStr = itemNameInLabel;
        for(PresetItem item : PresetItem.values())
        {
            if(itemNameInLabel.equalsIgnoreCase(item.getName()))
            {
                newStr= toTitleCase(itemNameInLabel);
                break;
            }
        }
        return newStr;
    }
    private String toTitleCase(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
    
        String[] words = input.split("\\s+");
        StringBuilder result = new StringBuilder();
    
        for (String word : words) {
            if (!word.isEmpty()) {
                String firstLetter = word.substring(0, 1).toUpperCase();
                String restOfWord = word.substring(1).toLowerCase();
                result.append(firstLetter).append(restOfWord).append(" ");
            }
        }
    
        return result.toString().trim();
    }

    private LinkedHashMap<String, Integer> itemAndStock;
    private LinkedHashMap<String, Double> repriceInfo;
    private ArrayList<ItemSectionPane> itemSectionPanes;
    private ArrayList<Label> addedItemLabel;   
    private DenomSetSection[] denomSetSections;
    private AlertBox alertBox;
    private AppView appView;
    private AppModel appModel;
    private SetItemPaneView setItemPaneView;
    private VMachineModelPaneView vMachineModelPaneView;
}   

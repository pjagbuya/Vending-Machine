package MaintenanceLib;

import java.util.LinkedHashMap;
import java.util.Map;

import Models.DenominationItem;
import Models.VM_Slot;
import Models.VM_StockedInfo;

import java.awt.List;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

import Boxes.AlertBox;
import Boxes.AlertBoxRep;
import Boxes.ConfirmBox;
import DenomLib.SetDenomPaneController;
import ItemSelectLib.CreateMenuController;
import ItemSelectLib.PresetItem;
import ItemSelectLib.SetItemPaneView;
import StartLib.AppController;
import StartLib.AppModel;
import VMLib.VMachineModelPaneView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
/**
 * This cclass sets the Maintenance controller which communicates with the selet view and its components
 *
 * @author Paul Josef P. Agbuya
 * @author Vince Kenneth D. Rojo
 */
public class MaintenanceController {
    public MaintenanceController(AppController appController, MaintSelectView maintSelectView)
    {
        ConfirmBox confirmBox = new ConfirmBox();

        this.maintSelectView = maintSelectView;
        this.appModel = appController.getAppModel();
        this.parentWin = appController.getPrimaryWindow();
        this.maintenanceReplenishCollectView = maintSelectView.getMaintenanceReplenishCollectView();
        this.setDenomPaneController = new SetDenomPaneController(this.maintenanceReplenishCollectView.getRightSetDenomPane(),
                                                               maintenanceReplenishCollectView, this.appModel);
        this.maintenanceOrderHisView = this.maintSelectView.getMaintenanceOrderHisView();
        this.maintenanceStockedInfoView = this.maintSelectView.getMaintenanceStockedInfoView();
        this.maintenanceReplaceView = this.maintSelectView.getMaintenanceReplaceView();
        this.vMachineModelPaneViewReplaceView = this.maintenanceReplaceView.getCenterVMachineModelPaneView();
        this.setItemPaneViewReplaceView = this.maintenanceReplaceView.getRightItemSelectPane();



        this.maintSelectView = maintSelectView;


        this.maintenanceRestockController = new MaintenanceRestockController(appController, setItemPaneViewReplaceView, 
                                                                        vMachineModelPaneViewReplaceView);


 

        this.setUpReplenishControl();


        maintSelectView.addActionStockedInfoBtn(e->
        {
            VM_StockedInfo stockedInfosPrev;
            VM_StockedInfo stockedInfosNow;
            int i;
            int diff;
            int size = this.appModel.getStockedInfos().size();
            
            if(this.appModel.getStockedInfos() != null)
            {
                size = this.appModel.getStockedInfos().size();
                if(size >= 2)
                {
                    
                    stockedInfosPrev = this.appModel.getStockedInfos(size-2);
                    stockedInfosNow = this.appModel.getStockedInfos(size-1);
                    for(i = 0; i<stockedInfosNow.getNames().size(); i++)
                    {
                        diff = (stockedInfosNow.getStocks().get(i)-stockedInfosPrev.getStocks().get(i));
                        this.maintenanceStockedInfoView.addInfo(stockedInfosNow.getNames().get(i), 
                                                                        ""+stockedInfosPrev.getStocks().get(i), 
                                                                        ""+diff, 
                                                                        ""+stockedInfosNow.getStocks().get(i), 
                                                                        ""+diff*stockedInfosPrev.getPrices().get(i));
                    
                    }

                }
            }
            
            this.maintSelectView.switchToStockedInfoMenu();
        });

        

        maintSelectView.addActionReplaceItemBtn(e->
        {
            ArrayList<String> presets = new ArrayList<>();
            LinkedHashMap<String, Integer> trackedCaloriesOfNew = appController.getCreateMenuController().getTrackedItemAndCalorie();

            this.slotsBeforeRep = this.appModel.getVendingMachine().getSlots();
            this.maintenanceRestockController.setupSetItemSectionListeners();
            

            this.maintenanceRestockController = new MaintenanceRestockController(appController, setItemPaneViewReplaceView, 
                                                                        vMachineModelPaneViewReplaceView);

            
            this.maintenanceReplaceView.getRightItemSelectPane().setUpItemsView(this.appModel.isSpecialVM());
            for(PresetItem presetItem : PresetItem.values())
            {
                presets.add(presetItem.getName());
            }

            for(int i = 0; i< this.slotsBeforeRep.length; i++)
            {

                
                if(this.slotsBeforeRep[i] != null && this.slotsBeforeRep[i].getSlotItemName() != null)
                {
                    if(!presets.contains(this.slotsBeforeRep[i].getSlotItemName().toUpperCase()))
                    {
                        this.setItemPaneViewReplaceView.createNewItem(this.slotsBeforeRep[i].getSlotItemName(), 
                                                                      ""+trackedCaloriesOfNew.get(this.slotsBeforeRep[i].getSlotItemName()));
                        this.maintenanceRestockController.setupSetItemSectionListeners();
                    }

                    this.vMachineModelPaneViewReplaceView.addItemToView(slotsBeforeRep[i].getSlotItemName(), i+1);
                    this.vMachineModelPaneViewReplaceView.validateLabels(slotsBeforeRep[i].getSlotItemName(), 
                                                                         slotsBeforeRep[i].getSlotItemStock());
                    
                    this.vMachineModelPaneViewReplaceView.setUpEmptyContainers();
                }


            }

            this.slotsAfterRep = this.slotsBeforeRep;



            this.maintSelectView.switchToReplaceMenu();
        }
        );

        this.maintSelectView.addActionOrderHisBtn(e->
        {
            this.maintenanceOrderHisView.addOrderInfo(this.appModel.getOrderList());

            this.maintSelectView.switchToOrderHistoryMenu();
        });

        this.maintSelectView.addActionStockedInfoBtn(e->
        {
            this.maintSelectView.switchToStockedInfoMenu();
        });

        for(int i = 0; i < 5; i++)
        {
            
            switch(i)
            {
                case 0:
                    handleCase0();
                    break;
                case 1:
                    handleCase1();
                    break;
                case 2:
                   handleCase2();
                    break;
                case 3:
                    handleCase3();
                    break;
            }

        }






    }
    /**
     * Method handles the what happens after existing restock menu
     */
    private void handleCase0()
    {
        this.maintSelectView.addActionTopBarExitBtn(0, e->{
            LinkedHashMap<String, Integer> denomInfo = this.maintSelectView.getMaintenanceReplenishCollectView().getDenomSummaryView().getDenominationCount();


            this.appModel.updateVendingRepriceRestock(this.maintenanceRestockController.getItemAndStock(), 
                                this.maintenanceRestockController.getRepriceInfo());
            this.maintSelectView.switchDefaultSelectMaintMenu();

            this.appModel.recordCurrentInventory();
          


            });
    }

    private void handleCase1() {
        this.maintSelectView.addActionTopBarExitBtn(1, e -> {
            this.appModel.recordCurrentInventory();
            this.maintSelectView.switchDefaultSelectMaintMenu();
        });
    }

    private void handleCase2() {
        this.maintSelectView.addActionTopBarExitBtn(2, e -> {
            this.maintSelectView.switchDefaultSelectMaintMenu();
        });
    }

    private void handleCase3() {
        this.maintSelectView.addActionTopBarExitBtn(3, e -> {
            this.maintSelectView.switchDefaultSelectMaintMenu();
        });
    }
    public void setUpReplenishControl()
    {
        maintSelectView.addActionReplenishCollectBtn(e->
        {
            
  
            LinkedHashMap<String, ArrayList<DenominationItem>> rawDenom;
            LinkedHashMap<String, Integer> denomCount;
            rawDenom = this.appModel.getCashReserves();
            denomCount = getDenomCountVersh(rawDenom);
            this.maintSelectView.switchToReplenishCollectDenomMenu();
            this.maintenanceReplenishCollectView.updateDenomSetSection(denomCount);
            this.maintenanceReplenishCollectView.getRightSetDenomPane().disableTextFields();

        });
        this.maintenanceReplenishCollectView.setCollectBtnAction(e->
        {
            DecimalFormat df = new DecimalFormat("0.00");
            AlertBox alertBox;
            String data;
            data = this.maintenanceReplenishCollectView.returnTotalCollect();
            alertBox =  new AlertBoxRep("CLAIMED", "You have collected Php " + data);
            
        });
    }
    public MaintenanceRestockController getMaintenanceRestockController() {
        return maintenanceRestockController;
    }
    public void resetForm()
    {
        this.setDenomPaneController.resetForm();
        this.maintenanceOrderHisView.reset();
        this.maintenanceRestockController.resetForm();
        this.maintSelectView.getMaintenanceReplenishCollectView().resetCountLabels();
    }
    private LinkedHashMap<String, Integer> getDenomCountVersh(LinkedHashMap<String, ArrayList<DenominationItem>> denomInfo)
    {
        LinkedHashMap<String, Integer> tempMap;
        tempMap = new LinkedHashMap<String, Integer>();
        for(Map.Entry<String, ArrayList<DenominationItem>> denom : denomInfo.entrySet())
        {
            tempMap.put(denom.getKey(), denom.getValue().size());

        }
        return tempMap;
    }
    private VM_Slot[] slotsBeforeRep;
    private VM_Slot[] slotsAfterRep;
    private MaintenanceRestockController maintenanceRestockController;
    private MaintenanceOrderHisView maintenanceOrderHisView;
    private MaintenanceStockedInfoView maintenanceStockedInfoView;
    private MaintenanceReplaceView maintenanceReplaceView;
    private SetItemPaneView setItemPaneViewReplaceView;
    private VMachineModelPaneView vMachineModelPaneViewReplaceView;
    private SetDenomPaneController setDenomPaneController;
    private MaintenanceReplenishCollectView maintenanceReplenishCollectView;
    private Stage parentWin;
    private AppModel appModel;
    private MaintSelectView maintSelectView;

}

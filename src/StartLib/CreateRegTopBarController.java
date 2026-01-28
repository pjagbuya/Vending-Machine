package StartLib;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import javax.swing.text.html.HTMLDocument.HTMLReader.PreAction;

import Boxes.AlertBox;
import Boxes.ConfirmBox;
import DenomLib.DenomSetSection;
import DenomLib.SetDenomPaneController;
import ItemSelectLib.ItemSectionPane;
import ItemSelectLib.PresetItem;
import ItemSelectLib.CreateMenuController;
import ItemSelectLib.SetItemPaneView;
import VMLib.VMachineModelPaneView;
import VMSell.VMSellingOpPaneView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
/**
 * This class controls what is going to be passed or reseted by topbar components of the CreateRegMenu
 *
 * @author Paul Josef P. Agbuya
 * @author Vince Kenneth D. Rojo
 */
public class CreateRegTopBarController {
    

    public CreateRegTopBarController(AppController appController,
                                     SetDenomPaneController setDenomPaneController,
                                     VMachineModelPaneView vMachineModelPaneView,
                                     CreateMenuController createMenuController,
                                     SetItemPaneView setItemPaneView)

    {

        ConfirmBox confirmBox = new ConfirmBox();
        AlertBox alertBox = new AlertBox();


        this.createRegTopBarView= appController.getRegMenuTopBar();
        this.appView = appController.getAppView();
        this.appModel = appController.getAppModel();
        this.setItemPaneView = setItemPaneView;
        this.setDenomPaneController = setDenomPaneController;
        this.createMenuController = createMenuController;
        this.vMachineModelPaneView = vMachineModelPaneView;

        this.createRegTopBarView.setStageWidthPropertyListener((observable, oldValue, newValue) ->
        {
            // Recalculate margin values based on new window width (newValue)
            double leftRightMargin = newValue.doubleValue() * 0.125; // Just an example
            double topBottomMargin = newValue.doubleValue() * 0.01; 

            // Update the margins
            HBox.setMargin(this.createRegTopBarView.getNameLabel(), new Insets(topBottomMargin, leftRightMargin*0.2, topBottomMargin, leftRightMargin*2.2));
            HBox.setMargin(this.createRegTopBarView.getNameTextField(), new Insets(topBottomMargin, leftRightMargin*2.2, topBottomMargin, leftRightMargin*0.01));
        });


        this.createRegTopBarView.setExitBtnListener(e->{
            boolean isExit;

            isExit = confirmBox.display("Exit Out Of Vending Machine Maker", "Do you want to exit this and back to main menu?");
            if(!isExit)
                e.consume();
            else
            {
                setDenomPaneController.resetForm();
                createMenuController.resetForm();
                this.createRegTopBarView.changeWindowScene(this.appView.getStartMenu());

            }

        });

        this.createRegTopBarView.setFinishBtnListener(event->
        {
            int stockValue;
            boolean isFinish;
            LinkedHashMap<String, Integer> itemsInfo;
            LinkedHashMap<String, Integer> denomInfo;
            LinkedHashMap<String, Double> repriceInfo;
            ArrayList<String> orderOfSlots;
            ArrayList<ItemSectionPane> itemSectionPanes;
            DenomSetSection[] denomSetSections;
            orderOfSlots = new ArrayList<String>();
            denomSetSections = appController.getSetDenomPaneView().getDenomSetSections();
            itemSectionPanes = setItemPaneView.getItemSectionGridPanes();
            repriceInfo = new LinkedHashMap<String, Double>();
            itemsInfo = new LinkedHashMap<String, Integer>();
            denomInfo = new LinkedHashMap<String, Integer>();
            

            
            


            for(DenomSetSection denom : denomSetSections)
            {
                if(!denom.getTextField().getText().isEmpty())
                {

                    denomInfo.put(denom.getMoneyNameLabel().getText(), 
                                Integer.parseInt(denom.getTextField().getText()));
                }


            }
            for(ItemSectionPane item : itemSectionPanes)
            {
                repriceInfo.put(item.getItemNameLabel().getText(),
                                item.getFinalPrice());
                itemsInfo.put(item.getItemNameLabel().getText(),
                              Integer.parseInt(item.getStockField().getText()));
            }
            for(Label label : vMachineModelPaneView.getItemNameLabels())
            {
                orderOfSlots.add(label.getText());
            }
            

            isFinish = this.appView.getCreateRegView().raiseConfirmBox("Proceed To Features", 
                                                                     "By finishing we will proceed to be testing to you the features of selling, Do you want to proceed?");
            if(!isFinish)
                event.consume();
            else
            { 
                if(itemsInfo.size() != 0)
                {


                    appModel.addItemToVM(itemsInfo, orderOfSlots);
                    appModel.addReservesToVM(denomInfo);
                    appModel.repriceItem(repriceInfo);
                    this.appModel.recordCurrentInventory();
                    this.appView.setVmSellingTopBarTitle(this.appModel.getVendingMachine().getName());
                    this.appView.getVmSellingOpPaneView().setMaxSlotVMView(appModel.getCurrSlotCap());
                    this.appView.getVmSellingOpPaneView().passVMDataToView(this.vMachineModelPaneView.getImageOrder(),
                                                                            orderOfSlots);
                    appView.changeToSellingScreen();

                    this.appView.getParentWin().setWidth(1200);
                    this.appView.getParentWin().setHeight(1000);
                    this.appView.getParentWin().centerOnScreen();


                }
                else
                {
                    alertBox.display("ERROR", "PLEASE FILL IN AT LEAST ONE ITEM FOR YOUR VENDING MACHINE");
                }



            }
            




        });


    }
    public void onFinishBtnClicked()
    {
        
    }
    public void resetForm()
    {
        ArrayList<ItemSectionPane> itemSectionPanes;

        itemSectionPanes = setItemPaneView.getItemSectionGridPanes();
        for (ItemSectionPane item : itemSectionPanes) {

            item.setItemPriceFieldText(PresetItem.getPriceByName(item.getItemNameLabel().getText()));
            item.getStockField().setText("0");
            vMachineModelPaneView.removeItemToView(item.getItemNameLabel().getText());
        }

        setDenomPaneController.resetForm();
        setItemPaneView.resetStockTxtFields();

    }
    private AppView appView;
    private AppModel appModel;
    private VMachineModelPaneView vMachineModelPaneView;
    private SetItemPaneView setItemPaneView;
    private SetDenomPaneController setDenomPaneController; 
    private CreateMenuController createMenuController;
    private CreateRegTopBarView createRegTopBarView;
    // private LinkedHashMap<String, Integer> itemsInfo;
    // private LinkedHashMap<String, Integer> denomInfo;
    private LinkedHashMap<String, Integer> repriceInfo;
}

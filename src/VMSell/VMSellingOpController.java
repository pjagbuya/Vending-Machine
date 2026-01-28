package VMSell;

import Boxes.AlertBox;
import Boxes.AlertBoxRep;
import Boxes.ConfirmBox;
import CustomSetup.CustomTopBarView;
import MaintenanceLib.MaintSelectView;
import MaintenanceLib.MaintenanceController;
import MaintenanceLib.MaintenanceTopBarView;
import NumPad.DenomNumPadView;
import NumPad.DenomNumPaneController;
import NumPad.NumPaneController;
import NumPad.NumPaneView;
import StartLib.AppController;
import StartLib.AppModel;
import VMLib.VMachineModelPaneView;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
/**
 * This class controller communicates with topbar view, app model, and items of which user wants to dispense
 *
 * @author Paul Josef P. Agbuya
 * @author Vince Kenneth D. Rojo
 */
public class VMSellingOpController 
{
    public VMSellingOpController(AppController appController,
                                 VMSellingTopBarView vmSellingTopBarView,
                                 VMSellingOpPaneView vmSellingOpPaneView,
                                 Scene targetExit,
                                 Scene targetMaint)
    {


        EventHandler<ActionEvent> cancelEvent;

        this.vmSellingTopBarView = vmSellingTopBarView;
        this.vmSellingOpPaneView = vmSellingOpPaneView;
        this.dispensedItemView = this.vmSellingOpPaneView.getDispensedItemView();
        this.numPaneView = vmSellingOpPaneView.getNumPaneView();
        this.denomNumPadView = this.vmSellingOpPaneView.getDenomNumPadView();
        this.vMachineModelPaneView = this.vmSellingOpPaneView.getvMachineModelPaneView();
        this.appModel = appController.getAppModel();
        
        
        this.denomNumPaneController = new DenomNumPaneController(appController,
                                                            this.denomNumPadView ,
                                                            this.dispensedItemView);
        this.numPaneController = new NumPaneController(appController,
                                                  this.numPaneView,
                                                  this.vMachineModelPaneView,
                                                  this.dispensedItemView);
        

        cancelEvent = event -> {
            this.appModel.discontinueTransaction();
            this.dispensedItemView.displayCurrentPayment();
            resetForm();
        };
        this.vmSellingTopBarView.setExitBtnListener(e->
        {
           
            resetForm();
            this.vmSellingTopBarView.changeWindowScene(targetExit);
            this.appModel.recordCurrentInventory();
         
        });


        this.dispensedItemView.setCancelBtnAction(cancelEvent);

        this.dispensedItemView.setProceedBtnAction(e->
        {
            AlertBox alertBox;
            String msg;
            String itemName;
            int chosenSlot = -1;
            int stock;
            msg = null;

            if(!this.numPaneView.getNumField().getText().isEmpty())
            {
                msg = this.appModel.proceedTransaction();
                chosenSlot = this.dispensedItemView.getSlotNumLabelOfSelected();
            }
            else
            {
                msg = "PLEASE ENTER AN ITEM FIRST";
            }
                

            if(msg == null && chosenSlot != -1)
            {
                stock = Integer.parseInt(this.appModel.findSlotStockInVM(chosenSlot));
                itemName = this.appModel.findSlotNameInVM(chosenSlot);
                this.dispensedItemView.performDispense();
                this.dispensedItemView.displayChange(this.appModel.getChangeAfterPayment(), 
                                                     this.appModel.getTotalChangeAfterPayment());
                this.vMachineModelPaneView.validateLabels(itemName, stock);

            }
            else if(msg != null)
            {
                alertBox = new AlertBoxRep("ALERT", msg);
                this.dispensedItemView.fireCancelBtn();
            
            }
            else
            {
                alertBox = new AlertBoxRep("ALERT", msg);
                this.dispensedItemView.fireCancelBtn();
            }
            this.denomNumPadView.getClrButton().fire();
            this.numPaneView.getClrButton().fire();                
            this.appModel.resetSellVar();

        });


        
    }
    public void setNumPaneView(VMachineModelPaneView vMachineModelPaneView)
    {
        this.numPaneController.setvMachineModelPaneView(vMachineModelPaneView);
    }
    public void resetForm() 
    {
        this.dispensedItemView.reset();
        this.denomNumPaneController.resetForm();
        this.numPaneController.resetForm();
    }





    private AppModel appModel;
    private NumPaneView numPaneView;
    private DenomNumPadView denomNumPadView;
    private NumPaneController numPaneController;
    private DenomNumPaneController denomNumPaneController;
    private DispensedItemView dispensedItemView;
    private VMSellingOpPaneView vmSellingOpPaneView;
    private VMSellingTopBarView vmSellingTopBarView;
    private VMachineModelPaneView vMachineModelPaneView;
    
}

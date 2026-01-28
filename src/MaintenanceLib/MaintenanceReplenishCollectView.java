package MaintenanceLib;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import Boxes.AlertBox;
import Buttons.MenuButton;
import DenomLib.DenomSummaryView;
import DenomLib.Denomination;
import DenomLib.SetDenomPaneView;
import ItemSelectLib.SetItemPaneView;
import Labels.SubLabel;
import VMLib.VMachineModelPaneView;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/**
 * This class shows replenish/collect menu UI of this program
 *
 * @author Paul Josef P. Agbuya
 * @author Vince Kenneth D. Rojo
 */
public class MaintenanceReplenishCollectView extends BorderPane 
{
    public MaintenanceReplenishCollectView(Stage parentWin)
    {
        GridPane mainGridPane = new GridPane();
   
        Label cashReserveLabel = new SubLabel("Cash Reserves: ", 24);
        Label cashCollectLabel = new SubLabel("Cash To Be Collected: Php", 24);
        this.editableLabel = new SubLabel("0.00", 24);
        
        collectButton = new MenuButton("Claim", 24);
        this.rightSetDenomPane = new SetDenomPaneView(parentWin);
        this.denomSummaryView = new DenomSummaryView();
        this.parentWin = parentWin;
        mainGridPane.setHgap(10);
        mainGridPane.setVgap(10);

        // Must extact labels from VM machine and then add them to screen of Vmachinemodelview
        //this.centerVMachineModelPaneView.addItemWithComp(getAccessibleHelp(), centerVMachineModelPaneView, null);
        mainGridPane.add(cashReserveLabel, 0, 0);
        mainGridPane.add(denomSummaryView, 0, 0, 1 , 4);
        mainGridPane.add(cashCollectLabel, 2, 2);
        mainGridPane.add(editableLabel, 3, 2);
        mainGridPane.add(this.collectButton, 3, 3);   

        this.alertBox = new AlertBox();
        this.setRight(this.rightSetDenomPane);
        this.setCenter(mainGridPane);
    }
    public void updateDenomSetSection(LinkedHashMap<String, Integer> denomCount)
    {
        for(Map.Entry<String, Integer> entry : denomCount.entrySet())
        {
            for(int i = 0; i < entry.getValue(); i++)
            {
                
                this.denomSummaryView.updateCountLabel(entry.getKey());
            }
        }

        this.rightSetDenomPane.updateView(denomCount);
    }
    public void updateCountLabel(int i) 
    {
        this.denomSummaryView.updateCountLabel(i);
    }
    public void updateCountLabel(String moneyName) 
    {
        this.denomSummaryView.updateCountLabel(moneyName);
    }
    public void updateCountLabel(Double moneyVal) 
    {
        this.denomSummaryView.updateCountLabel(moneyVal);
    }
    public void subCountLabel(int i) 
    {
        this.denomSummaryView.subCountLabel(i);
    }
    public void subCountLabel(String moneyName) 
    {   
        double oldNum;
        double newNum;
        newNum = Denomination.fromName(moneyName);
        newNum = Math.round(newNum*100.0)/100.0;
        oldNum = Double.parseDouble(this.editableLabel.getText());

        this.editableLabel.setText(""+(oldNum + newNum));
        this.denomSummaryView.subCountLabel(moneyName);
    }
    public void subCountLabel(Double moneyVal) 
    {
        
        this.denomSummaryView.subCountLabel(moneyVal);
    }   
    public void setCountLabel(String name, int count)
    {
        this.denomSummaryView.setCountLabel(name, count);
    }
    public LinkedHashMap<String, Integer> getDenominationCount()
    {
        return this.denomSummaryView.getDenominationCount();
    }
    public void setCollectBtnAction(EventHandler<ActionEvent> eventHandler)
    {
        collectButton.setOnAction(eventHandler);
    }
    public void resetCountLabels() 
    {
        returnTotalCollect();
        this.denomSummaryView.reset();
    }

    public String returnTotalCollect()
    {
        String data;
        data = new String(this.editableLabel.getText());

        this.editableLabel = new SubLabel("#0.00");
        return data;
    }
    public DenomSummaryView getDenomSummaryView() {
        return denomSummaryView;
    }
    public SetDenomPaneView getRightSetDenomPane() 
    {
        return rightSetDenomPane;
    }
    private Label editableLabel;
    private Stage parentWin;
    private AlertBox alertBox;
    private Button collectButton;

    private SetDenomPaneView rightSetDenomPane;
    private DenomSummaryView denomSummaryView;
}

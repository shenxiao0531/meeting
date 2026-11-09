package Meeting_Main;

import ScreenNavigator.ChangeNavi;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import login.LoginController;

import java.util.List;
import java.util.Random;

public class MainMenuController {
    @FXML private MenuButton show_msg;
    @FXML private Button confirm;
    @FXML private Button quick_meeting;
    @FXML private Button appoint_meeting;
    @FXML private CheckBox using_password;
    @FXML private Label gene_num;
    @FXML private TextField input_password;
    @FXML private Label password;
    @FXML private Label meeting_num;
    private String account;
    BooleanProperty verified = new SimpleBooleanProperty(false);
    public void setShow_msg(String account) {
        this.account = account;
        this.show_msg.setText("你好"+account);
    }
    @FXML private void initialize() {
        for(Node n:List.of(password,using_password,meeting_num,gene_num,input_password,confirm)) {
            n.visibleProperty().bind(verified);
            n.managedProperty().bind(verified);
        }
    }
    @FXML
    private void ChangeAccount(){
        Stage curr=(Stage) password.getScene().getWindow();
        curr.setScene(new ChangeNavi().switchpage("/org/example/meeting/login-view.fxml",null));
    }
    @FXML
    private void OnQuickMeetingButtonClicked(){
        verified.set(true);
        input_password.setEditable(false);
        using_password.setSelected(false);
        String gene="";
        Random rand=new Random();
        for(int i=0;i<6;i++){
            gene+=String.valueOf(rand.nextInt(10));
        }
        gene_num.setText(gene);
    }
    @FXML
    private void UsingPassword(){
        input_password.setEditable(using_password.isSelected());
    }
    @FXML
    private void OnConfirmButtonClicked(){
        if(using_password.isSelected()){
            String host_password = input_password.getText();
            RoomController roomController = new RoomController(host_password,account);
        }
    }



}

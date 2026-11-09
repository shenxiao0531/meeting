package Meeting_Main;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class RoomController {
    @FXML
    private Label account;
    private String host_account;
    private String meet_password;
    public RoomController(String meet_password,String account){
        this.meet_password = meet_password;
        this.host_account = account;
    }
    @FXML
    private void initialize(){
        account.setText(host_account);
    }
}

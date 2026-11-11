package Meeting_Main;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class ReminderController {
    @FXML
    private Button yes;
    @FXML
    private Button cancel;
    public Boolean together=false;
    public Boolean IsTogether(){return together;}
    @FXML
    private void OnCancelButtonClicked() {
        together=false;
        yes.getScene().getWindow().hide();
    }
    @FXML
    private void OnConfirmButtonClicked() {
        together=true;
        yes.getScene().getWindow().hide();
    }

}

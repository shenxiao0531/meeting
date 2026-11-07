package Error;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ErrorController {
    @FXML
    private Label error_message;
    public void setMessage(String message){
        error_message.setText(message);
    }
}

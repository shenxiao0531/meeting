package Meeting_Main;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import login.Notification;

import java.awt.*;
import java.util.logging.Logger;

public class ChoiceController {
    @FXML
    private TextField input_hour;
    @FXML
    private TextField input_min;
    private int choice;
    public double get_wait_time_min(){
        double [] min =new double[]{30,60,150,180,300,0.16};
        return min[choice];
    }
    @FXML
    private void OnTimeConfirmButtonClicked(){
        Logger logger=Logger.getLogger("Meeting_Main");
        logger.info("Get Time:"+this.get_wait_time_min());
        new Notification(this.get_wait_time_min()).Notify();
        this.input_hour.getScene().getWindow().hide();
    }
    @FXML
    private void min_30(){
        this.choice=0;
    }
    @FXML
    private void min_60(){
        this.choice=1;
    }
    @FXML
    private void min_150(){
        this.choice=2;
    }
    @FXML
    private void min_180(){
        this.choice=3;
    }
    @FXML
    private void min_300(){
        this.choice=4;
    }
    @FXML
    private void demonstrate(){
        this.choice=5;
    }





}

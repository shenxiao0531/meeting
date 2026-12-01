package Meeting_Main;

import Databases_Operation.StoreData;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TextField;
import login.Notification;

import java.awt.*;
import java.util.logging.Logger;

public class ChoiceController {
@FXML
private Button confirm;
@FXML
private MenuButton time_choose;
    private int choice;
    private String account;
    private String host_num;
    public void get_info(String account, String host_num) {
        this.account = account;
        this.host_num = host_num;
    }
    public double get_wait_time_min(){
        double [] min =new double[]{30,60,150,180,300,0.16};
        return min[choice];
    }
    @FXML
    private void OnTimeConfirmButtonClicked(){
        Logger logger=Logger.getLogger("Meeting_Main");
        logger.info("Get Time:"+this.get_wait_time_min());
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                new StoreData(null,null).store_reserved(account,(int)(get_wait_time_min()*60),host_num);
                new Notification(get_wait_time_min(),account).Notify();
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            logger.info("Time:"+this.get_wait_time_min()+"is waiting now");
            confirm.getScene().getWindow().hide();
        });
        task.setOnFailed(e -> {
            logger.warning("Time:"+this.get_wait_time_min()+"failed");
        });
        new Thread(task).start();
    }
    @FXML
    private void min_30(){
        this.choice=0;
        this.time_choose.setText("30m");
    }
    @FXML
    private void min_60(){
        this.choice=1;
        this.time_choose.setText("60m");
    }
    @FXML
    private void min_150(){
        this.choice=2;
        this.time_choose.setText("150m");
    }
    @FXML
    private void min_180(){
        this.choice=3;
        this.time_choose.setText("180m");
    }
    @FXML
    private void min_300(){
        this.choice=4;
        this.time_choose.setText("300m");
    }
    @FXML
    private void demonstrate(){
        this.choice=5;
        this.time_choose.setText("10s");
    }





}

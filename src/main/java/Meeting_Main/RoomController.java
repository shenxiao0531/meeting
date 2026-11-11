package Meeting_Main;

import ScreenNavigator.PopScreen;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RoomController {
    @FXML
    private Label account;
    private Timeline timeline;
    private Instant start;
    @FXML
    private Label meet_num;
    @FXML
    private Label show_time;
    private String host_account;
    private String meet_password;
    public Runnable runnable;
    public void getInfo(String meet_password,String account,String host_num){
        this.meet_password = meet_password;
        this.host_account = account;
        this.meet_num.setText(host_num);
    }
    @FXML
    private void initialize(){
        account.setText(host_account);
        start = Instant.now();
        runnable=null;
        timeline = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), event -> {
            updateElapsed();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
//         Platform.runLater(()->{
//                 Stage main=(Stage) show_time.getScene().getWindow();
//            main.setOnCloseRequest(event -> {
//                event.consume();
//                handleExit();
//            });
//        });
    }
    private void updateElapsed(){
        long elapsed = Duration.between(start, Instant.now()).getSeconds();
        long hours = elapsed/3600;
        long minutes = elapsed%3600/60;
        long seconds = elapsed%60;
        show_time.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }
    @FXML
    private void OnReturnButtonClicked(){
        if(runnable!=null) runnable.run();
    }
    public void setOnReturn(Runnable action){
        this.runnable=action;
    }
    private void handleExit(){
        Logger logger=Logger.getLogger("Meeting_Main");
        logger.info("Reminding host now");
        FXMLLoader loader=new FXMLLoader(getClass().getResource("/Error/reminder-view.fxml"));
        try{
            Parent root=loader.load();
            ReminderController controller=loader.getController();
            Stage stage=new Stage();
            stage.setScene(new Scene(root));
            stage.showAndWait();
            if(controller.IsTogether()) {
                timeline.stop();
                Platform.exit();
            }else stage.close();
        }catch(Exception e){
            logger.severe("Cannot load reminder page\n"+e.getMessage());
        }
    }





}

package Meeting_Main;

import Databases_Operation.SearchData;
import Databases_Operation.StoreData;
import ScreenNavigator.PopScreen;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;
import Databases_Operation.StoreData;

public class RoomController {
    @FXML
    private Label account;
    private Timeline timeline;
    private Instant start;
    @FXML
    private Label meet_num;
    @FXML
    private Label show_time;
    @FXML
    private ListView<String> members_list;
    public String role;
    private ObservableList<String> member= FXCollections.observableArrayList();
    private String host_account;
    private String meet_password;
    public Runnable runnable;
    public Runnable OnEndMeeting;
    public void getInfo(String meet_password,String account,String host_num){
        this.meet_password = meet_password;
        this.host_account = account;
        this.meet_num.setText(host_num);
    }
    public void setRole(String role) {this.role=role;}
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
        Task<Void> add_meeting=new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                StoreData sd=new StoreData(null,null);
                sd.Store_Meeting(meet_num.getText(),host_account,meet_password);
                return null;
            }
        };
        add_meeting.setOnSucceeded(event -> {Logger.getGlobal().log(Level.INFO,"Add meeting to store");});
        add_meeting.setOnFailed(event -> {Logger.getGlobal().log(Level.WARNING,"Failed to add meeting to store");});
        new Thread(add_meeting).start();
        member.add(host_account);
        members_list.setItems(member);
        Platform.runLater(()->{
                 Stage main=(Stage) show_time.getScene().getWindow();
            main.setOnCloseRequest(event -> {
                event.consume();
                handleExit();
            });
        });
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
    public void SetOnEndMeeting(Runnable action){
        this.OnEndMeeting=action;
    }
    public void handleExit(){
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
                SearchData sd = new SearchData();
                sd.offline(account.getText());
                Logger.getLogger("Meeting_Main").log(Level.INFO,"Meeting is offline");
                Platform.exit();
            }else stage.close();
        }catch(Exception e){
            logger.severe("Cannot load reminder page or is not offline\n"+e.getMessage());
        }
    }
    @FXML
    private void OnEndButtonClicked(){
        if(OnEndMeeting!=null)  OnEndMeeting.run();
    }




}

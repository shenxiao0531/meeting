package Meeting_Main;

import Databases_Operation.SearchData;
import Databases_Operation.StoreData;
import Mapper.MeetingRegistry;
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
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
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
    @FXML
    private Button onend;
    @FXML
    private TextField chat_input;
    @FXML
    private ScrollPane chat_field;
    @FXML
    private VBox chat_box;
    public String role;
    public MeetingRegistry.RoomSession roomSession;
    public final ObservableList<String> member= FXCollections.observableArrayList();
    private String host_account;
    private String meet_password;
    public Runnable runnable;
    public Runnable OnEndMeeting;
    public Runnable ExitMeeting;
    public void getInfo(String meet_password,String account,String host_num){
        Logger logger=Logger.getLogger("Meeting_Main");
        this.meet_password = meet_password;
        this.host_account = account;
        this.meet_num.setText(host_num);
        logger.info("Add host account to list:"+host_account);
        this.account.setText(host_account);
        if(role.equals("HOST")) {
            onend.setText("结束会议");
        }
        else {
            onend.setText("离开会议");
            onend.setOnAction(event -> {
                ExitMeeting.run();
                logger.info("ExitMeeting successfully");
            });
        }
    }
    public void start_Meeting(){
        String code=meet_num.getText();
        String host=host_account;
        String pwd=meet_password;
        Logger.getGlobal().info("startMeeting: code=" + code + ", host=" + host + ", pwd=" + pwd);
        Task<Void> add_meeting=new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                StoreData sd=new StoreData(null,null);
                sd.Store_Meeting(code,host,pwd);
                return null;
            }
        };
        add_meeting.setOnSucceeded(event -> {Logger.getGlobal().log(Level.INFO,"Add meeting to store");});
        add_meeting.setOnFailed(event -> {Logger.getGlobal().log(Level.WARNING,"Failed to add meeting to store");});
        new Thread(add_meeting).start();
    }
    private void appendMessage(String sender,String message){
        Label msg=new Label(sender+": "+message);
        msg.setWrapText(true);
        msg.setMaxWidth(Double.MAX_VALUE);
        chat_box.getChildren().add(msg);
    }
    public void setRole(String role) {this.role=role;}
    @FXML
    private void initialize(){
        start = Instant.now();
        runnable=null;
        timeline = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), event -> {
            updateElapsed();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        Platform.runLater(()->{
                 Stage main=(Stage) show_time.getScene().getWindow();
            main.setOnCloseRequest(event -> {
                event.consume();
                handleExit();
            });
        });
        chat_input.setPromptText("说点什么……");
        chat_box.heightProperty().addListener((observable, oldValue, newValue) -> {
            chat_field.setVvalue(1.0);
        });
    }
    private void updateElapsed(){
        long elapsed = Duration.between(start, Instant.now()).getSeconds();
        long hours = elapsed/3600;
        long minutes = elapsed%3600/60;
        long seconds = elapsed%60;
        show_time.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }
    public void bindSession(MeetingRegistry.RoomSession roomSession,String account){
            this.roomSession=roomSession;
            this.host_account=account;
            this.members_list.setItems(MeetingRegistry.getMember());
            flushMessage();
    }
    private void flushMessage(){
        Logger logger=Logger.getLogger("Meeting_Main");
        if(!MeetingRegistry.getChatHistory().isEmpty()) {
            logger.info("Find chat history");
            for (Map<String,String> msg :MeetingRegistry.getChatHistory()) {
                 appendMessage(msg.get("sender"),msg.get("message"));
            }
        }else {logger.info("Empty chat history"); return ;}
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
    public void SetOnExitMeeting(Runnable action){
        this.ExitMeeting=action;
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
    @FXML
    private void OnSendMessageClicked(){
        Logger logger=Logger.getLogger("Meeting_Main");
        chat_input.clear();
        chat_input.setEffect(null);
        chat_input.setOnKeyReleased(event -> {
            if(event.getCode() == KeyCode.ENTER){
                String input=chat_input.getText();
                MeetingRegistry.getChatHistory().add(Map.of("sender",this.account.getText(),"message",input));
                logger.info("Get a message"+input);
                appendMessage(this.account.getText(),input);
                chat_input.clear();
                chat_input.setPromptText("说点什么……");
            }
        });
    }



}

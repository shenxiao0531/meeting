package Meeting_Main;

import Mapper.MeetingRegistry;
import ScreenNavigator.ChangeNavi;
import ScreenNavigator.PopScreen;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import login.LoginController;

import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import Error.ErrorController;
import Databases_Operation.SearchData;
public class MainMenuController {
    @FXML
    private MenuButton show_msg;
    @FXML
    private Button confirm;
    @FXML
    private Button quick_meeting;
    @FXML
    private Button appoint_meeting;
    @FXML
    private CheckBox using_password;
    @FXML
    private Label gene_num;
    @FXML
    private TextField input_password;
    @FXML
    private Label password;
    @FXML
    private Label meeting_num;
    @FXML
    private Button turntoroom;
    @FXML
    private TextField input_password_attend;
    @FXML
    private Label passwordreminder;
    @FXML
    private Button confirm1;
    @FXML
    private Button confirm2;
    @FXML
    private TextField input_num;
    @FXML
    private Label numlabel;
    private String account;
    BooleanProperty verified = new SimpleBooleanProperty(false);
    BooleanProperty roomverified = new SimpleBooleanProperty(false);
    BooleanProperty attendingverified = new SimpleBooleanProperty(false);
    BooleanProperty usingpasswordverified = new SimpleBooleanProperty(false);
    private String host_num;
    private Stage menustage;
    private Stage roomstage;
    private Stage roomstage_attender;
    private RoomController roomController;

    public void setShow_msg(String account) {
        this.account = account;
        this.show_msg.setText("你好" + account);
        FindExistingRoom();
    }

    @FXML
    private void initialize() {
        for (Node n : List.of(password, using_password, meeting_num, gene_num, input_password, confirm)) {
            n.visibleProperty().bind(verified);
            n.managedProperty().bind(verified);
        }
        for(Node n1:List.of(input_num,numlabel,confirm1)) {
            n1.visibleProperty().bind(attendingverified);
            n1.managedProperty().bind(attendingverified);
        }
        for(Node n2:List.of(input_password_attend,passwordreminder,confirm2)) {
            n2.visibleProperty().bind(usingpasswordverified);
            n2.managedProperty().bind(usingpasswordverified);
        }
        turntoroom.visibleProperty().bind(roomverified);
        turntoroom.managedProperty().bind(roomverified);
        Platform.runLater(()->{
           menustage.setOnCloseRequest((event)->{
               if(menustage!=null)
                   roomController.handleExit();
           });
        });
    }

    @FXML
    private void ChangeAccount() {
        Stage curr = (Stage) password.getScene().getWindow();
        curr.setScene(new ChangeNavi().switchpage("/org/example/meeting/login-view.fxml", null));
    }

    @FXML
    private void OnQuickMeetingButtonClicked() {
        verified.set(true);
        attendingverified.set(false);
        input_password.setEditable(false);
        using_password.setSelected(false);
        String gene = "";
        Random rand = new Random();
        for (int i = 0; i < 6; i++) {
            gene += String.valueOf(rand.nextInt(10));
        }
        host_num = gene;
        gene_num.setText(gene);
    }

    @FXML
    private void UsingPassword() {
        input_password.setEditable(using_password.isSelected());
    }

    void FlipThrough(){
        if(roomstage!=null) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Error/Error-view.fxml"));
            try{
            Parent root = loader.load();
            ErrorController controller = loader.getController();
            controller.setMessage("你的上一个会议没有关闭");
            Stage err_stg = new PopScreen().PopScreen(menustage, root, "Error-003");
            err_stg.showAndWait();
            return;
        }catch (Exception e){
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, "Fatal Error", e);
            }
        }
        try {
            menustage =(Stage) password.getScene().getWindow();
            String host_password;
            host_password=using_password.isSelected() ? input_password.getText() : null;
            FXMLLoader Loader= new FXMLLoader(getClass().getResource("/Main/Room-view.fxml"));
            Parent root = Loader.load();
            roomController = Loader.getController();
            roomController.setRole("Host");
            roomController.getInfo(host_password,account,gene_num.getText());
            roomController.setOnReturn(this::TurnToMenu);
            roomController.SetOnEndMeeting(this::ShutToMenu);
            roomstage=new Stage();
            roomstage.setScene(new Scene(root));
            roomstage.show();
            menustage.hide();
            Logger.getLogger(MainMenuController.class.getName()).log(Level.INFO, "Room Created\n");
        }catch (Exception e){
            Logger.getLogger(MainMenuController.class.getName()).log(Level.SEVERE, "Cannot turn to room page\n", e);
        }
    }

    public void TurnToMenu(){
        roomverified.set(true);
        roomstage.hide();
        menustage.show();
    }
    public void ShutToMenu(){
        roomstage.close();
        roomstage=null;
        roomverified.set(false);
        SearchData sd = new SearchData();
        sd.offline(account);
        menustage.show();
    }
    @FXML
    private void OnConfirmButtonClicked() {
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        FlipThrough();
        new SearchData().SetRole(account,"HOST");
        MeetingRegistry.RoomSession roomSession=MeetingRegistry.register(gene_num.getText(),account,roomstage,menustage);
        MeetingRegistry.getMember().add(account);
        roomController.bindSession(roomSession,account);
        logger.info("Turn to Room");
    }
    @FXML
    private void OnConfirm1ButtonClicked() {
            Logger logger=Logger.getLogger(MainMenuController.class.getName());
            String search_num=input_num.getText();
            logger.info("Searching for "+search_num);
            Task<String> search_task=new Task<String>() {
                @Override
                protected String call() throws Exception {
                    SearchData sd = new SearchData();
                    return sd.searchMeeting(search_num);
                }
            };
            search_task.setOnSucceeded(e -> {
                switch(search_task.getValue()){
                    case("NotUsePassword")->{
                        usingpasswordverified.set(false);
                        logger.info("Not use password");
                        Get_room_page(search_num,null);
                    }
                    case("ErrorOccurred")->{}
                    default -> {
                        usingpasswordverified.set(true);
                        logger.info("Use password");
                        String getPassword=input_password_attend.getText();
                        confirm2.setOnAction(event ->{
                                if(getPassword.equals(search_task.getValue())){
                                   Get_room_page(search_num,getPassword);
                                }
                        });
                    }
                }
            });
            new Thread(search_task).start();
            search_task.setOnFailed(e -> {logger.severe("Unknown error occurred");});
        }
    private void FindExistingRoom(){
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        MeetingRegistry.RoomSession rs=MeetingRegistry.GetHostMeeting(account);
        if(rs==null){
            logger.info("Find no existing room");
            return;
        }
        logger.info("Find existing room");
        this.host_num=rs.host_num();
        this.roomstage=rs.roomstage();
        this.menustage=rs.menustage();
        roomverified.set(true);
    }
    private void Get_room_page(String search_num,String search_password) {
        MeetingRegistry.RoomSession rs = MeetingRegistry.GetMeeting(search_num);
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        try {
            menustage=(Stage) password.getScene().getWindow();
            FXMLLoader Loader = new FXMLLoader(getClass().getResource("/Main/Room-view.fxml"));
            Parent root=Loader.load();
            MeetingRegistry.getMember().add(account);
            RoomController roomController = Loader.getController();
            roomController.bindSession(rs,account);
            roomController.setRole("ATTENDEE");
            roomController.getInfo(search_password,account,search_num);
            roomController.SetOnExitMeeting(this::TurnToMenu);
            Stage attendeeStage=new Stage();
            attendeeStage.setScene(new Scene(root));
            attendeeStage.show();
            this.roomstage=attendeeStage;
            menustage.hide();
        }catch (Exception ex) {
            logger.severe(ex.getMessage());
        }
    }

    @FXML
    private void OnReturnToRoomButtonClicked() {
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        if(roomstage==null) {
            logger.severe("Exception:Button showed while room is not exist!");
            return;
        }
        roomstage.show();
        menustage.hide();
        }
     @FXML
    private void OnAttendButtonClicked() {
         Logger logger = Logger.getLogger(MainMenuController.class.getName());
         attendingverified.set(true);
         verified.set(false);
         if (roomstage != null || roomstage_attender != null) {
             logger.warning("You have a meeting is on host!");
             FXMLLoader loader = new FXMLLoader(getClass().getResource("/Error/Error-view.fxml"));
             try {
                 Parent root = loader.load();
                 ErrorController controller = loader.getController();
                 controller.setMessage("你正在主持一场会议或参加别的会议，无法参加会议！");
                 new PopScreen().PopScreen(menustage, root, "Error-004");
             } catch (Exception e) {
                 logger.severe("Cannot report error 004" + e.getMessage());
             }
             return;
         }
     }
     @FXML
    private void OnReserveMeetingButtonClicked(){
        menustage=(Stage) password.getScene().getWindow();
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Main/choice.fxml"));
        try {
            Parent root=loader.load();
            Stage choice_stage=new PopScreen().PopScreen(menustage, root, "选择");
            choice_stage.showAndWait();
        }catch (IOException e) {
            logger.severe(e.getMessage());
        }
     }


    }




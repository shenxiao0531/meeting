package Meeting_Main;

import ScreenNavigator.ChangeNavi;
import ScreenNavigator.PopScreen;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import login.LoginController;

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
    private String host_num;
    private Stage menustage;
    private Stage roomstage;
    private Stage roomstage_attender;
    private RoomController roomController;

    public void setShow_msg(String account) {
        this.account = account;
        this.show_msg.setText("你好" + account);
    }

    @FXML
    private void initialize() {
        for (Node n : List.of(password, using_password, meeting_num, gene_num, input_password, confirm)) {
            n.visibleProperty().bind(verified);
            n.managedProperty().bind(verified);
        }
        for(Node n1:List.of(input_password_attend,input_num,numlabel,passwordreminder,confirm1,confirm2)) {
            n1.visibleProperty().bind(attendingverified);
            n1.managedProperty().bind(attendingverified);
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
            roomController.getInfo(host_password,account,gene_num.getText());
            roomController.setOnReturn(this::TurnToMenu);
            roomController.SetOnEndMeeting(this::ShutToMenu);
            roomController.setRole("Host");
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
        logger.info("Turn to Room");
    }
    @FXML
    private void OnReturnToRoomButtonClicked() {
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        if(menustage==null) {
            logger.severe("Exception:Button showed while room is not exist!");
            return;
        }
        roomstage.show();
        menustage.hide();
        }
     @FXML
    private void OnAttendButtonClicked(){
        Logger logger=Logger.getLogger(MainMenuController.class.getName());
        attendingverified.set(true);
        RoomController attendController = new RoomController();
        attendController.setRole("Attendance");
        verified.set(false);
        if(roomstage!=null||roomstage_attender!=null) {
            logger.warning("You have a meeting is on host!");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Error/Error-view.fxml"));
            try{
                Parent root=loader.load();
                ErrorController controller =loader.getController();
                controller.setMessage("你正在主持一场会议或参加别的会议，无法参加会议！");
                new PopScreen().PopScreen(menustage, root, "Error-004");
            }catch (Exception e){
                logger.severe("Cannot report error 004"+e.getMessage());
            }
            return;
        }




     }




    }



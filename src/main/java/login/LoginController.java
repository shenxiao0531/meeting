package login;

import Databases_Operation.SearchData;
import Meeting_Main.MainMenuController;
import ScreenNavigator.ChangeNavi;
import ScreenNavigator.PopScreen;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import Error.ErrorController;

import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.logging.Logger;

public class LoginController {
    private final String package_name=this.getClass().getPackage().getName().replace(".", "/");
    private Scene signup_scene;
    @FXML
    private Button btn;
    @FXML
    private TextField account;
    @FXML
    private TextField password;
    @FXML
    private void OnSignInButtonClicked() {
        ChangeNavi cn = new ChangeNavi();
        signup_scene=cn.switchpage("/"+package_name+"/signin-view.fxml",signup_scene);
        Stage stage=(Stage) btn.getScene().getWindow();
        stage.setScene(signup_scene);
    }
    @FXML
    public void OnSiunupConnfirmedButtonClicked() {
        Logger logger =Logger.getLogger("LoginController");
        String account = this.account.getText();
        String password = this.password.getText();
        SearchData sd = new SearchData();
        Stage main=(Stage) btn.getScene().getWindow();
        Task<String> task =new Task<String>() {
            @Override
            protected String call() throws Exception {
                return sd.SearchAccount(account,password);
            }
        };
        task.setOnSucceeded(e -> {
            logger.info("can access to database");
            if(task.getValue().equals("FOUND")){
                logger.info("account found");
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Main/MainMenu-view.fxml"));
                try{
                    Parent root=loader.load();
                    MainMenuController maincontroller=loader.getController();
                    Task<Void> get_meeting_task = new Task<>() {
                        @Override
                        protected Void call() {
                            SearchData searchData=new SearchData();
                            SearchData.Reservation rs=searchData.getLeftSecond(account);
                            maincontroller.has_meeting=rs.time();
                            maincontroller.last_meeting=rs.start_time();
                            maincontroller.setShow_msg(account);
                            logger.info("Send has_meeting:"+rs.time());
                            logger.info("Send last_meeting:"+rs.start_time());
                            return null;
                        }
                    };
                    new Thread(get_meeting_task).start();
                    main.setScene(new Scene(root));
                }catch(Exception ex){
                    logger.severe("Canot load menu page\n"+ex.getMessage());
                }
            }else if(task.getValue().equals("NOTFOUND")){
                logger.info("account not found");
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Error/Error-view.fxml"));
                try{
                    Parent root=loader.load();
                    ErrorController errorController = loader.getController();
                    errorController.setMessage("account not found");
                    PopScreen popScreen=new PopScreen();
                    Stage err_stage=popScreen.PopScreen(main,root,"Error-001");
                    err_stage.showAndWait();
                }catch (Exception ex){
                    logger.severe("Cannot log error page\n"+ex.getMessage());
                }
            }
        });
        task.setOnFailed(e -> {logger.info("can not access to database");});
        new Thread(task).start();
    }
}

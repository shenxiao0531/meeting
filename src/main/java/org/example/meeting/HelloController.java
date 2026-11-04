package org.example.meeting;
import ScreenNavigator.ChangeNavi;
import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;
import login.LoginController;

import java.util.logging.Logger;

public class HelloController {
    private Scene login_scene;
    @FXML
    private Label hello_text;
    private final String package_name=this.getClass().getPackage().getName().replace(".", "/");
    @FXML
    private void onButtonClick() {
        hello_text.setText("欢迎使用茶话会议");
        Stage stage = (Stage) hello_text.getScene().getWindow();
        Logger logger = Logger.getLogger(LoginController.class.getName());
        logger.info(package_name);
        ChangeNavi changeNavi = new ChangeNavi();
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(event ->{
            this.login_scene=(changeNavi.switchpage("/"+package_name+"/login-view.fxml",this.login_scene));
            stage.setScene(this.login_scene);
        });
        pause.play();
    }
}

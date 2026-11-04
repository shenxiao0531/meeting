package login;

import ScreenNavigator.ChangeNavi;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.util.logging.Logger;

public class LoginController {
    private final String package_name=this.getClass().getPackage().getName().replace(".", "/");
    private Scene signup_scene;
    @FXML
    private Button btn;
    @FXML
    private void OnSignInButtonClicked() {
        Logger logger=Logger.getLogger("LoginController");
        ChangeNavi cn = new ChangeNavi();
        signup_scene=cn.switchpage("/"+package_name+"/signin-view.fxml",signup_scene);
        Stage stage=(Stage) btn.getScene().getWindow();
        Stage redirect_stage=stage;
        stage.setScene(signup_scene);
    }
}

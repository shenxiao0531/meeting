package login;

import Databases_Operation.SearchData;
import Databases_Operation.StoreData;
import ScreenNavigator.ChangeNavi;
import ScreenNavigator.PopScreen;
import javafx.animation.PauseTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import Error.ErrorController;
import java.util.List;
import java.util.logging.Logger;
import Databases_Operation.StoreData;

public class SignInController {
    private String verify_code;
    BooleanProperty verified = new SimpleBooleanProperty(false);
    @FXML
    private TextField email;
    @FXML
    private TextField confirm_code;
    @FXML
    private Text input_message;
    @FXML
    private TextField input_account;
    @FXML
    private TextField input_password;
    @FXML
    private Label account;
    @FXML
    private Label password;
    @FXML
    private Button confirmed1;
    @FXML
    private Label reminder;
    @FXML
    private void initialize(){
        for(Node n: List.of(account,password,input_account,input_password,confirmed1,reminder)){
            n.visibleProperty().bind(verified);
            n.managedProperty().bind(verified);
        }
    }
    @FXML
    private void OnVerifyButtonClicked(){
        Logger logger=Logger.getLogger(SignInController.class.getName());
        if(email.getText().isEmpty()){
            logger.warning("email is empty");
        }
        else{
            logger.info("email:"+email.getText());
            Task<String> task=new SendVerifyCode(email.getText()).task;
            task.setOnSucceeded(event -> {
                verify_code=task.getValue();
                logger.info("Get Verify Code:"+verify_code);
            });
            task.setOnFailed(event -> {logger.warning(task.getException().getMessage());});
            Thread thread=new Thread(task);
            thread.start();
        }
    }
    @FXML
    private void OnConfirmedButtonClicked(){
        Logger logger=Logger.getLogger(SignInController.class.getName());
        logger.info("confirmed_code:"+confirm_code.getText());
        String user_input=confirm_code.getText();
        logger.info("user_input:"+user_input);
        if(!user_input.equals(verify_code)){
            logger.warning("Wrong Confirm code");
            input_message.setText("验证码错误！");
        }else{
            logger.info("Confirmed!");
            input_message.setText("验证码正确！");
            PauseTransition pause = new PauseTransition(Duration.seconds(2));
            pause.setOnFinished(event -> {
                input_message.setVisible(false);
                input_message.setManaged(false);
                verified.set(true);
                account.setText("初始化账号：");
                password.setText("初始化密码：");
            });
            pause.play();
        }
    }
    @FXML
    private void OnConfirmed1ButtonClicked() {
        Logger logger = Logger.getLogger(SignInController.class.getName());
        String acc = input_account.getText();
        String pwd = input_password.getText();
        logger.info("account:" + acc + ",password:" + pwd);
        Stage mainstage = (Stage) confirmed1.getScene().getWindow();
        StoreData store = new StoreData(acc, pwd);
        if (store.JustAccount(acc).equals("ALREADY EXISTS")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Error/Error-view.fxml"));
                Parent root=loader.load();
                ErrorController controller = loader.getController();
                controller.setMessage("Account Already Exists");
                Stage err_stg=new PopScreen().PopScreen(mainstage,root,"Error-002");
                err_stg.showAndWait();
                return;
            }catch (Exception e){
                logger.warning("cannot show error page"+e.getMessage());
                return;
            }
        }
            Task<Void> store_task = new Task<Void>() {
                @Override
                protected Void call() throws Exception {
                    store.insertAccount();
                    return null;
                }
            };
            store_task.setOnSucceeded(event ->
            {
                logger.info("Insert succeeded");
                ChangeNavi cgn = new ChangeNavi();
                Stage stage = (Stage) input_account.getScene().getWindow();
                stage.setScene(cgn.switchpage("/org/example/meeting/login-view.fxml", null));
            });
            store_task.setOnFailed(event ->
                    {
                        logger.info("Insert failed");
                    }
            );
            new Thread(store_task).start();
        }
}

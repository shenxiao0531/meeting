package login;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.logging.Logger;

public class SignInController {
    private String verify_code;
    @FXML
    private TextField email;
    @FXML
    private TextField confirm_code;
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
        }else{
            logger.info("Confirmed!");
        }
    }
}

package ScreenNavigator;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.meeting.HelloController;

import java.util.logging.Logger;
public class ChangeNavi {
    public Scene switchpage(String source,Scene scene) {
        Logger logger = Logger.getLogger(HelloController.class.getName());
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(source));
        Parent root = null;
        try{
            root=fxmlLoader.load();
            scene = new Scene(root);
            logger.info("load login fxml successful!");
            return scene;
        }catch (Exception e1){
            logger.severe("cannot log fxml\n"+e1.getMessage());
            return null;
        }
    }
}

package ScreenNavigator;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

public class PopScreen {
    public Stage PopScreen(Stage mainstage, String resource, String title){
        Stage stage=new Stage();
        stage.setTitle(title);
        FXMLLoader loader = new FXMLLoader(getClass().getResource(resource));
        try{
            Parent root =loader.load();
            stage.initOwner(mainstage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            Logger.getLogger(getClass().getName()).log(Level.INFO,"Loading FXML Success");
            return stage;
        }catch(Exception e){
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, "exception caught in popscreen", e);
            return null;
        }
    }
    public Stage PopScreen(Stage mainstage, Parent root,String title){
        Stage stage=new Stage();
        stage.setTitle(title);
        Scene scene=new Scene(root);
        try{
            stage.initOwner(mainstage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            Logger.getLogger(getClass().getName()).log(Level.INFO,"Loading FXML Success");
            return stage;
        }catch(Exception e){
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, "exception caught in popscreen", e);
            return null;
        }
    }
}

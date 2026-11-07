package Databases_Operation;

import java.sql.*;
import java.util.logging.Logger;
import Error.ErrorController;
import ScreenNavigator.PopScreen;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class SearchData {
    private final String url="jdbc:mysql://localhost:3306/MEETING";
    private final String user="root";
    private final String password="053107";
    public String SearchAccount(String account,String password){
        Logger logger =Logger.getGlobal();
        try{
            Connection con = DriverManager.getConnection(url,user,this.password);
            String sql="SELECT 1 FROM MEMBER WHERE ACCOUNT=? AND PASSWORD=?";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setString(1,account);
            pst.setString(2,password);
            ResultSet rs=pst.executeQuery();
            if(rs.next())
                return "FOUND";
            return "NOTFOUND";
        }catch(SQLException ex){
            logger.severe("cannot connect to database:"+ex.getMessage());
            return "ERROR OCCURED";
        }
    }

}

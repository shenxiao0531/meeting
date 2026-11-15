package Databases_Operation;

import java.security.PublicKey;
import java.sql.*;
import java.util.logging.Level;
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
            String sql="UPDATE MEMBER SET ISLOGIN=?   WHERE ACCOUNT=? AND PASSWORD=?";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setBoolean(1,true);
            pst.setString(2,account);
            pst.setString(3,password);
            int affected_rows=pst.executeUpdate();
            return affected_rows>0? "FOUND":"NOTFOUND";
        }catch(SQLException ex){
            logger.severe("cannot connect to database:"+ex.getMessage());
            return "ERROR OCCURED";
        }
    }
    public void resetLogin(){
        try{
            Logger logger =Logger.getLogger("LoginController");
            Connection con =DriverManager.getConnection(url,user,this.password);
            String sql="UPDATE MEMBER SET ISLOGIN=0 WHERE ISLOGIN=1 OR INMEETING=1";
            String sql1="TRUNCATE TABLE ROOM";
            con.prepareStatement(sql).executeUpdate();
            con.prepareStatement(sql1).executeUpdate();
            logger.info("Reset Success");
        }catch(SQLException ex){
            Logger.getGlobal().log(Level.SEVERE,"Cannot reset\n"+ex.getMessage(),ex);
        }
    }
    public void SetIsHost(String account){
        try{
            Logger logger =Logger.getLogger("LoginController");
            Connection con=DriverManager.getConnection(url,user,this.password);
            String sql="UPDATE MEMBER SET ISHOST=? WHERE ACCOUNT=?";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setBoolean(1,true);
            pst.setString(2,account);
            pst.executeUpdate();
        }catch(SQLException ex){
            Logger.getGlobal().log(Level.SEVERE,"Cannot update ishost\n"+ex.getMessage(),ex);
        }
    }
    public void offline(String account){
        try {
            Logger logger = Logger.getLogger("LoginController");
            Connection con = DriverManager.getConnection(url, user, this.password);
            String sql = "DELETE FROM ROOM WHERE HOSTNAME=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1,account);
            pst.executeUpdate();
        }catch(SQLException ex){
            Logger.getGlobal().log(Level.SEVERE,"Cannot update offline\n"+ex.getMessage(),ex);
        }
    }
    public String searchMeeting(String host_num){
        try {
            Logger logger = Logger.getLogger("LoginController");
            Connection con = DriverManager.getConnection(url, user, this.password);
            String sql = "SELECT 1 FROM ROOM WHERE HOSTNUM=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1,host_num);
            int affected_rows=pst.executeUpdate();
            return affected_rows>0? "FOUND":"NOTFOUND";
        }catch(SQLException ex){
            Logger.getGlobal().log(Level.SEVERE,"Cannot update offline\n"+ex.getMessage(),ex);
            return "ERROR OCCURED";
        }
    }
}

package Databases_Operation;

import java.security.PublicKey;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import Error.ErrorController;
import ScreenNavigator.PopScreen;
import com.mysql.cj.protocol.Resultset;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class SearchData {
    private final String url="jdbc:mysql://localhost:3306/MEETING";
    private final String user="root";
    private final String password="053107";
    public record Reservation(int time,LocalDateTime start_time){}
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
            String sql="UPDATE MEMBER SET ISLOGIN=0 , INMEETING=0 WHERE ISLOGIN=1 OR INMEETING=1";
            String sql1="DELETE FROM rmem";
            String sql2="DELETE FROM room";
            con.prepareStatement(sql).executeUpdate();
            con.prepareStatement(sql1).executeUpdate();
            con.prepareStatement(sql2).executeUpdate();
            logger.info("Reset Success");
        }catch(SQLException ex){
            Logger.getGlobal().log(Level.SEVERE,"Cannot reset\n"+ex.getMessage(),ex);
        }
    }
    public void SetRole(String account,String role){
        try{
            Logger logger = Logger.getLogger("LoginController");
            Connection con = DriverManager.getConnection(url, user, this.password);
            String sql = "UPDATE MEMBER SET ISHOST=? AND INMEETING=? WHERE ACCOUNT=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setBoolean(1, role.equals("HOST"));
            pst.setBoolean(2,true);
            pst.setString(3,account);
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
            String sql = "SELECT PASSWORD FROM room WHERE HOSTNUM=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1,host_num);
            ResultSet rs = pst.executeQuery();
            if(rs.next()) {
                if (rs.getString("PASSWORD") != null)
                    return rs.getString("PASSWORD");
                else
                    return "NotUsePassword";
            }else{
                return "NotFound";
            }
        }catch(SQLException ex){
            Logger.getGlobal().log(Level.SEVERE,"Cannot update offline\n"+ex.getMessage(),ex);
            return "ERROR OCCURED";
        }
    }
    public Reservation  getLeftSecond(String account){
        Logger logger = Logger.getLogger("SearchData");
        logger.info("Get Left_Sec called");
        Reservation times=null;
        try {
            Connection con = DriverManager.getConnection(url, user, this.password);
            String sql = "SELECT LEFT_SEC,START FROM reserve WHERE ACCOUNT=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1,account);
            ResultSet rs = pst.executeQuery();
            if(rs.next())
                times = new Reservation(rs.getInt("LEFT_SEC"),rs.getTimestamp("START").toLocalDateTime());
            else
                times =new Reservation(-1,null);
            logger.info(times.time+"s\n"+times.start_time);
            pst.close();
            return times;
        }catch(SQLException ex){
            logger.severe("Cannot connect to database:"+ex.getMessage());
            return null;
        }
    }




}

package Databases_Operation;

import javax.swing.plaf.synth.SynthRadioButtonMenuItemUI;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StoreData {
    private final String url="jdbc:mysql://localhost:3306/MEETING";
    private final String user="root";
    private final String password="053107";
    private String account;
    private String password1;
    public StoreData(String account, String password) {
        this.account = account;
        this.password1 = password;
    }
    public void insertAccount(){
        Logger logger =Logger.getGlobal();
        try{
            Connection con= DriverManager.getConnection(url,user,password);
           String sql="INSERT INTO MEMBER(ACCOUNT,PASSWORD,ISHOST,INMEETING,ISLOGIN) VALUES(?,?,?,?,?)";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setString(1,this.account);
            pst.setString(2,this.password1);
            pst.setBoolean(3,false);
            pst.setBoolean(4,false);
            pst.setBoolean(5,false);
            pst.executeUpdate();
            logger.info("Inserted data into MEMBER");
        }catch(SQLException ex){
            logger.severe("cannot connect to database:"+ex.getMessage());
        }
    }
    public String JustAccount(String account){
        Logger logger =Logger.getGlobal();
        try{
            Connection con = DriverManager.getConnection(url,user,this.password);
            String sql="SELECT 1 FROM MEMBER WHERE ACCOUNT=? ";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setString(1,account);
            ResultSet rs=pst.executeQuery();
            if(rs.next())
                return "ALREADY EXISTS";
            return "NOT EXISTS";
        }catch(SQLException ex){
            logger.severe("cannot connect to database:"+ex.getMessage());
            return "ERROR OCCURED";
        }
    }
    public void Store_Meeting(String host_num,String host_account,String host_password){
        Logger logger =Logger.getGlobal();
        try{
            Connection con =DriverManager.getConnection(url,user,this.password);
            String sql="INSERT INTO ROOM(HOSTNUM,HOSTNAME,PASSWORD) VALUES(?,?,?)";
            String sql1="INSERT INTO RMEM(HOSTNUM,ACCOUNT,ROLE) VALUES(?,?,?)";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setString(1,host_num);
            pst.setString(2,host_account);
            pst.setString(3,host_password);
            pst.executeUpdate();
            PreparedStatement pst1=con.prepareStatement(sql1);
            pst1.setString(1,host_num);
            pst1.setString(2,host_account);
            pst1.setString(3,"HOST");
            pst1.executeUpdate();
        }catch(SQLException ex){
            logger.severe("cannot connect to database:"+ex.getMessage());
        }



    }
    public void store_reserved(String account,int second,String host_num){
        Logger logger =Logger.getGlobal();
        try {
            Connection con = DriverManager.getConnection(url, user, password);
            String sql="INSERT INTO reserve(ACCOUNT,LEFT_SEC,HOSTNUM,START) VALUES(?,?,?,NOW())";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setString(1,account);
            pst.setInt(2,second);
            pst.setString(3,host_num);
            pst.executeUpdate();
        }catch(SQLException ex){
            logger.severe("Cannot connect to database:"+ex.getMessage());
        }

    }


}

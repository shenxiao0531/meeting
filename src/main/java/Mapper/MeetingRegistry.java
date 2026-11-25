package Mapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public final class MeetingRegistry {
    public   record RoomSession(String host_num, String host_account, Stage roomstage,
                                Stage menustage) {}
    public  static   ObservableList<String> member= FXCollections.observableArrayList();
    public  static  ObservableList<Map<String,String>> chat_history= FXCollections.observableArrayList();
    public  static   Map<String, RoomSession> rooms = new ConcurrentHashMap<>();
    public  static   RoomSession  GetMeeting(String host_num){return rooms.get(host_num);}
    public  static   RoomSession  GetHostMeeting(String host_account){
        return rooms.values().stream().filter(s -> s.host_account.equals(host_account)).findFirst().orElse(null);
    }
    public static RoomSession register(String host_num, String host_account, Stage roomstage,Stage menustage){
        RoomSession roomSession=new RoomSession(host_num,host_account,roomstage,menustage);
        rooms.put(host_num,roomSession);
        return roomSession;
    }
    public static ObservableList<String> getMember() {
            return member;
    }
    public static ObservableList<Map<String,String>> getChatHistory() {return  chat_history;}
}

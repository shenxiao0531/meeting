module org.example.meeting {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.mail;
    requires java.logging;
    requires java.sql;
    requires java.desktop;
    requires mysql.connector.j;
    opens org.example.meeting to javafx.fxml;
    opens login to javafx.fxml;
    opens Error to javafx.fxml;
    opens Mapper to javafx.fxml;
    opens Meeting_Main to javafx.fxml;
    exports org.example.meeting;
}

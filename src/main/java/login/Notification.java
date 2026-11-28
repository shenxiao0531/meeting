package login;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.logging.Logger;

public class Notification {
    private double minute;
    Logger logger = Logger.getLogger(Notification.class.getName());

    public Notification(double minute) {
        this.minute = minute;
    }

    Path ps_path = Paths.get("scripts/reminder.ps1").toAbsolutePath();

    public void Notify() {
        logger.info("Time is: "+minute);
        String[] command = {
                "powershell.exe",
                "-NoProfile",
                "-NonInteractive",
                "-ExecutionPolicy", "Bypass",
                "-File", ps_path.toString(),
                String.valueOf(minute)
        };
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            logger.info("Process finished with exit code: " + exitCode);
        } catch (Exception e) {
            logger.severe("Cannot run ps1"+e.getMessage());
        }
    }
}

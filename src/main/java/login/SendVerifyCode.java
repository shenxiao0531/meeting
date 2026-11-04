package login;
import java.util.*;
import java.util.logging.Logger;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import jakarta.activation.*;
import javafx.concurrent.Task;

public class SendVerifyCode {
    public String email_address;
    public String auth = "jyrtxmzjervybbje";
    private String verify_code;
    public String from = "exxs_0107@qq.com";
    public String to ;
    private  Logger logger = Logger.getLogger(LoginController.class.getName());

    public SendVerifyCode(String email_address) {
        this.email_address = email_address;
        this.to=email_address;
    }

    public String GenerateVerifyCode() {
        String code = "";
        Random rand = new Random();
        for (int i = 0; i < 6; i++) {
            code += rand.nextInt(10);
        }
        return code;
    }
      public  Task<String> task = new Task<String>() {
            @Override
            protected String call() throws Exception {
                Properties props = new Properties();
                props.put("mail.smtp.host", "smtp.qq.com");
                props.put("mail.smtp.port", "465");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.ssl.enable", "true");
                Session session = Session.getDefaultInstance(props, new Authenticator() {
                    public PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(from, auth);
                    }
                });
                try {
                    MimeMessage message = new MimeMessage(session);
                    message.setFrom(new InternetAddress(from));
                    message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
                    message.setSubject("您收到一封茶话会议的邮件");
                    verify_code = GenerateVerifyCode();
                    message.setText("您的验证码:" + verify_code);
                    Transport.send(message);
                    return verify_code;
                } catch (Exception e) {
                    logger.severe("Cannot send email");
                    return null;
                }
            }
        };
}

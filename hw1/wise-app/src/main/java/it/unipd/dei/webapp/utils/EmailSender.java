package it.unipd.dei.webapp.utils;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.util.Properties;


public class EmailSender {

    public static void sendEmail(String to, String subject, String content) throws Exception {

        final String from = "filippotiberio.recap@gmail.com";
        final String password = "qczn tktg gupj yncz"; // NOT your real password

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(content);

        Transport.send(message);

        //TODO: add a logger
    }
}

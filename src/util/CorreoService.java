
package util;


import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import javax.swing.JOptionPane;

public class CorreoService {
    private static final String REMITENTE = "rebattaeeeww@gmail.com";
    private static final String CLAVE = "dobp clyy kygq korp";

    public static void enviarCodigo(String destinatario, String codigo) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(REMITENTE, CLAVE);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(REMITENTE));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject("Código de recuperación");
            message.setText("Tu código de verificación es: " + codigo);
            Transport.send(message);
        } catch (MessagingException e) {
            JOptionPane.showMessageDialog(null, "Error al enviar correo: " + e.getMessage());
        }
    }
}
 
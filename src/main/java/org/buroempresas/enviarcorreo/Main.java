package org.buroempresas.enviarcorreo;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import org.buroempresas.enviarcorreo.util.Util;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final String CURRENT_DIR = System.getProperty("user.dir");

    private static final String HOST = "mail.smtp.host";
    private static final String PORT = "mail.smtp.port";
    private static final String AUTH = "mail.smtp.auth";
    private static final String STARTTLS = "mail.smtp.starttls.enable";
    private static final String SSL = "mail.smtp.ssl.enable";

    public static void main(String[] args) {
        configureLogger();
        if (args.length < 6) {
            showUsageInstructions();
            return;
        }

        try {
            processEmail(args);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, e, () -> "❌ Error general: " + e.getMessage());
        }
    }

    private static void configureLogger() {
        try (InputStream inputStream = Main.class.getClassLoader().getResourceAsStream("logging.properties")) {
            LogManager.getLogManager().readConfiguration(inputStream);
        } catch (IOException | SecurityException e) {
            LOGGER.log(Level.WARNING, "⚠ No se pudo cargar logging.properties: {0}", e.getMessage());
        }
        LOGGER.setLevel(Level.FINE);
    }

    private static void processEmail(String[] args) throws Exception {
        String sender = args[0];
        String password = "zmkj cwxp mdkg xiai";
        String recipient = args[1];
        String subject = args[2];
        String messageFilePath = args[3];
        String attachedFilePath = args[4];
        int supplierOption = Integer.parseInt(args[5]);

        Properties props = buildMailProperties(supplierOption, args);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sender, password);
            }
        });

        sendEmail(session, sender, recipient, subject, messageFilePath, attachedFilePath);
    }

    private static Properties buildMailProperties(int supplierOption, String[] args) {
        Properties props = new Properties();
        props.put(AUTH, "true");

        switch (supplierOption) {
            case 1:
                setGmailProps(props);
                break;
            case 2:
                setOutlookProps(props);
                break;
            case 3:
                setCustomProps(props, args);
                break;
            default:
                LOGGER.severe("❌ Opción de proveedor no válida.");
                throw new IllegalArgumentException("Proveedor inválido");
        }
        return props;
    }

    private static void setGmailProps(Properties props) {
        props.put(HOST, "smtp.gmail.com");
        props.put(PORT, "587");
        props.put(STARTTLS, "true");
    }

    private static void setOutlookProps(Properties props) {
        props.put(HOST, "smtp.office365.com");
        props.put(PORT, "587");
        props.put(STARTTLS, "true");
    }

    private static void setCustomProps(Properties props, String[] args) {
        if (args.length < 10) {
            LOGGER.warning("⚠ Faltan campos para configuración personalizada.");
            showCustomProviderHelp();
            throw new IllegalArgumentException("Argumentos insuficientes para proveedor personalizado");
        }

        String host = args[7];
        String port = args[8];
        boolean useSSL = Boolean.parseBoolean(args[9]);

        props.put(HOST, host);
        props.put(PORT, port);
        if (useSSL) {
            props.put(SSL, "true");
        } else {
            props.put(STARTTLS, "true");
        }
    }

    private static void sendEmail(Session session, String sender, String recipient, String subject,
                                  String messageFilePath, String attachedFilePath) throws Exception {

        String bodyMail = Util.readFile(CURRENT_DIR, messageFilePath);

        // Parte del texto
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(bodyMail);

        // Parte del archivo adjunto
        MimeBodyPart attachmentPart = new MimeBodyPart();
        File file = new File(CURRENT_DIR + "\\" + attachedFilePath);
        DataSource source = new FileDataSource(file);
        attachmentPart.setDataHandler(new DataHandler(source));
        attachmentPart.setFileName(file.getName());

        // Crear el contenedor multiparte
        MimeMultipart content = new MimeMultipart();
        content.addBodyPart(textPart);
        content.addBodyPart(attachmentPart);

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        message.setSubject(subject);
        message.setContent(content);

        Transport.send(message);
        LOGGER.log(Level.INFO, "✅ Correo enviado correctamente a {0}", recipient);
    }

    private static void showUsageInstructions() {
        LOGGER.info(() -> String.join("\n",
                "Información necesaria:",
                "1.- Correo remitente",
                "2.- Contraseña",
                "3.- Correo destinatario",
                "4.- Asunto",
                "5.- Archivo que contiene el mensaje",
                "6.- Archivo adjunto",
                "7.- Proveedor (1=Gmail, 2=Outlook, 3=Personalizado)",
                "Si seleccionas 3, agrega:",
                "8.- Host SMTP",
                "9.- Puerto SMTP",
                "10.- ¿Usa SSL? (true/false)"
        ));
    }

    private static void showCustomProviderHelp() {
        LOGGER.info(() -> String.join("\n",
                "Campos necesarios para servidor personalizado:",
                "8.- Host SMTP (ej: mail.tu-dominio.com)",
                "9.- Puerto SMTP (465 o 587)",
                "10.- Usa SSL (true/false)"
        ));
    }
}
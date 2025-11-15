package org.buroempresas.sendmail.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

public class EmailServiceImpl implements EmailService {
    private static final String CURRENT_DIR = System.getProperty("user.dir");
    private static final String HOST = "mail.smtp.host";
    private static final String PORT = "mail.smtp.port";
    private static final String AUTH = "mail.smtp.auth";
    private static final String STARTTLS = "mail.smtp.starttls.enable";
    private static final String SSL = "mail.smtp.ssl.enable";
    Logger logger;

    public EmailServiceImpl(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void processEmail(Properties applicationProperties)
            throws MessagingException, IOException {
        if ((applicationProperties.containsKey("org.buroempresas.sender") &&
                        !applicationProperties.getProperty("org.buroempresas.sender").isEmpty()) &&
                ((applicationProperties.containsKey("org.buroempresas.recipient")) &&
                        !applicationProperties.getProperty("org.buroempresas.recipient").isEmpty()) &&
                (applicationProperties.containsKey("org.buroempresas.subject") &&
                        !applicationProperties.getProperty("org.buroempresas.subject").isEmpty()) &&
                (applicationProperties.containsKey("org.buroempresas.messageFilePath") &&
                        !applicationProperties.getProperty("org.buroempresas.messageFilePath").isEmpty()) &&
                (applicationProperties.containsKey("org.buroempresas.supplierOption") &&
                        !applicationProperties.getProperty("org.buroempresas.supplierOption").isEmpty())) {

            String sender = applicationProperties.getProperty("org.buroempresas.sender");
            String password = applicationProperties.getProperty("org.buroempresas.password");
            String recipient = applicationProperties.getProperty("org.buroempresas.recipient");
            String subject = applicationProperties.getProperty("org.buroempresas.subject");
            String messageFilePath = applicationProperties.getProperty("org.buroempresas.messageFilePath");
            int supplierOption = Integer.parseInt(applicationProperties.getProperty("org.buroempresas.supplierOption"));

            String recipientCC = "";
            String recipientBCC = "";
            String attachedFilePath = "";

            if (applicationProperties.containsKey("org.buroempresas.recipient.cc"))
                recipientCC = applicationProperties.getProperty("org.buroempresas.recipient.cc");
            if (applicationProperties.containsKey("org.buroempresas.recipient.bcc"))
                recipientBCC = applicationProperties.getProperty("org.buroempresas.recipient.bcc");
            if (applicationProperties.containsKey("org.buroempresas.attachedFilePath"))
                attachedFilePath = applicationProperties.getProperty("org.buroempresas.attachedFilePath");

            Properties props = buildMailProperties(supplierOption, applicationProperties);

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(sender, password);
                }
            });

            sendEmail(session, sender, recipient, recipientCC, recipientBCC, subject, messageFilePath, attachedFilePath);
        } else {
            showUsageInstructions();

            if (applicationProperties.containsKey("org.buroempresas.sender") &&
                    !applicationProperties.getProperty("org.buroempresas.sender").isEmpty()) {
                logger.severe("❌ Remitente es obligatorio.");
                throw new IllegalArgumentException("Remitente es obligatorio.");
            }
            if (applicationProperties.containsKey("org.buroempresas.recipient") &&
                    !applicationProperties.getProperty("org.buroempresas.recipient").isEmpty()){
                logger.severe("❌ Destinatario es obligatorio.");
                throw new IllegalArgumentException("Destinatario es obligatorio.");
            }
            if (applicationProperties.containsKey("org.buroempresas.subject") &&
                    !applicationProperties.getProperty("org.buroempresas.subject").isEmpty()) {
                logger.severe("❌ Asunto es obligatorio.");
                throw new IllegalArgumentException("Asunto es obligatorio.");
            }
            if (applicationProperties.containsKey("org.buroempresas.messageFilePath") &&
                            !applicationProperties.getProperty("org.buroempresas.messageFilePath").isEmpty()) {
                logger.severe("❌ La ruta del archivo del mensaje es obligatorio.");
                throw new IllegalArgumentException("Campo obligatorio asunto.");
            }
            if (applicationProperties.containsKey("org.buroempresas.supplierOption") &&
                            !applicationProperties.getProperty("org.buroempresas.supplierOption").isEmpty()){
                logger.severe("❌ Proveedor es obligatorio.");
                throw new IllegalArgumentException("Proveedor es obligatorio.");
            }
        }
    }

    @Override
    public Properties buildMailProperties(int supplierOption, Properties applicationProperties) {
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
                setCustomProps(props, applicationProperties);
                break;
            default:
                showUsageInstructions();
                logger.severe("❌ Opción de proveedor no válida.");
                throw new IllegalArgumentException("Proveedor inválido");
        }
        return props;
    }

    @Override
    public void setGmailProps(Properties props) {
        props.put(HOST, "smtp.gmail.com");
        props.put(PORT, "587");
        props.put(STARTTLS, "true");
    }

    @Override
    public void setOutlookProps(Properties props) {
        props.put(HOST, "smtp.office365.com");
        props.put(PORT, "587");
        props.put(STARTTLS, "true");
    }

    @Override
    public void setCustomProps(Properties props, Properties applicationProperties) {
        if (applicationProperties.size() < 8) {
            logger.warning("⚠ Faltan campos para configuración personalizada.");
            showCustomProviderHelp();
            throw new IllegalArgumentException("Argumentos insuficientes para proveedor personalizado");
        }

        String host = applicationProperties.getProperty("org.buroempresas.host");
        String port = applicationProperties.getProperty("org.buroempresas.port");
        boolean useSSL = Boolean.parseBoolean(applicationProperties.getProperty("org.buroempresas.useSSL"));
        boolean starttls = Boolean.parseBoolean(applicationProperties.getProperty("org.buroempresas.starttls"));

        props.put(HOST, host);
        props.put(PORT, port);
        if (useSSL) {
            props.put(SSL, true);
        } else {
            props.put(STARTTLS, starttls);
        }
    }

    @Override
    public void sendEmail(Session session, String sender, String recipient, String recipientCC,
                          String recipientBCC, String subject, String messageFilePath, String attachedFilePath)
            throws IOException, MessagingException {
        String bodyMail = new String(Files.readAllBytes(new File(CURRENT_DIR + "\\" + messageFilePath).toPath()));

        // Parte del texto
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(bodyMail);

        // Parte del archivo adjunto
        MimeBodyPart attachmentPart = new MimeBodyPart();
        if (!attachedFilePath.isEmpty()){
            File file = new File(CURRENT_DIR + "\\" + attachedFilePath);
            DataSource source = new FileDataSource(file);
            attachmentPart.setDataHandler(new DataHandler(source));
            attachmentPart.setFileName(file.getName());
        }

        // Crear el contenedor multiparte
        MimeMultipart content = new MimeMultipart();
        content.addBodyPart(textPart);
        if (!attachedFilePath.isEmpty())
            content.addBodyPart(attachmentPart);

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));

        // 4. Añadir destinatarios (para TO y/o CC y/o BCC)
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        if (!recipientCC.isEmpty()){
            String[] recipientsCC = recipientCC.split(",");

            if (recipientsCC.length > 0){
                for (String recCC : recipientsCC) {
                    message.addRecipient(Message.RecipientType.CC, new InternetAddress(recCC));
                }
            } else {
                message.addRecipient(Message.RecipientType.CC, new InternetAddress(recipientCC));
            }
        }
        if (!recipientBCC.isEmpty()){
            String[] recipientsBCC = recipientBCC.split(",");

            if (recipientsBCC.length > 0){
                for (String recBCC : recipientsBCC) {
                    message.addRecipient(Message.RecipientType.BCC, new InternetAddress(recBCC));
                }
            } else {
                message.addRecipient(Message.RecipientType.CC, new InternetAddress(recipientBCC));
            }
        }

        message.setSubject(subject);
        message.setContent(content);

        Transport.send(message);
        logger.log(Level.INFO, "Correo enviado a: " + recipient);
        if (!recipientCC.isEmpty())
            logger.log(Level.INFO, "Con copia a: " + recipientCC);
        if (!recipientBCC.isEmpty())
            logger.log(Level.INFO, "Con copia oculta a: " + recipientBCC);
    }

    @Override
    public void showUsageInstructions() {
        logger.info(() -> String.join("\n",
                "Información necesaria:",
                "1.- Correo remitente",
                "2.- Contraseña del remitente",
                "3.- Correo destinatario",
                "4.- Asunto",
                "5.- Archivo que contiene el mensaje",
                "6.- Archivo adjunto",
                "7.- Proveedor (1=Gmail, 2=Outlook/Hotmail, 3=Personalizado)",
                "Si seleccionas 3, agrega:",
                "8.- Host SMTP (ej: mail.tu-dominio.com)",
                "9.- Puerto SMTP (465 o 587)",
                "10.- ¿Usa SSL? (true/false)"
        ));
    }

    @Override
    public void showCustomProviderHelp() {
        logger.info(() -> String.join("\n",
                "Campos necesarios para servidor personalizado:",
                "8.- Host SMTP (ej: mail.tu-dominio.com)",
                "9.- Puerto SMTP (465 o 587)",
                "10.- Usa SSL (true/false)"
        ));
    }
}

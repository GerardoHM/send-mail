package org.buroempresas.sendmail.service;

import javax.mail.MessagingException;
import javax.mail.Session;
import java.io.IOException;
import java.util.Properties;

public interface EmailService {
    void processEmail(Properties applicationProperties) throws MessagingException, IOException;
    Properties buildMailProperties(int supplierOption, Properties applicationProperties);
    void setGmailProps(Properties props);
    void setOutlookProps(Properties props);
    void setCustomProps(Properties props, Properties applicationProperties);
    void sendEmail(Session session, String sender, String recipient, String recipientCC,
                   String recipientBCC, String subject, String messageFilePath, String attachedFilePath)
            throws IOException, MessagingException;
    void showUsageInstructions();
    void showCustomProviderHelp();
}

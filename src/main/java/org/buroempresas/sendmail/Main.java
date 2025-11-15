package org.buroempresas.sendmail;

import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.buroempresas.sendmail.configuration.LoadProperties;
import org.buroempresas.sendmail.service.EmailService;
import org.buroempresas.sendmail.service.EmailServiceImpl;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        LoadProperties LoadProperties = new LoadProperties(LOGGER);
        EmailService EmailService = new EmailServiceImpl(LOGGER);
        LoadProperties.configureLogger();
        Properties applicationProperties = LoadProperties.applicationProperties();

        if (applicationProperties.size() < 5) {
            EmailService.showUsageInstructions();
            return;
        }

        try {
            EmailService.processEmail(applicationProperties);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, e, () -> "❌ Error general: " + e.getMessage());
        }
    }
}
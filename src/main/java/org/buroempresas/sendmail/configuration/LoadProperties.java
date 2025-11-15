package org.buroempresas.sendmail.configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.logging.*;

/**
 *
 */
public class LoadProperties {
    Logger logger;

    public LoadProperties(Logger logger){
        this.logger = logger;
    }

    public void configureLogger() {
        //try (InputStream inputStream = LoadProperties.class.getClassLoader().getResourceAsStream("logging.properties")) {
        try (InputStream inputStream = Files.newInputStream(Paths.get("logging.properties"))) {
            LogManager.getLogManager().readConfiguration(inputStream);
            // Crea un FileHandler que escribirá en un archivo llamado "sendmail.log"
            FileHandler fileHandler = new FileHandler("logs/sendmail.log");
            logger.addHandler(fileHandler);
        } catch (IOException | SecurityException e) {
            logger.log(Level.WARNING, () -> "⚠ No se pudo cargar logging.properties: " + e.getMessage());
        }
        logger.setLevel(Level.FINE);
    }

    public Properties applicationProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(Paths.get("application.properties"))) {
            properties.load(inputStream);
        } catch (IOException | SecurityException e) {
            logger.log(Level.WARNING, () -> "⚠ No se pudo cargar application.properties: " + e.getMessage());
        }
        return properties;
    }
}

package org.buroempresas.enviarcorreo.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Util {
    static Logger logger = Logger.getLogger(Util.class.getName());

    private Util(){}

    public static String readFile(String currentDirectory, String currentFile){
        String contentFile = "";
        try {
            // READ ALL THE CONTENTS OF THE FILE AND CONVERT IT FROM BYTES TO STRING
            Path filePath = Paths.get(currentDirectory + "\\" + currentFile);
            byte[] bytes = Files.readAllBytes(filePath);
            contentFile = new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            logger.log(Level.SEVERE, e::getMessage);
        }

        return contentFile;
    }
}

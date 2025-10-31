package org.buroempresas.enviarcorreo.logging;

import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class LogFormatter extends Formatter {
    @Override
    public String format(LogRecord logRecord) {
        return new Date(logRecord.getMillis())+" "
                +"["+logRecord.getSourceMethodName()+"] "
                +logRecord.getLevel()+" "
                +logRecord.getMessage()+"\n";
    }
}

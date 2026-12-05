package demo;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Keeps what the application logs while it starts, so it can be shown or shipped somewhere later. It stands for any
 * logging customization an application adds in code before the application context is refreshed.
 */
public class StartupLog extends AppenderBase<ILoggingEvent> {

    public static final String NAME = "STARTUP_LOG";

    private final List<String> lines = new CopyOnWriteArrayList<>();

    /**
     * Attach a new startup log to the root logger, replacing any that is already there.
     */
    public static StartupLog attach() {
        Logger root = rootLogger();
        root.detachAppender(NAME);
        StartupLog startupLog = new StartupLog();
        startupLog.setName(NAME);
        startupLog.setContext(root.getLoggerContext());
        startupLog.start();
        root.addAppender(startupLog);
        return startupLog;
    }

    /**
     * @return the startup log attached to the root logger, or null when the logging system no longer has it
     */
    public static StartupLog attached() {
        return (StartupLog) rootLogger().getAppender(NAME);
    }

    public List<String> getLines() {
        return List.copyOf(lines);
    }

    @Override
    protected void append(ILoggingEvent event) {
        lines.add(event.getLoggerName() + ": " + event.getFormattedMessage());
    }

    private static Logger rootLogger() {
        return (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
    }
}

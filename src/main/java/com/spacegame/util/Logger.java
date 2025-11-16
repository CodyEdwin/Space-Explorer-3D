package com.spacegame.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Advanced logging system for the space exploration game
 * Provides multiple log levels, file output, and color-coded console output
 */
public class Logger {
    
    private static final ConcurrentHashMap<String, PrintWriter> fileWriters = new ConcurrentHashMap<>();
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static volatile boolean enableFileLogging = true;
    private static volatile boolean enableConsoleLogging = true;
    private static volatile LogLevel currentLogLevel = LogLevel.INFO;
    
    public enum LogLevel {
        TRACE(0, "\033[90m"),     // Gray
        DEBUG(1, "\033[36m"),     // Cyan
        INFO(2, "\033[32m"),      // Green
        WARN(3, "\033[33m"),      // Yellow
        ERROR(4, "\033[31m"),     // Red
        FATAL(5, "\033[35m");     // Magenta
        
        private final int level;
        private final String colorCode;
        
        LogLevel(int level, String colorCode) {
            this.level = level;
            this.colorCode = colorCode;
        }
        
        public int getLevel() { return level; }
        public String getColorCode() { return colorCode; }
    }
    
    private static final String RESET_COLOR = "\033[0m";
    
    /**
     * Initialize logger with specific configuration
     */
    public static void initialize(boolean consoleLogging, boolean fileLogging, LogLevel minLevel) {
        enableConsoleLogging = consoleLogging;
        enableFileLogging = fileLogging;
        currentLogLevel = minLevel;
        
        if (enableFileLogging) {
            setupFileLogging();
        }
    }
    
    /**
     * Setup file-based logging
     */
    private static void setupFileLogging() {
        try {
            // Main game log
            String gameLogPath = "game.log";
            PrintWriter gameWriter = new PrintWriter(new FileWriter(gameLogPath, false));
            fileWriters.put("game", gameWriter);
            
            // Error log
            String errorLogPath = "errors.log";
            PrintWriter errorWriter = new PrintWriter(new FileWriter(errorLogPath, false));
            fileWriters.put("error", errorWriter);
            
            // Performance log
            String perfLogPath = "performance.log";
            PrintWriter perfWriter = new PrintWriter(new FileWriter(perfLogPath, false));
            fileWriters.put("performance", perfWriter);
            
            // System log
            String systemLogPath = "system.log";
            PrintWriter systemWriter = new PrintWriter(new FileWriter(systemLogPath, false));
            fileWriters.put("system", systemWriter);
            
        } catch (IOException e) {
            System.err.println("Failed to setup file logging: " + e.getMessage());
            enableFileLogging = false;
        }
    }
    
    /**
     * Log a message with TRACE level
     */
    public static void trace(String category, String message) {
        log(LogLevel.TRACE, category, message, null);
    }
    
    /**
     * Log a message with DEBUG level
     */
    public static void debug(String category, String message) {
        log(LogLevel.DEBUG, category, message, null);
    }
    
    /**
     * Log a message with INFO level
     */
    public static void info(String category, String message) {
        log(LogLevel.INFO, category, message, null);
    }
    
    /**
     * Log a simple info message (no category)
     */
    public static void info(String message) {
        log(LogLevel.INFO, "INFO", message, null);
    }
    
    /**
     * Log a message with WARN level
     */
    public static void warn(String category, String message) {
        log(LogLevel.WARN, category, message, null);
    }
    
    /**
     * Log an error message
     */
    public static void error(String category, String message) {
        log(LogLevel.ERROR, category, message, null);
    }
    
    /**
     * Log an error with exception
     */
    public static void error(String category, String message, Throwable throwable) {
        log(LogLevel.ERROR, category, message, throwable);
    }
    
    /**
     * Log a fatal error
     */
    public static void fatal(String category, String message) {
        log(LogLevel.FATAL, category, message, null);
    }
    
    /**
     * Log a fatal error with exception
     */
    public static void fatal(String category, String message, Throwable throwable) {
        log(LogLevel.FATAL, category, message, throwable);
    }
    
    /**
     * Log performance metrics
     */
    public static void performance(String operation, double duration, Object... context) {
        String contextStr = context.length > 0 ? " | Context: " + String.join(", ", 
            java.util.Arrays.stream(context).map(Object::toString).toArray(String[]::new)) : "";
        if (enableFileLogging) {
            logToFile("performance", LogLevel.INFO, String.format("[%.3fms] %s%s", duration, operation, contextStr));
        }
    }
    
    /**
     * Log a system event
     */
    public static void system(String event) {
        if (enableFileLogging) {
            logToFile("system", LogLevel.INFO, event);
        }
    }
    
    /**
     * Core logging method
     */
    private static void log(LogLevel level, String category, String message, Throwable throwable) {
        if (level.getLevel() < currentLogLevel.getLevel()) {
            return;
        }
        
        String timestamp = LocalDateTime.now().format(dateTimeFormatter);
        String logMessage = String.format("[%s] [%s] %s: %s", timestamp, level.name(), category, message);
        
        // Console output with colors
        if (enableConsoleLogging) {
            String colorLog = String.format("%s%s[%s] [%s] %s: %s%s", 
                level.getColorCode(), RESET_COLOR, timestamp, level.name(), category, message, RESET_COLOR);
            
            if (throwable != null) {
                System.err.println(colorLog);
                throwable.printStackTrace();
            } else {
                if (level.getLevel() >= LogLevel.ERROR.getLevel()) {
                    System.err.println(colorLog);
                } else {
                    System.out.println(colorLog);
                }
            }
        }
        
        // File output
        if (enableFileLogging) {
            String fileLog = logMessage;
            if (throwable != null) {
                logToFile("error", level, fileLog);
                logStackTrace("error", throwable);
            } else if (level.getLevel() >= LogLevel.WARN.getLevel()) {
                logToFile("error", level, fileLog);
            } else {
                logToFile("game", level, fileLog);
            }
        }
    }
    
    /**
     * Log to specific file
     */
    private static void logToFile(String fileKey, LogLevel level, String message) {
        PrintWriter writer = fileWriters.get(fileKey);
        if (writer != null) {
            writer.println(message);
            writer.flush();
        }
    }
    
    /**
     * Log stack trace to error file
     */
    private static void logStackTrace(String fileKey, Throwable throwable) {
        PrintWriter writer = fileWriters.get(fileKey);
        if (writer != null) {
            throwable.printStackTrace(writer);
            writer.flush();
        }
    }
    
    /**
     * Set the minimum log level
     */
    public static void setLogLevel(LogLevel level) {
        currentLogLevel = level;
    }
    
    /**
     * Enable or disable console logging
     */
    public static void setConsoleLogging(boolean enabled) {
        enableConsoleLogging = enabled;
    }
    
    /**
     * Enable or disable file logging
     */
    public static void setFileLogging(boolean enabled) {
        enableFileLogging = enabled;
    }
    
    /**
     * Flush all log files
     */
    public static void flush() {
        fileWriters.values().forEach(PrintWriter::flush);
    }
    
    /**
     * Close all log files
     */
    public static void close() {
        fileWriters.values().forEach(PrintWriter::close);
        fileWriters.clear();
    }
    
    // Initialize with default settings
    static {
        initialize(true, true, LogLevel.INFO);
    }
}
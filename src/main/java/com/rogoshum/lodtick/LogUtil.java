package com.rogoshum.lodtick;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class LogUtil {
    private static final File LOG_DIR;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static boolean throwable = false;

    static {
        LOG_DIR = new File(ModLoader.MOD_ID);
        if (!LOG_DIR.exists()) {
            LOG_DIR.mkdirs();
        }
    }

    private static File getLogFile(boolean isThrowable) {
        String today = DATE_FORMAT.format(new Date());
        String fileName = isThrowable ? "exception" : "disconnection";
        return new File(LOG_DIR, String.format("%s_%s.log", fileName, today));
    }

    public static void logException(Throwable cause) {
        File logFile = getLogFile(throwable);
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(logFile, true)))) {
            String currentTime = TIME_FORMAT.format(new Date());

            writer.println("=== Exception occurred at " + currentTime + " ===");
            writer.println(cause.toString());

            cause.printStackTrace(writer);

            writer.println("=== End of exception ===\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void logCurrentStackTrace(String s) {
        File logFile = getLogFile(throwable);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            String currentTime = TIME_FORMAT.format(new Date());

            writer.write("=== Disconnection occurred, content: " + s + ", stack trace printed at " + currentTime + " ===\n");
            StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
            for (StackTraceElement element : stackTraceElements) {
                writer.write("\tat " + element.toString() + "\n");
            }

            writer.write("=== End of stack trace ===\n\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void throwable() {
        LogUtil.throwable = true;
    }

    public static void disconnection() {
        LogUtil.throwable = false;
    }
}
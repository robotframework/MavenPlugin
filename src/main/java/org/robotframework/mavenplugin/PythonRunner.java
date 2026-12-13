package org.robotframework.mavenplugin;

import java.io.IOException;

public class PythonRunner {
    public static void run(String[] commandWithRunArguments) {
        try {
            exec(commandWithRunArguments);
        } catch (Exception e) {
            // Nothing to do
        }
    }

    public static int exec(String command, String[] runArguments) throws IOException,
    InterruptedException {
        String[] combined = new String[1 + runArguments.length];
        combined[0] = command;
        System.arraycopy(runArguments, 0, combined, 1, runArguments.length);
        return exec(combined);
    }

    public static int exec(String[] commandWithRunArguments) throws IOException,
    InterruptedException {
        Process process = Runtime.getRuntime().exec(String.join(" ", commandWithRunArguments));
        StreamReader stdout = new StreamReader(process.getInputStream());
        StreamReader stderr = new StreamReader(process.getErrorStream());
        stdout.start();
        stderr.start();
        return process.waitFor();
    }
}

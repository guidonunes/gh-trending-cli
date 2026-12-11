package com.guidonunes.trending;

import com.guidonunes.trending.cli.TrendingCommand;
import picocli.CommandLine;

public class Main {
    public static void main(String[] args) {
        int exitCode = new CommandLine(new TrendingCommand()).execute(args);

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}

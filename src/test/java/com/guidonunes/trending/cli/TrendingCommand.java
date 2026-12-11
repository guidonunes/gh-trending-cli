package com.guidonunes.trending.cli;

import picocli.CommandLine.Command;

@Command(
       name="trending-repos",
       description = "Find recently created GitHub repositories ranked by stars.",
        mixinStandardHelpOptions = true,
        version = "0.1.0-SNAPSHOT"
)
public class TrendingCommand implements Runnable {
    @Override
    public void run() {
        System.out.println("Running TrendingCommand");
    }
}

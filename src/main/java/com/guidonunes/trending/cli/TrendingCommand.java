package com.guidonunes.trending.cli;

import com.guidonunes.trending.model.TimeRange;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
       name="trending-repos",
       description = "Find recently created GitHub repositories ranked by stars.",
        mixinStandardHelpOptions = true,
        version = "0.1.0-SNAPSHOT"
)
public class TrendingCommand implements Runnable {
    @Option(
            names = "--duration",
            paramLabel = "day|week|month|year",
            defaultValue = "week",
            description = "Time window. Defaults to ${DEFAULT-VALUE}."
    )
    private TimeRange duration;

    @Override
    public void run() {
        System.out.println("Trending repos");
    }
}

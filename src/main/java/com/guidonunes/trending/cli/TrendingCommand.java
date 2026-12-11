package com.guidonunes.trending.cli;

import com.guidonunes.trending.model.TimeRange;
import picocli.CommandLine.TypeConversionException;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

import java.util.Locale;

@Command(
       name="trending-repos",
       description = "Find recently created GitHub repositories ranked by stars.",
        mixinStandardHelpOptions = true,
        version = "0.1.0-SNAPSHOT",
        footer = "Try trending-repos --duration month --limit 20"
)
public class TrendingCommand implements Runnable {
    @Option(
            names = "--duration",
            paramLabel = "day|week|month|year",
            defaultValue = "week",
            description = "Time window. Defaults to ${DEFAULT-VALUE}."
    )
    private TimeRange duration;

    @Option(
            names = "--limit",
            paramLabel = "N",
            defaultValue = "10",
            description = "Maximum results from 1 to 1000. Defaults to ${DEFAULT-VALUE}.",
            converter = LimitConverter.class
    )
    private int limit;

    @Spec
    private CommandSpec commandSpec;

    @Override
    public void run() {
        String durationName = duration.name().toLowerCase(Locale.ROOT);
        String message = "duration=" + durationName + ", limit=" + limit;
        commandSpec.commandLine().getOut().println(message);
    }

    private static final class LimitConverter implements ITypeConverter<Integer> {
        private static final String INVALID_LIMIT_MESSAGE =
                "Use an integer from 1 to 1000. GitHub Search returns at most 1000 results.";

        @Override
        public Integer convert(String value) {
            int number;
            try {
                number = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new TypeConversionException(INVALID_LIMIT_MESSAGE);
            }

            if (number < 1 || number > 1000) {
                throw new TypeConversionException(INVALID_LIMIT_MESSAGE);
            }

            return number;
        }
    }
}

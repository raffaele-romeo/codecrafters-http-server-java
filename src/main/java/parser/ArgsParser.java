package parser;

import java.util.Optional;


public class ArgsParser {
    public static Args parse(String[] args) {
        var size = args.length;
        Optional<String> directory = Optional.empty();

        for (int i = 0; i < size; i++) {
            if ("--directory".equals(args[i])) {
                if (i + 1 < size) {
                    directory = Optional.of(args[i + 1]);
                    i++;
                }
            }
        }

        return new Args(directory);
    }

    public record Args(Optional<String> directory) {
    }

}

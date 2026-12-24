package dev.raul.oskar.learning.java.apache;

import java.io.IOException;
import java.nio.file.Path;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.help.HelpFormatter;

/** Los argumentos de un comando con commons-cli, convertidos a un record con tipos. */
public record ReportOptions(Path input, int top, boolean verbose) {

    private static final Options OPTIONS = new Options()
            .addOption(Option.builder("i").longOpt("input").hasArg().argName("archivo").required().desc("catálogo en CSV").get())
            .addOption(Option.builder("t").longOpt("top").hasArg().argName("n").type(Integer.class).desc("cuántos mostrar").get())
            .addOption(Option.builder("v").longOpt("verbose").desc("más detalle").get());

    /** @throws ParseException si falta una opción, sobra otra o un número no lo es */
    public static ReportOptions parse(String... args) throws ParseException {
        CommandLine line = new DefaultParser().parse(OPTIONS, args);
        Integer top = line.getParsedOptionValue("top");
        return new ReportOptions(Path.of(line.getOptionValue("input")), top == null ? 10 : top, line.hasOption("verbose"));
    }

    public static void printHelp() throws IOException {
        HelpFormatter.builder().get().printHelp("report", null, OPTIONS, null, true);
    }
}

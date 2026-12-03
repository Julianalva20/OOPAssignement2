package appDomain;

import java.io.IOException;

import parser.BracketParser;
import parser.ParseError;
import parser.ParseResult;

/**
 * Runs the bracket parser from the command line and displays its results.
 */
public class ParserApp {

    /**
     * Parses the supplied file and prints its bracket errors in file order.
     *
     * @param args command-line arguments containing one input file path
     */
    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("Usage: java -jar Parser.jar <input-file>");
            return;
        }

        String fileName = args[0];

        try {
            ParseResult result = new BracketParser().parseFile(fileName);

            if (!result.hasErrors()) {
                System.out.println("No bracket errors found in " + fileName + ".");
                return;
            }

            System.out.println("Bracket errors in " + fileName + ":");
            for (ParseError error : result.getErrors()) {
                System.out.println(error.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Could not read file: " + fileName);
            System.err.println(e.getMessage());
        }
    }
}

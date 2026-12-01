package appDomain;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/**
 * Reads a text file supplied on the command line.
 */
public class ParserApp {

    /**
     * Opens the input file and processes each line in order.
     *
     * @param args the command-line arguments, containing one input file path
     */
    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("Usage: java -jar Parser.jar <input-file>");
            return;
        }

        String fileName = args[0];

        try (BufferedReader reader = Files.newBufferedReader(Path.of(fileName))) {
            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                // Replace this print with a call to Person 3's parser.
                System.out.println("Line " + lineNumber + ": " + line);
                lineNumber++;
            }
        } catch (InvalidPathException e) {
            System.err.println("Invalid file path: " + fileName);
        } catch (IOException e) {
            System.err.println("Could not read file: " + fileName);
            System.err.println(e.getMessage());
        }
    }
}

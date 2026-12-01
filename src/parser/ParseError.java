package parser;

/**
 * One bracket problem found by the {@link BracketParser}.
 * <p>
 * An error records which bracket caused the trouble, where it was found and
 * what kind of trouble it is. The class is read only once it has been built,
 * so the code that displays the results cannot accidentally change them.
 * </p>
 */
public class ParseError
{
    /** The 1-based line of the file the offending bracket sits on. */
    private final int line;

    /** The 1-based column of the offending bracket within its line. */
    private final int column;

    /** The bracket character that caused the problem. */
    private final char symbol;

    /** Which kind of problem this is. */
    private final ErrorType type;

    /**
     * Creates an error for one offending bracket.
     *
     * @param line    the 1-based line number of the bracket
     * @param column  the 1-based column of the bracket within its line
     * @param symbol  the bracket character that caused the problem
     * @param type    the kind of problem this bracket represents;
     *                must not be {@code null}
     * @throws NullPointerException if {@code type} is {@code null}
     */
    public ParseError( int line, int column, char symbol, ErrorType type )
            throws NullPointerException
    {
        // an error without a kind would be meaningless to the display code
        if( type == null )
        {
            throw new NullPointerException( "A parse error must have an error type." );
        }

        // store where the problem is so it can be reported by line number
        this.line = line;
        // store the column so several errors on one line stay in reading order
        this.column = column;
        // store the bracket itself so the message can quote it
        this.symbol = symbol;
        // store what sort of problem this is
        this.type = type;
    }

    /**
     * Returns the 1-based line number the offending bracket was found on.
     *
     * @return the line number, counting the first line of the file as 1
     */
    public int getLine()
    {
        // the line supplied when this error was created
        return line;
    }

    /**
     * Returns the 1-based column the offending bracket was found at.
     *
     * @return the column, counting the first character of the line as 1
     */
    public int getColumn()
    {
        // the column supplied when this error was created
        return column;
    }

    /**
     * Returns the bracket character that caused the problem.
     *
     * @return the offending bracket character
     */
    public char getSymbol()
    {
        // the bracket supplied when this error was created
        return symbol;
    }

    /**
     * Returns the kind of problem this bracket represents.
     *
     * @return the error type, never {@code null}
     */
    public ErrorType getType()
    {
        // the error type supplied when this error was created
        return type;
    }

    /**
     * Returns a ready made one line message describing this error.
     * <p>
     * Code that prints the results may use this message directly or build its
     * own wording from the individual fields.
     * </p>
     *
     * @return text such as
     *         {@code "Line 4: Syntax error on \"]\" - extra closing bracket."}
     */
    public String getMessage()
    {
        // name the line, quote the bracket, then explain the problem in plain words
        return "Line " + line + ": Syntax error on \"" + symbol + "\" - "
                + type.getDescription() + ".";
    }

    /**
     * Returns the same text as {@link #getMessage()}.
     *
     * @return the one line description of this error
     */
    @Override
    public String toString()
    {
        // printing an error should read the same as its message
        return getMessage();
    }
}

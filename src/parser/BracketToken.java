package parser;

/**
 * A single bracket character together with the place in the file where it was
 * found.
 * <p>
 * The stack and the queues supplied by this project store {@link String}
 * elements only, so a token has to travel through them as text. This class
 * owns both halves of that trip: {@link #encode()} turns a token into the
 * text that goes into a stack or a queue, and {@link #decode(String)} turns
 * that text back into a token. Nothing outside this class needs to know what
 * the text looks like.
 * </p>
 *
 * <p>
 * The encoded form is {@code symbol|line|column|flag}, for example
 * {@code "(|4|22|0"}. The separator is a vertical bar because that character
 * is never one of the brackets being tracked.
 * </p>
 *
 * <p>
 * A token is immutable. {@link #asReported()} returns a fresh copy rather
 * than changing the original.
 * </p>
 */
public class BracketToken
{
    /** The four characters this application treats as opening brackets. */
    private static final String OPENING_BRACKETS = "({[<";

    /** The four closing brackets, in the same order as {@link #OPENING_BRACKETS}. */
    private static final String CLOSING_BRACKETS = ")}]>";

    /** The character used to separate the fields of the encoded form. */
    private static final char FIELD_SEPARATOR = '|';

    /** The bracket character itself, for example {@code '('} or {@code ']'}. */
    private final char symbol;

    /** The 1-based line of the file this bracket was read from. */
    private final int line;

    /** The 1-based position of this bracket within its line. */
    private final int column;

    /** Whether this bracket has already been written into the results. */
    private final boolean reported;

    /**
     * Creates a token for one bracket found in the file.
     *
     * @param symbol    the bracket character that was read
     * @param line      the 1-based line number the bracket was found on
     * @param column    the 1-based column the bracket was found at
     * @param reported  {@code true} if this bracket has already been added to
     *                  the results, {@code false} if it has not
     */
    public BracketToken( char symbol, int line, int column, boolean reported )
    {
        // remember which bracket this is
        this.symbol = symbol;
        // remember which line it came from so the report can name the line
        this.line = line;
        // remember the column so errors on one line keep their left to right order
        this.column = column;
        // remember whether this bracket has already been counted as an error
        this.reported = reported;
    }

    /**
     * Returns the bracket character held by this token.
     *
     * @return the bracket character, for example an opening curly brace
     */
    public char getSymbol()
    {
        // the bracket character supplied when this token was created
        return symbol;
    }

    /**
     * Returns the 1-based line number this bracket was read from.
     *
     * @return the line number, counting the first line of the file as 1
     */
    public int getLine()
    {
        // the line number supplied when this token was created
        return line;
    }

    /**
     * Returns the 1-based column this bracket was read from.
     *
     * @return the column number, counting the first character of the line as 1
     */
    public int getColumn()
    {
        // the column supplied when this token was created
        return column;
    }

    /**
     * Reports whether this bracket has already been added to the parse
     * results.
     * <p>
     * The parser puts brackets it has already complained about back into its
     * error queue, because a later closing bracket may still refer to them.
     * This flag stops the same bracket being reported a second time when the
     * queues are emptied at the end of the file.
     * </p>
     *
     * @return {@code true} if this bracket is already in the results
     */
    public boolean isReported()
    {
        // the flag supplied when this token was created
        return reported;
    }

    /**
     * Returns a copy of this token that is marked as already reported.
     *
     * @return a new token with the same position and symbol, flagged reported
     */
    public BracketToken asReported()
    {
        // build the same token again, this time with the reported flag set
        return new BracketToken( symbol, line, column, true );
    }

    /**
     * Converts this token into the text form stored in a stack or a queue.
     *
     * @return the encoded token, for example {@code "(|4|22|0"}
     */
    public String encode()
    {
        // glue the four fields together, writing the flag as 1 or 0
        return symbol + "" + FIELD_SEPARATOR + line + FIELD_SEPARATOR + column
                + FIELD_SEPARATOR + ( reported ? "1" : "0" );
    }

    /**
     * Rebuilds a token from the text form produced by {@link #encode()}.
     *
     * @param encoded  text that was produced by {@link #encode()};
     *                 must not be {@code null}
     * @return the token the text stands for
     * @throws NullPointerException     if {@code encoded} is {@code null}
     * @throws IllegalArgumentException if the text is not a valid encoded token
     */
    public static BracketToken decode( String encoded ) throws NullPointerException,
                                                               IllegalArgumentException
    {
        // refuse to work with nothing at all
        if( encoded == null )
        {
            throw new NullPointerException( "Cannot decode a null token." );
        }

        // split the text back into its four fields on the separator character
        String[] fields = encoded.split( "\\" + FIELD_SEPARATOR );

        // a valid token always has exactly four fields
        if( fields.length != 4 || fields[0].length() != 1 )
        {
            throw new IllegalArgumentException( "Not a valid encoded token: " + encoded );
        }

        // the first field is the bracket itself
        char symbol = fields[0].charAt( 0 );
        // the second field is the line number
        int line = Integer.parseInt( fields[1] );
        // the third field is the column
        int column = Integer.parseInt( fields[2] );
        // the fourth field is the reported flag, written as 1 or 0
        boolean reported = "1".equals( fields[3] );

        // hand back the rebuilt token
        return new BracketToken( symbol, line, column, reported );
    }

    /**
     * Reports whether a character is one of the four opening brackets.
     *
     * @param symbol  the character to look at
     * @return {@code true} for {@code (}, {@code &#123;}, {@code [} or {@code <}
     */
    public static boolean isOpening( char symbol )
    {
        // the character is an opener when it appears in the opening list
        return OPENING_BRACKETS.indexOf( symbol ) >= 0;
    }

    /**
     * Reports whether a character is one of the four closing brackets.
     *
     * @param symbol  the character to look at
     * @return {@code true} for {@code )}, {@code &#125;}, {@code ]} or {@code >}
     */
    public static boolean isClosing( char symbol )
    {
        // the character is a closer when it appears in the closing list
        return CLOSING_BRACKETS.indexOf( symbol ) >= 0;
    }

    /**
     * Reports whether a character is a bracket this application cares about.
     * Everything else in the file is ignored.
     *
     * @param symbol  the character to look at
     * @return {@code true} if the character is an opening or closing bracket
     */
    public static boolean isBracket( char symbol )
    {
        // a bracket is either an opener or a closer, nothing else counts
        return isOpening( symbol ) || isClosing( symbol );
    }

    /**
     * Reports whether an opening bracket and a closing bracket form a pair.
     *
     * @param opening  the character expected to be an opening bracket
     * @param closing  the character expected to be a closing bracket
     * @return {@code true} if the two characters are a matching pair such as
     *         {@code [} and {@code ]}
     */
    public static boolean matches( char opening, char closing )
    {
        // find where the opener sits in the opening list
        int openIndex = OPENING_BRACKETS.indexOf( opening );

        // a character that is not an opener can never start a pair
        if( openIndex < 0 )
        {
            return false;
        }

        // the two lists are in the same order, so the partner sits at the same index
        return CLOSING_BRACKETS.charAt( openIndex ) == closing;
    }

    /**
     * Returns the closing bracket that belongs with the given opening bracket.
     *
     * @param opening  one of the four opening brackets
     * @return the matching closing bracket
     * @throws IllegalArgumentException if {@code opening} is not an opening bracket
     */
    public static char closingFor( char opening ) throws IllegalArgumentException
    {
        // find where the opener sits in the opening list
        int openIndex = OPENING_BRACKETS.indexOf( opening );

        // only the four known openers have a partner
        if( openIndex < 0 )
        {
            throw new IllegalArgumentException( "Not an opening bracket: " + opening );
        }

        // the partner sits at the same index in the closing list
        return CLOSING_BRACKETS.charAt( openIndex );
    }

    /**
     * Returns a readable description of this token, useful while debugging.
     *
     * @return text such as {@code "'(' at line 4, column 22"}
     */
    @Override
    public String toString()
    {
        // describe the bracket and where it was found in plain words
        return "'" + symbol + "' at line " + line + ", column " + column;
    }
}

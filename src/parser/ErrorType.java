package parser;

/**
 * The kinds of bracket problems the {@link BracketParser} is able to detect.
 * <p>
 * Every {@link ParseError} carries one of these values so that the code which
 * displays the results on the console can word the message however it likes
 * without having to re-interpret the parser's reasoning.
 * </p>
 */
public enum ErrorType
{
    /**
     * An opening bracket that never received its matching closing bracket
     * before the end of the file was reached.
     */
    MISSING_CLOSING_BRACKET( "missing closing bracket" ),

    /**
     * A closing bracket that has no opening bracket of the same kind waiting
     * for it, so it is simply extra.
     */
    EXTRA_CLOSING_BRACKET( "extra closing bracket" ),

    /**
     * An opening bracket that was skipped over because a closing bracket for
     * an outer pair arrived first, which means the brackets are nested in the
     * wrong order.
     */
    MISMATCHED_BRACKET( "incorrectly nested bracket" );

    /** A short, human readable description of this kind of problem. */
    private final String description;

    /**
     * Stores the description that belongs to this error type.
     *
     * @param description  plain wording for this kind of problem
     */
    private ErrorType( String description )
    {
        // keep the wording so callers can print it without a switch statement
        this.description = description;
    }

    /**
     * Returns a short, human readable description of this error type.
     *
     * @return plain wording such as {@code "extra closing bracket"}
     */
    public String getDescription()
    {
        // hand back the wording stored by the constructor
        return description;
    }
}

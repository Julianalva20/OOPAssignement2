package parser;

/**
 * The complete outcome of parsing one file: the name of the file and every
 * bracket problem found in it, ordered as the problems occur in the file.
 * <p>
 * This is the object the parser hands to the code that writes the report on
 * the console. That code only has to ask how many errors there are and walk
 * through them; all of the parsing decisions have already been made.
 * </p>
 *
 * <p>
 * Errors are held in a plain array that is grown by hand. No collection class
 * from {@code java.util} is used anywhere in this application.
 * </p>
 */
public class ParseResult
{
    /** How many errors the array can hold before it has to be grown. */
    private static final int INITIAL_CAPACITY = 8;

    /** The name of the file these results belong to. */
    private final String fileName;

    /** The errors found, stored from index 0 upwards. */
    private ParseError[] errors;

    /** How many entries of {@link #errors} are actually in use. */
    private int count;

    /**
     * Creates an empty set of results for one file.
     *
     * @param fileName  the name of the file that was parsed; may be any text
     *                  the caller wants to appear in the report
     */
    public ParseResult( String fileName )
    {
        // remember which file these results describe
        this.fileName = fileName;
        // start with a small array, it is grown later if more errors turn up
        this.errors = new ParseError[ INITIAL_CAPACITY ];
        // no errors have been added yet
        this.count = 0;
    }

    /**
     * Returns the name of the file these results belong to.
     *
     * @return the file name given when these results were created
     */
    public String getFileName()
    {
        // the file name supplied by the parser
        return fileName;
    }

    /**
     * Adds one error to the end of these results.
     *
     * @param error  the error to record; must not be {@code null}
     * @throws NullPointerException if {@code error} is {@code null}
     */
    public void addError( ParseError error ) throws NullPointerException
    {
        // an empty slot in the results would break every caller
        if( error == null )
        {
            throw new NullPointerException( "Cannot add a null parse error." );
        }

        // make room first if the array is already full
        if( count == errors.length )
        {
            grow();
        }

        // drop the error into the next free slot and move the counter along
        errors[count] = error;
        count++;
    }

    /**
     * Returns the number of errors found in the file.
     *
     * @return the error count, {@code 0} when the file is correctly formed
     */
    public int getErrorCount()
    {
        // the number of slots of the array that are in use
        return count;
    }

    /**
     * Reports whether any bracket problems were found.
     *
     * @return {@code true} if there is at least one error
     */
    public boolean hasErrors()
    {
        // any error at all means the file is not correctly formed
        return count > 0;
    }

    /**
     * Returns one error by position.
     *
     * @param index  the 0-based position of the error to return
     * @return the error at that position
     * @throws IndexOutOfBoundsException if the index is outside the results
     */
    public ParseError getError( int index ) throws IndexOutOfBoundsException
    {
        // guard against reading an empty slot past the end of the results
        if( index < 0 || index >= count )
        {
            throw new IndexOutOfBoundsException( "No error at index " + index + "." );
        }

        // hand back the error that sits at that position
        return errors[index];
    }

    /**
     * Returns every error as an array, in the order the errors occur in the
     * file.
     * <p>
     * The array is a fresh copy, so changing it does not change these results.
     * </p>
     *
     * @return the errors, in file order; an empty array when there are none
     */
    public ParseError[] getErrors()
    {
        // build an array that is exactly the right size for the errors held
        ParseError[] copy = new ParseError[ count ];
        // copy the used slots across so callers cannot reach the internal array
        System.arraycopy( errors, 0, copy, 0, count );
        // hand back the copy
        return copy;
    }

    /**
     * Puts the errors back into file order, earliest line first and, within a
     * line, leftmost column first.
     * <p>
     * The parser finds some problems only once it reaches the end of the
     * file, so the order errors were added in is not always the order they
     * appear in. This method is called by the parser once parsing is finished
     * so that the report reads top to bottom.
     * </p>
     */
    public void sortByPosition()
    {
        // a simple insertion sort, which keeps equal entries in the order added
        for( int i = 1; i < count; i++ )
        {
            // take the entry that is being placed into the sorted part
            ParseError current = errors[i];
            // start looking at the entry just before it
            int j = i - 1;

            // slide entries that belong after the current one one place right
            while( j >= 0 && comesAfter( errors[j], current ) )
            {
                errors[j + 1] = errors[j];
                j--;
            }

            // drop the current entry into the gap that was opened up
            errors[j + 1] = current;
        }
    }

    /**
     * Reports whether one error sits later in the file than another.
     *
     * @param first   the error being compared
     * @param second  the error it is compared against
     * @return {@code true} if {@code first} occurs after {@code second}
     */
    private boolean comesAfter( ParseError first, ParseError second )
    {
        // a later line always comes after, whatever the columns are
        if( first.getLine() != second.getLine() )
        {
            return first.getLine() > second.getLine();
        }

        // on the same line the rightmost bracket comes after
        return first.getColumn() > second.getColumn();
    }

    /**
     * Grows the internal array so that more errors can be stored.
     */
    private void grow()
    {
        // double the room available, which keeps the copying cost low overall
        ParseError[] larger = new ParseError[ errors.length * 2 ];
        // move everything already stored into the bigger array
        System.arraycopy( errors, 0, larger, 0, count );
        // from now on work with the bigger array
        errors = larger;
    }
}

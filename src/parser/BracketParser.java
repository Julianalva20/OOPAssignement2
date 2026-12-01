package parser;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import exceptions.EmptyQueueException;
import implementations.MyQueue;
import implementations.MyStack;
import utilities.Iterator;
import utilities.QueueADT;
import utilities.StackADT;

/**
 * Checks a text file for correctly paired and correctly nested brackets.
 * <p>
 * Only {@code ( )}, <code>{ }</code>, {@code [ ]} and {@code < >} are looked
 * at; every other character in the file is ignored. The parser works through
 * the file one line at a time and remembers the line and column of every
 * bracket, so each problem it finds can be reported against the line it
 * happened on, even when a pair of brackets spans many lines.
 * </p>
 *
 * <p><strong>How it works</strong><br>
 * The logic follows Kitty's Parser Algorithm and uses the data structures
 * built for this project, {@link MyStack} and {@link MyQueue}:
 * </p>
 * <ul>
 *   <li>An opening bracket is pushed onto the stack.</li>
 *   <li>A closing bracket that matches the top of the stack pops it, and all
 *       is well.</li>
 *   <li>A closing bracket that matches the head of the error queue refers to
 *       a bracket already reported, so it is dequeued and ignored.</li>
 *   <li>A closing bracket arriving with an empty stack goes into the error
 *       queue.</li>
 *   <li>Otherwise the stack is searched for a matching opening bracket. If
 *       one is there, everything above it is popped into the error queue and
 *       reported, because those brackets are nested in the wrong order. If
 *       there is no match at all, the closing bracket goes into the extras
 *       queue.</li>
 * </ul>
 * <p>
 * At the end of the file anything left on the stack is an opening bracket
 * that was never closed, so it is moved into the error queue. The two queues
 * are then emptied against each other: a pair that matches cancels out, and
 * everything else is reported.
 * </p>
 *
 * <p>
 * The parser produces a {@link ParseResult} holding every problem in the
 * order the problems occur in the file. It prints nothing itself; displaying
 * the results is the job of the calling application.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * The stack and the queues used here store {@link String} elements only, so
 * each bracket travels through them as text produced by
 * {@link BracketToken#encode()}.
 * </p>
 */
public class BracketParser
{
    /** Brackets waiting to be closed, most recent on top. */
    private final StackADT openBrackets;

    /** Brackets that are in trouble and may still be referred to later. */
    private final QueueADT errorQueue;

    /** Closing brackets that have no opening bracket anywhere in the stack. */
    private final QueueADT extraQueue;

    /** The results being built up for the file currently being parsed. */
    private ParseResult result;

    /**
     * Creates a parser with an empty stack and empty queues.
     */
    public BracketParser()
    {
        // the stack holds every opening bracket that is still waiting to close
        this.openBrackets = new MyStack();
        // this queue holds brackets that went wrong but may still be referred to
        this.errorQueue = new MyQueue();
        // this queue holds closing brackets that match nothing at all
        this.extraQueue = new MyQueue();
        // no file has been parsed yet
        this.result = null;
    }

    /**
     * Parses the file at the given path.
     *
     * @param filePath  the path of the text file to check;
     *                  must not be {@code null}
     * @return the problems found, in the order they occur in the file
     * @throws NullPointerException if {@code filePath} is {@code null}
     * @throws IOException          if the file cannot be opened or read
     */
    public ParseResult parseFile( String filePath ) throws NullPointerException, IOException
    {
        // there is nothing to open without a path
        if( filePath == null )
        {
            throw new NullPointerException( "A file path is required." );
        }

        // open the file for reading and make sure it is closed again afterwards
        try( BufferedReader reader = new BufferedReader( new FileReader( filePath ) ) )
        {
            // hand the open file to the reader based parse method
            return parse( reader, filePath );
        }
    }

    /**
     * Parses text taken from any {@link Reader}, which makes the parser easy
     * to drive from a test as well as from a file.
     *
     * @param source      the text to check; must not be {@code null}
     * @param sourceName  the name to record in the results, usually the file
     *                    name
     * @return the problems found, in the order they occur in the text
     * @throws NullPointerException if {@code source} is {@code null}
     * @throws IOException          if the text cannot be read
     */
    public ParseResult parse( Reader source, String sourceName ) throws NullPointerException,
                                                                        IOException
    {
        // there is nothing to read without a source
        if( source == null )
        {
            throw new NullPointerException( "A source of text is required." );
        }

        // start from a clean stack, clean queues and empty results
        reset( sourceName );

        // wrap the source so it can be read a whole line at a time
        BufferedReader reader = ( source instanceof BufferedReader )
                ? (BufferedReader) source
                : new BufferedReader( source );

        // line numbers shown to the user start at 1, not 0
        int lineNumber = 0;
        // holds each line as it is read
        String line;

        // read until the reader runs out of lines
        while( ( line = reader.readLine() ) != null )
        {
            // this is the next line of the file
            lineNumber++;
            // look at every bracket on it
            parseLine( line, lineNumber );
        }

        // deal with whatever is still on the stack and in the queues
        finish();

        // put the problems into the order they appear in the file
        result.sortByPosition();

        // hand the finished results to the caller
        return result;
    }

    /**
     * Parses an array of lines, which is the easiest way to check text that
     * is already in memory.
     *
     * @param lines       the lines to check, first line first;
     *                    must not be {@code null}
     * @param sourceName  the name to record in the results
     * @return the problems found, in the order they occur in the text
     * @throws NullPointerException if {@code lines} is {@code null}
     */
    public ParseResult parseLines( String[] lines, String sourceName )
            throws NullPointerException
    {
        // there is nothing to check without any lines
        if( lines == null )
        {
            throw new NullPointerException( "An array of lines is required." );
        }

        // start from a clean stack, clean queues and empty results
        reset( sourceName );

        // walk the lines in order, numbering them from 1
        for( int i = 0; i < lines.length; i++ )
        {
            // a null entry is treated as a blank line rather than a crash
            parseLine( lines[i] == null ? "" : lines[i], i + 1 );
        }

        // deal with whatever is still on the stack and in the queues
        finish();

        // put the problems into the order they appear in the text
        result.sortByPosition();

        // hand the finished results to the caller
        return result;
    }

    /**
     * Looks at every character of one line and handles the brackets among
     * them.
     *
     * @param line        the text of the line, without its line break
     * @param lineNumber  the 1-based number of this line in the file
     */
    private void parseLine( String line, int lineNumber )
    {
        // walk the line from left to right, one character at a time
        for( int i = 0; i < line.length(); i++ )
        {
            // the character currently being looked at
            char symbol = line.charAt( i );
            // columns shown to the user start at 1, not 0
            int column = i + 1;

            if( BracketToken.isOpening( symbol ) )
            {
                // an opening bracket simply waits on the stack for its partner
                openBrackets.push( new BracketToken( symbol, lineNumber, column, false ).encode() );
            }
            else if( BracketToken.isClosing( symbol ) )
            {
                // a closing bracket needs the full set of rules
                handleClosingBracket( symbol, lineNumber, column );
            }
            // every other character is not a bracket, so it is ignored
        }
    }

    /**
     * Applies the closing bracket rules of Kitty's Parser Algorithm to one
     * closing bracket.
     *
     * @param symbol      the closing bracket that was read
     * @param lineNumber  the 1-based line it was found on
     * @param column      the 1-based column it was found at
     */
    private void handleClosingBracket( char symbol, int lineNumber, int column )
    {
        // the usual case: this bracket closes the one on top of the stack
        if( !openBrackets.isEmpty()
                && BracketToken.matches( BracketToken.decode( openBrackets.peek() ).getSymbol(),
                                         symbol ) )
        {
            // the pair is complete, so the opening bracket can leave the stack
            openBrackets.pop();
            return;
        }

        // this bracket may belong to an opening bracket that was already reported
        String errorHead = peekQuietly( errorQueue );

        if( errorHead != null
                && BracketToken.matches( BracketToken.decode( errorHead ).getSymbol(), symbol ) )
        {
            // the problem was reported when the opening bracket was popped, so drop it
            dequeueQuietly( errorQueue );
            return;
        }

        // nothing is open at all, so this closing bracket is on its own
        if( openBrackets.isEmpty() )
        {
            // park it in the error queue, it is dealt with at the end of the file
            errorQueue.enqueue( new BracketToken( symbol, lineNumber, column, false ).encode() );
            return;
        }

        // something is open, so look deeper down the stack for a partner
        if( stackHasOpenerFor( symbol ) )
        {
            // pop brackets off until the partner is reached
            while( !openBrackets.isEmpty() )
            {
                // take the next bracket off the top of the stack
                BracketToken popped = BracketToken.decode( openBrackets.pop() );

                // reaching the partner means this closing bracket is now satisfied
                if( BracketToken.matches( popped.getSymbol(), symbol ) )
                {
                    break;
                }

                // anything above the partner was skipped over, which is a nesting error
                report( popped, ErrorType.MISMATCHED_BRACKET );
                // keep it in the error queue in case a later closing bracket refers to it
                errorQueue.enqueue( popped.asReported().encode() );
            }
        }
        else
        {
            // no opening bracket of this kind exists anywhere, so it is simply extra
            extraQueue.enqueue( new BracketToken( symbol, lineNumber, column, false ).encode() );
        }
    }

    /**
     * Deals with everything still held once the end of the file is reached.
     * <p>
     * Anything left on the stack never closed, so it joins the error queue.
     * The two queues are then emptied against each other: a matching pair
     * cancels out because the brackets were present but out of order, and
     * everything else becomes an error.
     * </p>
     */
    private void finish()
    {
        // every opening bracket still waiting never received its partner
        while( !openBrackets.isEmpty() )
        {
            errorQueue.enqueue( openBrackets.pop() );
        }

        // compare the heads of the two queues while both still hold something
        while( !errorQueue.isEmpty() && !extraQueue.isEmpty() )
        {
            // look at the front of each queue without removing anything yet
            BracketToken errorHead = BracketToken.decode( peekQuietly( errorQueue ) );
            BracketToken extraHead = BracketToken.decode( peekQuietly( extraQueue ) );

            if( errorHead.isReported() )
            {
                // this one is already in the results, so just take it out of the way
                dequeueQuietly( errorQueue );
            }
            else if( BracketToken.matches( errorHead.getSymbol(), extraHead.getSymbol() ) )
            {
                // the two cancel out, so neither of them is reported
                dequeueQuietly( errorQueue );
                dequeueQuietly( extraQueue );
            }
            else
            {
                // they do not belong together, so the error queue head is a problem
                report( errorHead, typeOf( errorHead ) );
                dequeueQuietly( errorQueue );
            }
        }

        // whatever is left in the error queue is reported unless it already was
        while( !errorQueue.isEmpty() )
        {
            BracketToken remaining = BracketToken.decode( dequeueQuietly( errorQueue ) );

            if( !remaining.isReported() )
            {
                report( remaining, typeOf( remaining ) );
            }
        }

        // every closing bracket left in the extras queue is one too many
        while( !extraQueue.isEmpty() )
        {
            BracketToken remaining = BracketToken.decode( dequeueQuietly( extraQueue ) );
            report( remaining, ErrorType.EXTRA_CLOSING_BRACKET );
        }
    }

    /**
     * Works out which kind of problem a leftover bracket represents.
     *
     * @param token  the bracket being reported
     * @return {@link ErrorType#MISSING_CLOSING_BRACKET} for an opening
     *         bracket, {@link ErrorType#EXTRA_CLOSING_BRACKET} otherwise
     */
    private ErrorType typeOf( BracketToken token )
    {
        // an opening bracket that is still waiting never got its partner
        if( BracketToken.isOpening( token.getSymbol() ) )
        {
            return ErrorType.MISSING_CLOSING_BRACKET;
        }

        // a closing bracket that is still waiting had no partner to begin with
        return ErrorType.EXTRA_CLOSING_BRACKET;
    }

    /**
     * Searches the stack for an opening bracket that would be closed by the
     * given closing bracket.
     *
     * @param closing  the closing bracket to find a partner for
     * @return {@code true} if a matching opening bracket is somewhere on the
     *         stack
     */
    private boolean stackHasOpenerFor( char closing )
    {
        // walk the stack from the bottom up without disturbing it
        Iterator walker = openBrackets.iterator();

        while( walker.hasNext() )
        {
            // rebuild the next bracket so its symbol can be compared
            BracketToken token = BracketToken.decode( walker.next() );

            // a single match anywhere in the stack is enough
            if( BracketToken.matches( token.getSymbol(), closing ) )
            {
                return true;
            }
        }

        // nothing in the stack could ever be closed by this bracket
        return false;
    }

    /**
     * Removes the front element of a queue and returns it, treating an empty
     * queue as nothing rather than as a failure.
     *
     * @param queue  the queue to take an element from
     * @return the element removed, or {@code null} if the queue was empty
     */
    private String dequeueQuietly( QueueADT queue )
    {
        // taking from an empty queue would throw, so check first
        if( queue.isEmpty() )
        {
            return null;
        }

        try
        {
            // remove and return the element at the front
            return queue.dequeue();
        }
        catch( EmptyQueueException e )
        {
            // the emptiness check above makes this impossible, treat it as nothing
            return null;
        }
    }

    /**
     * Looks at the front element of a queue without removing it, treating an
     * empty queue as nothing rather than as a failure.
     *
     * @param queue  the queue to look at
     * @return the element at the front, or {@code null} if the queue is empty
     */
    private String peekQuietly( QueueADT queue )
    {
        // looking into an empty queue would throw, so check first
        if( queue.isEmpty() )
        {
            return null;
        }

        try
        {
            // return the element at the front, leaving the queue as it was
            return queue.peek();
        }
        catch( EmptyQueueException e )
        {
            // the emptiness check above makes this impossible, treat it as nothing
            return null;
        }
    }

    /**
     * Records one bracket in the results.
     *
     * @param token  the bracket that is in trouble
     * @param type   the kind of trouble it is in
     */
    private void report( BracketToken token, ErrorType type )
    {
        // turn the bracket and the reason into an entry the report can print
        result.addError( new ParseError( token.getLine(), token.getColumn(),
                                         token.getSymbol(), type ) );
    }

    /**
     * Empties the stack and both queues and starts a fresh set of results, so
     * that one parser object can be used for several files in turn.
     *
     * @param sourceName  the name to record in the new set of results
     */
    private void reset( String sourceName )
    {
        // throw away any opening brackets left over from a previous file
        openBrackets.clear();
        // throw away any problems left over from a previous file
        errorQueue.dequeueAll();
        // throw away any extra closing brackets left over from a previous file
        extraQueue.dequeueAll();
        // start collecting results for the new file
        result = new ParseResult( sourceName );
    }
}

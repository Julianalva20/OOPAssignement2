package unitTests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.StringReader;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import parser.BracketParser;
import parser.ErrorType;
import parser.ParseError;
import parser.ParseResult;

/**
 * Tests for {@link BracketParser}.
 * <p>
 * The tests cover the three situations the parser has to get right: text
 * whose brackets are correctly paired and nested, text whose brackets are
 * nested in the wrong order or are missing or extra, and pairs of brackets
 * that open on one line and close on another.
 * </p>
 */
public class BracketParserTest
{
    /** The parser under test, rebuilt before each test. */
    private BracketParser parser;

    /**
     * Creates a fresh parser before each test so that no test can be
     * affected by the one before it.
     *
     * @throws Exception if the parser cannot be created
     */
    @Before
    public void setUp() throws Exception
    {
        // every test starts with a parser that has seen nothing yet
        parser = new BracketParser();
    }

    /**
     * Releases the parser after each test.
     *
     * @throws Exception if clean up fails
     */
    @After
    public void tearDown() throws Exception
    {
        // let go of the parser so each test stands on its own
        parser = null;
    }

    // -----------------------------------------------------------------------
    // Correctly formed text
    // -----------------------------------------------------------------------

    /**
     * Text with no brackets at all is correctly formed.
     */
    @Test
    public void testTextWithoutBracketsHasNoErrors()
    {
        // parse a line that contains no bracket of any kind
        ParseResult result = parser.parseLines( new String[] { "int x = 5;" }, "none.txt" );

        // nothing in that line can be wrong, so there must be no errors
        assertFalse( "Text without brackets should not report errors.", result.hasErrors() );
        assertEquals( 0, result.getErrorCount() );
    }

    /**
     * Each of the four accepted bracket pairs is recognised on its own.
     */
    @Test
    public void testEachBracketPairIsAccepted()
    {
        // all four kinds of bracket, each opened and closed in turn
        ParseResult result = parser.parseLines( new String[] { "() {} [] <>" }, "pairs.txt" );

        // every bracket has its partner, so the line is correctly formed
        assertFalse( "All four pairs should be accepted.", result.hasErrors() );
    }

    /**
     * Brackets nested inside one another in the correct order are accepted.
     */
    @Test
    public void testCorrectNestingHasNoErrors()
    {
        // the examples of correct nesting given in the assignment
        ParseResult result = parser.parseLines( new String[] { "( [ ] )", "{ [ ( ) ] }" },
                                                "nested.txt" );

        // correct nesting is not an error
        assertFalse( "Correct nesting should not report errors.", result.hasErrors() );
    }

    /**
     * Characters that are not brackets are ignored, even when they sit
     * between brackets.
     */
    @Test
    public void testNonBracketCharactersAreIgnored()
    {
        // a realistic line of code with plenty of other punctuation in it
        ParseResult result = parser.parseLines(
                new String[] { "printf( \"Hello, World! 100%%\\n\" );" }, "hello.txt" );

        // only the brackets matter, and those are paired
        assertFalse( "Characters that are not brackets should be ignored.",
                     result.hasErrors() );
    }

    // -----------------------------------------------------------------------
    // Incorrect nesting
    // -----------------------------------------------------------------------

    /**
     * {@code ( [ ) ]} crosses two pairs over each other and is incorrect.
     */
    @Test
    public void testCrossedBracketsAreReported()
    {
        // the first example of incorrect nesting given in the assignment
        ParseResult result = parser.parseLines( new String[] { "( [ ) ]" }, "crossed.txt" );

        // the crossed pair has to be reported
        assertTrue( "Crossed brackets should be reported.", result.hasErrors() );
        assertEquals( 1, result.getErrorCount() );

        // the bracket at fault is the square bracket that was skipped over
        ParseError error = result.getError( 0 );
        assertEquals( '[', error.getSymbol() );
        assertEquals( 1, error.getLine() );
        assertEquals( ErrorType.MISMATCHED_BRACKET, error.getType() );
    }

    /**
     * <code>{ [ ( ] ) }</code> nests the inner pairs in the wrong order and is
     * incorrect.
     */
    @Test
    public void testDeeplyCrossedBracketsAreReported()
    {
        // the second example of incorrect nesting given in the assignment
        ParseResult result = parser.parseLines( new String[] { "{ [ ( ] ) }" }, "crossed2.txt" );

        // the round bracket is the one that is out of place
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '(', result.getError( 0 ).getSymbol() );
        assertEquals( ErrorType.MISMATCHED_BRACKET, result.getError( 0 ).getType() );
    }

    /**
     * An opening bracket that is never closed inside the block it belongs to
     * is reported against the line it was opened on.
     * <p>
     * The closing brace of the block arrives while the round bracket is still
     * open, so the round bracket was skipped over and the problem counts as a
     * nesting error rather than a plain missing bracket.
     * </p>
     */
    @Test
    public void testUnclosedBracketInsideABlockIsReported()
    {
        // a round bracket is opened on line 2 and never closed
        ParseResult result = parser.parseLines( new String[] { "int main()", "{ foo( ;", "}" },
                                                "missing.txt" );

        // the unclosed bracket is reported against its own line
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '(', result.getError( 0 ).getSymbol() );
        assertEquals( 2, result.getError( 0 ).getLine() );
        assertEquals( ErrorType.MISMATCHED_BRACKET, result.getError( 0 ).getType() );
    }

    /**
     * An opening bracket still waiting when the end of the file is reached is
     * reported as missing its closing bracket.
     */
    @Test
    public void testMissingClosingBracketAtEndOfFileIsReported()
    {
        // the round bracket opened on line 1 is never closed anywhere
        ParseResult result = parser.parseLines( new String[] { "foo( a;", "bar b;" },
                                                "eof.txt" );

        // the bracket is reported against its own line as a missing partner
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '(', result.getError( 0 ).getSymbol() );
        assertEquals( 1, result.getError( 0 ).getLine() );
        assertEquals( ErrorType.MISSING_CLOSING_BRACKET, result.getError( 0 ).getType() );
    }

    /**
     * A closing bracket with nothing open in front of it is reported as
     * extra.
     */
    @Test
    public void testExtraClosingBracketIsReported()
    {
        // the second round bracket closes something that was never opened
        ParseResult result = parser.parseLines( new String[] { "foo( a ) )" }, "extra.txt" );

        // the stray bracket is reported as one too many
        assertEquals( 1, result.getErrorCount() );
        assertEquals( ')', result.getError( 0 ).getSymbol() );
        assertEquals( ErrorType.EXTRA_CLOSING_BRACKET, result.getError( 0 ).getType() );
    }

    /**
     * A doubled opening bracket leaves one of the two unclosed.
     */
    @Test
    public void testDoubledOpeningBracketIsReported()
    {
        // two square brackets are opened but only one is closed
        ParseResult result = parser.parseLines( new String[] { "arr[[0]" }, "doubled.txt" );

        // exactly one bracket is left over
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '[', result.getError( 0 ).getSymbol() );
    }

    /**
     * A closing bracket of a kind that was never opened is extra, even when
     * other brackets are open at the time.
     */
    @Test
    public void testClosingBracketOfUnopenedKindIsExtra()
    {
        // a curly brace closes although only a round bracket is open
        ParseResult result = parser.parseLines( new String[] { "( } )" }, "unopened.txt" );

        // the curly brace is the bracket that does not belong
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '}', result.getError( 0 ).getSymbol() );
        assertEquals( ErrorType.EXTRA_CLOSING_BRACKET, result.getError( 0 ).getType() );
    }

    // -----------------------------------------------------------------------
    // Brackets that span several lines
    // -----------------------------------------------------------------------

    /**
     * A pair that opens on one line and closes on a later line is correct.
     */
    @Test
    public void testPairSpanningSeveralLinesIsAccepted()
    {
        // a block opens on line 1 and closes three lines later
        ParseResult result = parser.parseLines(
                new String[] { "int main()", "{", "    return 0;", "}" }, "block.txt" );

        // spanning lines is perfectly normal and not an error
        assertFalse( "A pair spanning lines should be accepted.", result.hasErrors() );
    }

    /**
     * Brackets nested across many lines are matched correctly.
     */
    @Test
    public void testNestedPairsSpanningSeveralLinesAreAccepted()
    {
        // three levels of nesting, each opening and closing on a different line
        ParseResult result = parser.parseLines( new String[] { "{", "  [", "    (", "    )",
                                                               "  ]", "}" },
                                                "deep.txt" );

        // every bracket finds its partner, just on a later line
        assertFalse( "Nesting across lines should be accepted.", result.hasErrors() );
    }

    /**
     * A bracket left open several lines earlier is reported against the line
     * it was opened on, not against the end of the file.
     */
    @Test
    public void testUnclosedBracketReportsItsOwnLine()
    {
        // the curly brace opened on line 2 is never closed
        ParseResult result = parser.parseLines( new String[] { "int main()", "{",
                                                               "    return 0;" },
                                                "unclosed.txt" );

        // the error belongs to line 2, where the brace was opened
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '{', result.getError( 0 ).getSymbol() );
        assertEquals( 2, result.getError( 0 ).getLine() );
    }

    /**
     * Brackets that cross a line break are still recognised as crossed.
     */
    @Test
    public void testCrossedBracketsAcrossLinesAreReported()
    {
        // the square bracket opens on line 2 but the round bracket closes first
        ParseResult result = parser.parseLines( new String[] { "(", "  [", ")", "]" },
                                                "crossedLines.txt" );

        // the square bracket on line 2 is the one out of order
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '[', result.getError( 0 ).getSymbol() );
        assertEquals( 2, result.getError( 0 ).getLine() );
    }

    // -----------------------------------------------------------------------
    // Ordering and general behaviour of the results
    // -----------------------------------------------------------------------

    /**
     * Errors are handed over in the order they occur in the file, which is
     * what the reporting code needs.
     */
    @Test
    public void testErrorsAreReportedInFileOrder()
    {
        // three separate problems, spread over lines 1, 3 and 5
        ParseResult result = parser.parseLines( new String[] { ")", "ok", "(", "ok", "]" },
                                                "order.txt" );

        // all three problems are found
        assertEquals( 3, result.getErrorCount() );

        // and they come back with their line numbers increasing
        int previousLine = 0;

        for( ParseError error : result.getErrors() )
        {
            assertTrue( "Errors should be in file order.",
                        error.getLine() >= previousLine );
            previousLine = error.getLine();
        }
    }

    /**
     * The results remember which file they came from.
     */
    @Test
    public void testResultKeepsTheFileName()
    {
        // parse anything at all, giving a name for the source
        ParseResult result = parser.parseLines( new String[] { "()" }, "sample.txt" );

        // the name comes back unchanged for the reporting code to print
        assertEquals( "sample.txt", result.getFileName() );
    }

    /**
     * One parser object can check several sources in turn without the first
     * one affecting the second.
     */
    @Test
    public void testParserCanBeReused()
    {
        // the first source is deliberately broken
        ParseResult first = parser.parseLines( new String[] { "(" }, "first.txt" );
        assertTrue( "The first source should report an error.", first.hasErrors() );

        // the second source is correct and must not inherit the leftovers
        ParseResult second = parser.parseLines( new String[] { "()" }, "second.txt" );
        assertFalse( "The second source should start from a clean slate.",
                     second.hasErrors() );
    }

    /**
     * Reading from a {@link java.io.Reader} gives the same answer as reading
     * from an array of lines.
     *
     * @throws IOException if the text cannot be read
     */
    @Test
    public void testParsingFromAReader() throws IOException
    {
        // the same broken text, this time supplied as a stream of characters
        StringReader source = new StringReader( "int main()\n{\n    return 0;\n" );
        ParseResult result = parser.parse( source, "reader.txt" );

        // the unclosed brace is found just as it is when parsing lines
        assertEquals( 1, result.getErrorCount() );
        assertEquals( '{', result.getError( 0 ).getSymbol() );
        assertEquals( 2, result.getError( 0 ).getLine() );
    }

    /**
     * Every error carries a message the reporting code can print as it
     * stands.
     */
    @Test
    public void testErrorMessageNamesTheLineAndBracket()
    {
        // one stray closing bracket on the first line
        ParseResult result = parser.parseLines( new String[] { ")" }, "message.txt" );

        // the message has to say which line and which bracket
        String message = result.getError( 0 ).getMessage();
        assertTrue( "The message should name the line.", message.contains( "Line 1" ) );
        assertTrue( "The message should quote the bracket.", message.contains( ")" ) );
    }
}

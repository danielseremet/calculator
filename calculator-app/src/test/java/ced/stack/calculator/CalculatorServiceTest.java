package ced.stack.calculator;

import ced.stack.calculator.service.CalculatorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CalculatorServiceTest {

    private final CalculatorService calculator = new CalculatorService();

    // ---------------------------------------------------------------- basics

    @Nested
    @DisplayName("Basic operations")
    class BasicOperations {

        @ParameterizedTest(name = "{0} = {1}")
        @CsvSource(delimiter = '|', value = {
                "1+2       | 3",
                "5-3       | 2",
                "4*3       | 12",
                "8/2       | 4",
                "3-5       | -2",
                "0*5       | 0",
                "0/5       | 0",
                "42        | 42",
        })
        void singleOperation(String expression, String expected) {
            assertResult(expected, expression);
        }
    }

    // ------------------------------------------------------------ precedence

    @Nested
    @DisplayName("Operator precedence and associativity")
    class Precedence {

        @ParameterizedTest(name = "{0} = {1}")
        @CsvSource(delimiter = '|', value = {
                "2+3*4         | 14",      // * before +
                "10-2*3        | 4",       // * before -
                "2+3*4-6/2     | 11",
                "8/4/2         | 1",       // left to right, NOT 8/(4/2)=4
                "100-50-25     | 25",      // left to right, NOT 100-(50-25)=75
                "2*3/4         | 1.5",
                "1+2/3+4*(54-3)| 205.6666666666667",
        })
        void precedence(String expression, String expected) {
            assertResult(expected, expression);
        }
    }

    // ------------------------------------------------------------ brackets

    @Nested
    @DisplayName("Parentheses")
    class Parentheses {

        @ParameterizedTest(name = "{0} = {1}")
        @CsvSource(delimiter = '|', value = {
                "(1+2)*3           | 9",
                "2*(3+4)           | 14",
                "(1+2)*(3+4)       | 21",     // two separate groups (breaks naive outer-bracket stripping)
                "((2+3))*4         | 20",     // double brackets
                "1+((2-3)*4)       | -3",     // nested
                "1+(2*(3-4)+5)     | 4",      // nested with operator before inner group
                "((((5))))         | 5",      // only brackets around a number
                "(7)               | 7",
                "1+(11+18)*20+2    | 583",
        })
        void brackets(String expression, String expected) {
            assertResult(expected, expression);
        }
    }

    // ------------------------------------------------------------ negatives

    @Nested
    @DisplayName("Negative numbers and signs")
    class Negatives {

        @ParameterizedTest(name = "{0} = {1}")
        @CsvSource(delimiter = '|', value = {
                "-1+2                    | 1",       // leading minus applies to 1 only, not to (1+2)
                "-5+3                    | -2",
                "-7                      | -7",
                "(-2)+5                  | 3",
                "2*(-3)+10               | 4",       // negative intermediate result, then +
                "(-3)*(-3)               | 9",
                "10-(-5)                 | 15",      // minus minus
                "(-2)/(11+18)*20+2       | 0.6206896551724138",
                "-1/(11+18)*20+2         | 1.310344827586207",
                "1+(11+18)*(-20)/(-2)    | 291",
                "5-10+3                  | -2",      // result goes negative mid-way, then back
        })
        void negatives(String expression, String expected) {
            assertResult(expected, expression);
        }
    }

    // ------------------------------------------------------------ decimals

    @Nested
    @DisplayName("Decimals and precision")
    class Decimals {

        @ParameterizedTest(name = "{0} = {1}")
        @CsvSource(delimiter = '|', value = {
                "7/2          | 3.5",     // integer division would give 3
                "1/(11+18)*20+2 | 2.689655172413793",
                "10/4         | 2.5",
                "1/3          | 0.3333333333333333",
                "1.5*2        | 3",
                "0.1+0.2      | 0.3",     // double would give 0.30000000000000004
                "100/3*3      | 100",
        })
        void decimals(String expression, String expected) {
            assertResult(expected, expression);
        }

        @Test
        @DisplayName("Large numbers do not overflow (beyond long range)")
        void largeNumbers() {
            assertResult("9999999999800000000001", "99999999999*99999999999");
        }
    }

    // ------------------------------------------------------------ whitespace

    @Nested
    @DisplayName("Whitespace")
    class Whitespace {

        @ParameterizedTest(name = "\"{0}\" = {1}")
        @CsvSource(delimiter = '|', value = {
                "' 1 + 2 '                     | 3",
                "'1 + (2 -3)'                  | 0",
                "'1 + (11 + 18) * 20 + 2'      | 583",
                "'(  -2 ) /  ( 11+18 ) *20+2'  | 0.6206896551724138",
        })
        void whitespaceIsIgnored(String expression, String expected) {
            assertResult(expected, expression);
        }
    }

    // ------------------------------------------------------------ invalid

    @Nested
    @DisplayName("Invalid input is rejected")
    class InvalidInput {

        @ParameterizedTest(name = "\"{0}\" is rejected")
        @NullAndEmptySource
        @ValueSource(strings = {
                "   ",          // only whitespace
                "abc",          // letters
                "1+a",
                "2%3",          // unsupported operator
                "1,5",          // comma instead of dot
                "1++2",         // double operator
                "1+",           // trailing operator
                "*3",           // leading * or /
                "/3",
                "1..2",         // malformed number
                "(1+2",         // unclosed bracket
                "1+2)",         // unopened bracket
                ")(",
                "()",           // empty brackets
        })
        void invalidExpression(String expression) {
            assertRejected(expression);
        }

        @ParameterizedTest(name = "\"{0}\" is rejected (division by zero)")
        @ValueSource(strings = {"1/0", "1/(2-2)", "0/0", "5/(3*0)"})
        void divisionByZero(String expression) {
            assertRejected(expression);
        }
    }

    // ================================================================ helpers

    /** Passes if the result is numerically equal to expected (relative tolerance 1e-12). */
    private void assertResult(String expected, String expression) {
        String actual;
        try {
            actual = calculator.calculate(expression);
        } catch (Exception e) {
            fail("\"" + expression + "\" threw " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return;
        }

        BigDecimal actualNumber;
        try {
            actualNumber = new BigDecimal(actual.trim());
        } catch (NumberFormatException | NullPointerException e) {
            fail("\"" + expression + "\" returned a non-number: \"" + actual + "\" (expected " + expected + ")");
            return;
        }

        BigDecimal expectedNumber = new BigDecimal(expected);
        BigDecimal diff = actualNumber.subtract(expectedNumber).abs();
        BigDecimal tolerance = expectedNumber.abs().max(BigDecimal.ONE)
                .multiply(new BigDecimal("1e-12"), MathContext.DECIMAL64);

        assertTrue(diff.compareTo(tolerance) <= 0,
                "\"" + expression + "\": expected " + expected + " but was " + actual);
    }

    /** Passes if the service throws OR returns something that is not a number. */
    private void assertRejected(String expression) {
        String actual;
        try {
            actual = calculator.calculate(expression);
        } catch (Exception e) {
            return;   // rejected by exception → OK
        }

        if (actual == null) return;   // nothing returned → treat as rejected
        try {
            new BigDecimal(actual.trim());
            fail("\"" + expression + "\" should be rejected but returned the number " + actual);
        } catch (NumberFormatException e) {
            // non-numeric response like "Error: ..." → OK
        }
    }

    @Test
    @DisplayName("Sanity: the helper itself compares numerically")
    void helperSanity() {
        assertEquals(0, new BigDecimal("3.0").compareTo(new BigDecimal("3")));
    }
}

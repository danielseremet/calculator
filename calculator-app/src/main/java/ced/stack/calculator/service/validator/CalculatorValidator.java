package ced.stack.calculator.service.validator;

public class CalculatorValidator {

    public static final String INVALID_CHARACTERS_IN_EXPRESSION = "Invalid characters in expression";
    public static final String INVALID_BRACKET_PLACEMENT = "Invalid bracket placement";
    public static final String EXPRESSION_CANNOT_HAVE_TWO_IN_A_ROW = "Invalid operator use, expression cannot have two in a row";
    public static final String DIVISION_BY_0_IS_IMPOSSIBLE = "Division by 0 is impossible";
    public static final String INVALID_OPERATOR_USE = "Invalid operator use";

    private CalculatorValidator() {
    }

    public static void validate(String initExpression) {
        if (!initExpression.matches("[0-9+\\-*/().\\s]+")) {
            throw new IllegalArgumentException(INVALID_CHARACTERS_IN_EXPRESSION);
        }
        validateBrackets(initExpression);
        validateOneOperatorInARow(initExpression);
        validateDivideByZero(initExpression);
        validateOperators(initExpression);
    }

    public static void validateDivideByZero(String initExpression) {
        if (initExpression.contains("/0")) {
           throw new IllegalArgumentException(DIVISION_BY_0_IS_IMPOSSIBLE);
        }
    }

    private static void validateBrackets(String expression) {
        if (!expression.contains("(") && !expression.contains(")")) {
            return;
        }
        int open = 0;
        for (char c : expression.toCharArray()) {
            if (c == '(') {
                open++;
            }
            if (c == ')') {
                if (open <= 0) {
                    throw new IllegalArgumentException(INVALID_BRACKET_PLACEMENT);
                } else {
                    open--;
                }
            }
        }
        if (open > 0) {
            throw new IllegalArgumentException(INVALID_BRACKET_PLACEMENT);
        }
    }

    private static void validateOperators(String expression) {
        if (expression.endsWith("+") || expression.endsWith("-") ||expression.endsWith("/") ||expression.endsWith("*")) {
            throw new IllegalArgumentException(INVALID_OPERATOR_USE);
        }
    }

    private static void validateOneOperatorInARow(String expression) {
        int operators = 0;
        for (char c : expression.toCharArray()) {
            if (c == '+' || c == '-' || c == '/' || c == '*') {
               operators++;
            } else {
                operators = 0;
            }
            if (operators > 1) {
                throw new IllegalArgumentException(EXPRESSION_CANNOT_HAVE_TWO_IN_A_ROW);
            }
        }
    }
}

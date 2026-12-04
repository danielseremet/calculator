package ced.stack.calculator.service;

import ced.stack.calculator.service.validator.CalculatorValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CalculatorService {

    private static final Logger log = LoggerFactory.getLogger(CalculatorService.class);

    public String calculate(String expression) {
        expression = expression.replace(" ", "");
        try {
            CalculatorValidator.validate(expression);
            List<String> resolved = arrangeAndSimplify(expression)
                    .stream().map(this::resolveBrackets).toList();
            resolved = calculatePriorityFirst(resolved, expression);
            return calcList(resolved, false);
        } catch (Exception e) {
            return "Could not complete your request, reason: " + e.getMessage();
        }
    }

    public String resolveBrackets(String ptExpression) {
        log.info("Resolving Brackets: {}", ptExpression);
        if (ptExpression.contains("(")) {
            String initOperator = "";
            if (ptExpression.substring(0, 1).matches("[+\\-*/]")) {
                initOperator = ptExpression.substring(0, 1);
                ptExpression = ptExpression.substring(1);
            }
            ptExpression = ptExpression.replaceFirst("\\((.*)\\)", "$1");
            List<String> result = new ArrayList<>(arrangeAndSimplify(ptExpression).stream()
                    .map(this::resolveBrackets).toList());
            result = calculatePriorityFirst(result, ptExpression);

            result.set(result.indexOf(result.getFirst()), initOperator + result.getFirst());
            log.info("rezolved = {}", result.getFirst());

            String resolved = initOperator.isEmpty() ?
                    calcList(result, false) :
                    calcList(result, true);

            CalculatorValidator.validateDivideByZero(resolved);
            return resolved;
        }
        return ptExpression;
    }

    public List<String> calculatePriorityFirst(List<String> operations, String initialExpression) {
        if (!initialExpression.contains("*") && !initialExpression.contains("/")) {
            return operations;
        }
        log.info("Calculating The priority expressions first");
        List<String> resolved = new ArrayList<>();
        operations.forEach(op -> {
            if (op.substring(0, 1).matches("[*/]")) {
                String last = resolved.getLast();
                String ex = operations.indexOf(op) == 1 ?
                        calc(last, op) :
                        calculateKeepSign(last, op);
                resolved.set(resolved.indexOf(last), ex);
            } else {
                resolved.add(op);
            }
        });
        return resolved;
    }

    public String calcList(List<String> operations, boolean keepSign) {
        String result = operations.getFirst();
        for (int i = 1; i < operations.size(); ++i) {
            result = keepSign ?
                    calculateKeepSign(result, operations.get(i)) :
                    calc(result, operations.get(i));
        }
        return result;
    }

    public String calculateKeepSign(String first, String second) {
        String firstOperator = first.substring(0, 1).matches("[+\\-*/]") ?
                String.valueOf(first.charAt(0)) : "";
        if (first.substring(0, 1).matches("[+\\-*/]")) {
            first = first.substring(1);
        }
        return firstOperator + calc(first, second);
    }

    public String calc(String first, String second) {
        double result = 0;
        try {
            char operator = second.charAt(0);
            log.info("raw input {} {} {}", first, operator, second);
            Double firstNumber = Double.valueOf(first);
            Double secondNumber = Double.valueOf(second.substring(1));
            log.info("Calculating {} {} {}", firstNumber, operator, secondNumber);
            switch (operator) {
                case '+' -> result = firstNumber + secondNumber;
                case '-' -> result = firstNumber - secondNumber;
                case '*' -> result = firstNumber * secondNumber;
                case '/' -> result = firstNumber / secondNumber;
                default -> throw new IllegalArgumentException("No such operator");
            }
        } catch (NumberFormatException e) {
            log.info("Conversion to integer failed with : {}", e.getMessage());
        }
        return String.valueOf(result);
    }

    public List<String> arrangeAndSimplify(String initExpression) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        StringBuilder current = new StringBuilder();
        for (char c : initExpression.toCharArray()) {
            if (c == '(') {
                depth++;
                current.append(c);
                continue;
            }
            if (c == '+' || c == '-' || c == '/' || c == '*') {
                if(depth == 0 && !current.isEmpty()) {
                    result.add(current.toString());
                    current.setLength(0);
                }
                current.append(c);
                continue;
            }
            if (c == ')') {
                depth--;
                current.append(c);
                continue;
            }
            current.append(c);
        }
        if(!current.isEmpty()) {
            result.add(current.toString());
        }
        log.info("from expression {}, resolved {}", initExpression, result);
        return result;
    }
}

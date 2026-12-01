package ced.stack.calculator.web.rest;

import ced.stack.calculator.service.CalculatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Stack;

@RestController
@RequestMapping("/calc")
public class CalculatorResource {

    private final CalculatorService calculatorService;

    public CalculatorResource(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @GetMapping("")
    public ResponseEntity<String> calculate(@RequestParam String request) {
        return ResponseEntity.ok(calculatorService.calculate(request));
    }
}

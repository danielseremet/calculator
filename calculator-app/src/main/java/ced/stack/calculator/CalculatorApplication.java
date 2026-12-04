package ced.stack.calculator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "ced.stack")
public class CalculatorApplication {

    static void main(String[] args) {
        SpringApplication.run(CalculatorApplication.class, args);
    }

}

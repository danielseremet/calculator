package ced.stack.recreation.recreate.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RecreationController {

    @GetMapping("/recreate")
    public String recreate() {
        return "recreation";
    }

}

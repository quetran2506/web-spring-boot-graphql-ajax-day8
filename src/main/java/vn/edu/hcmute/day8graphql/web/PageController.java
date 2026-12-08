package vn.edu.hcmute.day8graphql.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping({"/", "/home"})
    public String home() { return "home"; }

    @GetMapping("/admin")
    public String admin() { return "admin"; }
}

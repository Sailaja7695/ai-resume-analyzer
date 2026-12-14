package com.example.ai_resume_analyzer;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
	 @GetMapping("/")
	    public String home() {
	        return "index";
	    }
}

package com.project.finwise.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/hello-word")
public class helloword {

    @GetMapping()
    public String helloWord() {
        String test = System.getenv("test");
        System.out.println("test type: " + test.getClass());
        return test != null ? test : "not correct";
    }

}
 
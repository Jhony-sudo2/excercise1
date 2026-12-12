package com.sa.excercise1.students.fictures.create.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/student") 
public class CreateStudent {
    
    @PostMapping 
    public void create(){
        
    }
}

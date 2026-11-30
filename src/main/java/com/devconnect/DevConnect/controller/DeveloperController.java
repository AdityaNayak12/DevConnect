package com.devconnect.DevConnect.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;

@RequestMapping("/api/v1/developers")
@RestController
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService){
        this.developerService = developerService;
    }

    @GetMapping("")
    public List<Developer> getDevelopers(){
        return developerService.getAllDevelopers();
    }

    //Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable Long id){
        Developer developer = developerService.getDeveloperById(id);
        if(developer==null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(developer);
    }

    //Query Params
    @GetMapping("/search")
    public ResponseEntity<List<Developer>> getDevelopersBySkills(
        @RequestParam(required = false) String skill,
        @RequestParam(required = false) String name,
        @RequestParam(defaultValue = "0") int count
    ){
        return ResponseEntity.ok(developerService.getDevelopersBySkills(skill));
    }

    @PostMapping
    public ResponseEntity<Developer> addDeveloper(@RequestBody Developer developer){
        Developer newDeveloper = developerService.addDeveloper(developer);
        if(newDeveloper == null){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);
        
    }

    @PutMapping("/{id}")
    public ResponseEntity<Developer> replaceDeveloper(@PathVariable Long id, @RequestBody Developer developer){
        Developer newDeveloper = developerService.replaceDeveloper(id, developer);
        if(newDeveloper == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(newDeveloper);
        
    }
}
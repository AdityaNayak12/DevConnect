package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Project{
    private Long id;
    private Long developerId;
    private String title;
    private String description;
    private ArrayList<String> techStack;
    private String githubUrl;
    private String deployedUrl;
    private LocalDateTime createdAt;


    public Project(){
        createdAt = LocalDateTime.now();
    }

    public Project(Long id, String title, String description,String githubUrl, String deployedUrl){
        this.id = id;
        this.title = title;
        this.description = description;
        this.techStack = new ArrayList<>();
        this.githubUrl = githubUrl;
        this.deployedUrl = deployedUrl;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeveloperId() {
        return developerId;
    }
    
    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }
    
    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }    

    public void setTechStack(ArrayList<String> techStack) {
        this.techStack = techStack;
    }

    public void addTechStack(String stack){
        if(this.techStack == null){
            techStack = new ArrayList<>();
        }
        this.techStack.add(stack);
    }

    
    public ArrayList<String> getTechStack() {
        return techStack;
    }
    
    public String getGithubUrl(){
        return githubUrl;
    }

    public void setGithubUrl(String ghUrl){
        this.githubUrl = ghUrl;
    }

    public String getDeployedUrl(){
        return deployedUrl;
    }

    public void setDeployedUrl(String deployUrl){
        this.deployedUrl = deployUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
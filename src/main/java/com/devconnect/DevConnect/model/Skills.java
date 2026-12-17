package com.devconnect.DevConnect.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "skills")
public class Skills {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "skill_id")
	private Long skillId;

	@Column(name = "name", nullable = false, unique = true)
	private String name;

	@Column(name = "category", nullable = false)
	private String category;

	@ManyToMany(mappedBy = "skills")
	@JsonIgnore
	private List<Developer> developers = new ArrayList<>();

	@ManyToMany(mappedBy = "techStack")
	@JsonIgnore
	private List<Project> projects = new ArrayList<>();

	public Skills() {
	}

	public Skills(Long skillId, String name, String category) {
		this.skillId = skillId;
		this.name = name;
		this.category = category;
	}

	public Long getSkillId() {
		return skillId;
	}

	public void setSkillId(Long skillId) {
		this.skillId = skillId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public List<Developer> getDevelopers() {
		return developers;
	}

	public void setDevelopers(List<Developer> developers) {
		this.developers = developers;
	}

	public List<Project> getProjects() {
		return projects;
	}

	public void setProjects(List<Project> projects) {
		this.projects = projects;
	}

}

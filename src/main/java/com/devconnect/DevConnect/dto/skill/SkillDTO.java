package com.devconnect.DevConnect.dto.skill;

import com.devconnect.DevConnect.model.Skills;

public class SkillDTO {

    private Long skillId;
    private String name;
    private String category;

    public SkillDTO() {
    }

    public SkillDTO(Long skillId, String name, String category) {
        this.skillId = skillId;
        this.name = name;
        this.category = category;
    }

    public static SkillDTO fromEntity(Skills skill) {
        if (skill == null) {
            return null;
        }
        return new SkillDTO(skill.getSkillId(), skill.getName(), skill.getCategory());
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
}

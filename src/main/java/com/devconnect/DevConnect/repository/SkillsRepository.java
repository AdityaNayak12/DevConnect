package com.devconnect.DevConnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Skills;

@Repository
public interface SkillsRepository extends JpaRepository<Skills, Long> {

    Optional<Skills> findByNameIgnoreCase(String name);

}

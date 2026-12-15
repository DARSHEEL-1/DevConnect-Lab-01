package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN p.skills s
            WHERE LOWER(s.name) = LOWER(:skill)
            """)
    List<Project> findBySkillOrTechStack(@Param("skill") String skill);

    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN p.members m
            WHERE p.owner.id = :developerId
               OR m.developer.id = :developerId
            """)
    List<Project> findByDeveloperInvolvement(@Param("developerId") Long developerId);
}

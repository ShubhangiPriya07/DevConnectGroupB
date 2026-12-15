package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    @Query("SELECT DISTINCT p FROM Project p WHERE p.owner.developerId = :developerId")
    List<Project> findByOwnerDeveloperId(@Param("developerId") Long developerId);

    @Query("SELECT p FROM Project p WHERE p.owner.developerId = :developerId " +
            "AND LOWER(p.title) = LOWER(:title)")
    Optional<Project> findByOwnerDeveloperIdAndTitleIgnoreCase(
            @Param("developerId") Long developerId,
            @Param("title") String title);
}

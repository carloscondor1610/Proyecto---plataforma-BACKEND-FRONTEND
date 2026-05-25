package com.company.project.repository;

import com.company.project.domain.Project;
import com.company.project.domain.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    @Query("""
            select distinct p from Project p
            join p.members m
            where m.user.id = :userId
              and p.deleted = false
              and (:status is null or p.status = :status)
              and lower(p.name) like lower(concat('%', :query, '%'))
            order by p.updatedAt desc
            """)
    List<Project> findVisibleProjects(
            @Param("userId") UUID userId,
            @Param("query") String query,
            @Param("status") ProjectStatus status
    );
}
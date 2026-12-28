package com.tracker.repository;
import com.tracker.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByCode(String code);
    List<Project> findAllByOrderByNameAsc();
    @Query("select distinct p from Project p join p.members m where m.id = :uid order by p.name")
    List<Project> findByMember(@Param("uid") Long uid);
}

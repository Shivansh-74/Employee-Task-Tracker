package com.tracker.repository;
import com.tracker.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @Query("select t from Task t join fetch t.project left join fetch t.assignedTo order by t.assignedAt desc")
    List<Task> findAllFull();

    @Query("select t from Task t join fetch t.project left join fetch t.assignedTo where t.assignedTo.id = :uid order by t.assignedAt desc")
    List<Task> findByUser(@Param("uid") Long uid);

    @Query("select t from Task t join fetch t.project left join fetch t.assignedTo where t.project.id = :pid order by t.assignedAt desc")
    List<Task> findByProject(@Param("pid") Long pid);
}

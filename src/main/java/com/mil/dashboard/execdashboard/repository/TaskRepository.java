package com.mil.dashboard.execdashboard.repository;

import com.mil.dashboard.execdashboard.entity.Command;
import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t.id FROM Task t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :fragment, '%'))")
    List<Long> findTaskIdsByTitleContaining(@Param("fragment") String fragment);

    List<Task> findByAssignedTo(Employee employee);

    List<Task> findByCommandOrderByDueDateAsc(Command command);

    List<Task> findByCreatedBy_Id(Long creatorId);

    List<Task> findByAssignedTo_Id(Long assigneeId);

    @Query("SELECT t FROM Task t JOIN t.createdBy cb WHERE t.command.id = :cmdId AND cb.rank.level < :viewerLevel")
    List<Task> findLeadershipVisibleInCommand(@Param("cmdId") Long cmdId, @Param("viewerLevel") int viewerLevel);
}

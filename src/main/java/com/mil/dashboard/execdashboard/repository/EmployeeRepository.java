package com.mil.dashboard.execdashboard.repository;

import com.mil.dashboard.execdashboard.entity.Command;
import com.mil.dashboard.execdashboard.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByAppUserUsername(String username);

    List<Employee> findByCommandOrderByFullNameAsc(Command command);

    List<Employee> findAllByOrderByFullNameAsc();

    @Query("SELECT e.id FROM Employee e JOIN e.rank r WHERE "
            + "LOWER(CONCAT(CONCAT(r.abbreviation, ' '), e.fullName)) LIKE LOWER(CONCAT('%', :fragment, '%')) OR "
            + "LOWER(e.fullName) LIKE LOWER(CONCAT('%', :fragment, '%')) OR "
            + "LOWER(r.abbreviation) LIKE LOWER(CONCAT('%', :fragment, '%'))")
    List<Long> findIdsByRankOrNameContaining(@Param("fragment") String fragment);

    @Query("SELECT DISTINCT e FROM Employee e LEFT JOIN FETCH e.rank WHERE e.id IN :ids")
    List<Employee> findAllByIdInWithRank(@Param("ids") Collection<Long> ids);
}


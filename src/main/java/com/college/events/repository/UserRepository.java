package com.college.events.repository;

import com.college.events.entity.Role;
import com.college.events.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByRole(Role role);

    long countByRole(Role role);

    @Query("""
            select u from User u
            where lower(u.name) like lower(concat('%', :q, '%'))
               or lower(u.email) like lower(concat('%', :q, '%'))
               or lower(coalesce(u.rollNumber, '')) like lower(concat('%', :q, '%'))
            order by u.role asc, u.name asc
            """)
    List<User> search(@Param("q") String q);
}

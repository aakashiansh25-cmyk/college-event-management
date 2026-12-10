package com.college.events.repository;

import com.college.events.entity.Category;
import com.college.events.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    /** Category is optional (null = all); q is a title keyword ("" = all). */
    @Query("""
            select e from Event e
            where (:category is null or e.category = :category)
              and lower(e.title) like lower(concat('%', :q, '%'))
            order by e.startDateTime asc
            """)
    List<Event> search(@Param("category") Category category, @Param("q") String q);

    /** Locks the event row so two students can't grab the last seat at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    List<Event> findAllByOrderByStartDateTimeDesc();

    long countByCancelledFalseAndStartDateTimeAfter(LocalDateTime now);

    List<Event> findTop5ByCancelledFalseAndStartDateTimeAfterOrderByStartDateTimeAsc(LocalDateTime now);
}

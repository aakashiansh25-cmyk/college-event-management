package com.college.events.repository;

import com.college.events.entity.Event;
import com.college.events.entity.Registration;
import com.college.events.entity.RegistrationStatus;
import com.college.events.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    Optional<Registration> findByUserAndEvent(User user, Event event);

    long countByEventAndStatus(Event event, RegistrationStatus status);

    long countByStatus(RegistrationStatus status);

    List<Registration> findByEventAndStatusOrderByRegisteredAtAsc(Event event, RegistrationStatus status);

    List<Registration> findByUserAndStatusOrderByEventStartDateTimeAsc(User user, RegistrationStatus status);

    /** Rows of [eventId, activeRegistrationCount] for every event that has registrations. */
    @Query("""
            select r.event.id, count(r) from Registration r
            where r.status = com.college.events.entity.RegistrationStatus.REGISTERED
            group by r.event.id
            """)
    List<Object[]> countActiveByEvent();

    @Modifying
    @Query("delete from Registration r where r.event = :event")
    void deleteByEvent(@Param("event") Event event);
}

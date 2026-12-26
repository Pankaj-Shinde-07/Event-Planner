package com.eventplanner.repository;

import com.eventplanner.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    @Query("select e from Event e left join fetch e.user left join fetch e.theme left join fetch e.booking order by e.eventDate asc")
    List<Event> findAllForList();

    @Query("select e from Event e left join fetch e.user left join fetch e.theme left join fetch e.booking where e.user.id = :userId order by e.eventDate asc")
    List<Event> findByUserIdForList(@Param("userId") Long userId);

    @Query("select distinct e from Event e left join fetch e.user left join fetch e.theme " +
            "left join fetch e.decorations d left join fetch d.item left join fetch e.booking b left join fetch b.assignedDecorator where e.id = :id")
    Optional<Event> findWithDetailsById(@Param("id") Long id);
}

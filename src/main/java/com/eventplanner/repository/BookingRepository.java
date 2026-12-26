package com.eventplanner.repository;

import com.eventplanner.entity.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    @Query("select b from Booking b join fetch b.event e left join fetch e.theme left join fetch e.user left join fetch b.assignedDecorator order by b.bookingDate desc")
    List<Booking> findAllForList();

    @Query("select b from Booking b join fetch b.event e left join fetch e.theme left join fetch e.user left join fetch b.assignedDecorator where e.user.id = :userId order by b.bookingDate desc")
    List<Booking> findByUserIdForList(@Param("userId") Long userId);

    @Query("select b from Booking b join fetch b.event e left join fetch e.user left join fetch b.assignedDecorator where b.id = :id")
    Optional<Booking> findWithEventAndUserById(@Param("id") Long id);

    @Query("select b from Booking b join fetch b.event e left join fetch e.theme left join fetch e.user left join fetch b.assignedDecorator where b.assignedDecorator.id = :decoratorId order by b.bookingDate desc")
    List<Booking> findByDecoratorIdForList(@Param("decoratorId") Long decoratorId);

    Optional<Booking> findByEventId(Long eventId);
}

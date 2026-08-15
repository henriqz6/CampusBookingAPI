package br.com.henrique.campusbooking.booking;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface ReservationRepository extends JpaRepository<Reservation,Long>{
    @Query("select count(r) from Reservation r where r.room.id=:roomId and r.status in :statuses and r.startsAt < :endsAt and r.endsAt > :startsAt and (:excludeId is null or r.id<>:excludeId)") long countOverlaps(@Param("roomId")Long roomId,@Param("startsAt")LocalDateTime startsAt,@Param("endsAt")LocalDateTime endsAt,@Param("statuses")Collection<ReservationStatus> statuses,@Param("excludeId")Long excludeId);
    @Query("select count(r) from Reservation r where r.requester.id=:userId and r.status in :statuses and r.startsAt>:now") long countFuture(@Param("userId")Long userId,@Param("statuses")Collection<ReservationStatus> statuses,@Param("now")LocalDateTime now);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Reservation r join fetch r.room join fetch r.requester where r.id=:id") Optional<Reservation> findLocked(@Param("id")Long id);
    @EntityGraph(attributePaths={"room","room.building","requester"}) Page<Reservation> findByRequesterId(Long requesterId,Pageable pageable);
    @EntityGraph(attributePaths={"room","room.building","requester"}) Page<Reservation> findByStatus(ReservationStatus status,Pageable pageable);
    @EntityGraph(attributePaths={"room","room.building","requester"}) Page<Reservation> findAll(Pageable pageable);
    @EntityGraph(attributePaths={"room","room.building","requester"}) Optional<Reservation> findDetailedById(Long id);
    @Query("select r from Reservation r join fetch r.room rm join fetch rm.building join fetch r.requester where r.status=br.com.henrique.campusbooking.booking.ReservationStatus.APPROVED and r.startsAt<:end and r.endsAt>:start order by rm.name,r.startsAt") List<Reservation> approvedInPeriod(@Param("start")LocalDateTime start,@Param("end")LocalDateTime end);
}

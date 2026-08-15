package br.com.henrique.campusbooking.booking;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface ReservationEventRepository extends JpaRepository<ReservationEvent,Long>{ @EntityGraph(attributePaths="actor") List<ReservationEvent> findByReservationIdOrderByCreatedAt(Long reservationId); }

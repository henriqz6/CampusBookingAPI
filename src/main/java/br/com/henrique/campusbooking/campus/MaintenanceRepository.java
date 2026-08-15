package br.com.henrique.campusbooking.campus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;
public interface MaintenanceRepository extends JpaRepository<MaintenanceBlock, Long> {
    @Query("select count(m) > 0 from MaintenanceBlock m where m.room.id=:roomId and m.startsAt < :endsAt and m.endsAt > :startsAt") boolean overlaps(@Param("roomId") Long roomId, @Param("startsAt") LocalDateTime startsAt, @Param("endsAt") LocalDateTime endsAt);
    List<MaintenanceBlock> findByRoomIdAndEndsAtAfterOrderByStartsAt(Long roomId, LocalDateTime after);
}

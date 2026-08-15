package br.com.henrique.campusbooking.campus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek;
import java.util.*;
public interface OperatingHourRepository extends JpaRepository<OperatingHour, Long> { Optional<OperatingHour> findByRoomIdAndDayOfWeek(Long roomId, DayOfWeek day); List<OperatingHour> findByRoomIdOrderByDayOfWeek(Long roomId); void deleteByRoomId(Long roomId); }

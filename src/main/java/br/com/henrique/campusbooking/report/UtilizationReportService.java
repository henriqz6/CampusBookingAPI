package br.com.henrique.campusbooking.report;

import br.com.henrique.campusbooking.booking.*;
import br.com.henrique.campusbooking.campus.*;
import br.com.henrique.campusbooking.common.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class UtilizationReportService {
    private final RoomRepository rooms;private final OperatingHourRepository operatingHours;private final ReservationRepository reservations;
    public record RoomUtilization(Long roomId,String room,String building,long reservationCount,long reservedMinutes,long availableMinutes,double utilizationPercent){}
    public record UtilizationReport(LocalDate start,LocalDate end,Instant generatedAt,List<RoomUtilization> rooms){}
    @Transactional(readOnly=true) public UtilizationReport generate(LocalDate start,LocalDate end){validate(start,end);LocalDateTime from=start.atStartOfDay();LocalDateTime until=end.plusDays(1).atStartOfDay();Map<Long,List<Reservation>> byRoom=new HashMap<>();reservations.approvedInPeriod(from,until).forEach(r->byRoom.computeIfAbsent(r.getRoom().getId(),ignored->new ArrayList<>()).add(r));List<RoomUtilization> rows=rooms.findAll().stream().filter(Room::isActive).map(room->{List<Reservation> roomReservations=byRoom.getOrDefault(room.getId(),List.of());long reserved=roomReservations.stream().mapToLong(r->overlapMinutes(r.getStartsAt(),r.getEndsAt(),from,until)).sum();long available=availableMinutes(room.getId(),start,end);double percent=available==0?0:Math.round((reserved*10000.0/available))/100.0;return new RoomUtilization(room.getId(),room.getName()+" ("+room.getCode()+")",room.getBuilding().getName(),roomReservations.size(),reserved,available,Math.min(percent,100));}).sorted(Comparator.comparing(RoomUtilization::building).thenComparing(RoomUtilization::room)).toList();return new UtilizationReport(start,end,Instant.now(),rows);}
    public byte[] csv(LocalDate start,LocalDate end){UtilizationReport report=generate(start,end);StringBuilder csv=new StringBuilder("roomId,sala,predio,reservas,minutosReservados,minutosDisponiveis,utilizacaoPercentual\n");report.rooms().forEach(r->csv.append(r.roomId()).append(',').append(quote(r.room())).append(',').append(quote(r.building())).append(',').append(r.reservationCount()).append(',').append(r.reservedMinutes()).append(',').append(r.availableMinutes()).append(',').append(String.format(Locale.US,"%.2f",r.utilizationPercent())).append('\n'));return csv.toString().getBytes(StandardCharsets.UTF_8);}
    private long availableMinutes(Long roomId,LocalDate start,LocalDate end){Map<DayOfWeek,OperatingHour> schedule=new EnumMap<>(DayOfWeek.class);operatingHours.findByRoomIdOrderByDayOfWeek(roomId).forEach(h->schedule.put(h.getDayOfWeek(),h));long total=0;for(LocalDate date=start;!date.isAfter(end);date=date.plusDays(1)){OperatingHour h=schedule.get(date.getDayOfWeek());if(h!=null)total+=Duration.between(h.getOpensAt(),h.getClosesAt()).toMinutes();}return total;}
    private long overlapMinutes(LocalDateTime start,LocalDateTime end,LocalDateTime rangeStart,LocalDateTime rangeEnd){LocalDateTime effectiveStart=start.isAfter(rangeStart)?start:rangeStart;LocalDateTime effectiveEnd=end.isBefore(rangeEnd)?end:rangeEnd;return Math.max(0,Duration.between(effectiveStart,effectiveEnd).toMinutes());}
    private void validate(LocalDate start,LocalDate end){if(start==null||end==null||end.isBefore(start))throw new BusinessException("INVALID_REPORT_PERIOD","Período do relatório inválido");if(start.plusDays(366).isBefore(end))throw new BusinessException("REPORT_PERIOD_TOO_LONG","O relatório deve abranger no máximo 366 dias");}
    private String quote(String value){return '"'+value.replace("\"","\"\"")+'"';}
}

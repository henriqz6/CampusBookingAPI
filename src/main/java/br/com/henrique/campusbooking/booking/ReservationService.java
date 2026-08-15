package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.campus.*;
import br.com.henrique.campusbooking.campus.CampusDtos.RoomResponse;
import br.com.henrique.campusbooking.common.*;
import br.com.henrique.campusbooking.config.BookingProperties;
import br.com.henrique.campusbooking.security.UserPrincipal;
import br.com.henrique.campusbooking.user.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import static br.com.henrique.campusbooking.booking.BookingDtos.*;

@Service @RequiredArgsConstructor
public class ReservationService {
    private static final List<ReservationStatus> BLOCKING=List.of(ReservationStatus.PENDING,ReservationStatus.APPROVED);
    private final ReservationRepository reservations;private final ReservationEventRepository events;private final RoomRepository rooms;private final OperatingHourRepository hours;private final MaintenanceRepository maintenance;private final UserRepository users;private final BookingProperties properties;private final Clock clock;

    @Transactional public ReservationResponse request(ReservationRequest request,UserPrincipal principal){
        BookingPolicy.validateInterval(request.startsAt(),request.endsAt(),clock,properties.maxDaysAhead());
        Room room=rooms.findLockedById(request.roomId()).orElseThrow(()->new NotFoundException("ROOM_NOT_FOUND","Sala não encontrada"));
        if(!room.isActive()||!room.getBuilding().isActive())throw new BusinessException("ROOM_INACTIVE","A sala não está disponível para reservas");
        validateRoomWindow(room,request.startsAt(),request.endsAt());
        AppUser requester=user(principal.id());
        BookingPolicy.validateFutureLimit(reservations.countFuture(requester.getId(),BLOCKING,LocalDateTime.now(clock)),properties.maxFutureReservations());
        if(reservations.countOverlaps(room.getId(),request.startsAt(),request.endsAt(),BLOCKING,null)>0)throw new ConflictException("ROOM_TIME_CONFLICT","A sala já possui uma solicitação ou reserva neste horário");
        Reservation reservation=new Reservation();reservation.setRoom(room);reservation.setRequester(requester);reservation.setStartsAt(request.startsAt());reservation.setEndsAt(request.endsAt());reservation.setPurpose(request.purpose().trim());reservation.setStatus(ReservationStatus.PENDING);reservations.save(reservation);record(reservation,requester,ReservationAction.REQUESTED,"Solicitação criada");return ReservationResponse.of(reservation);
    }

    @Transactional public ReservationResponse approve(Long id,DecisionRequest request,UserPrincipal principal){Reservation reservation=locked(id);if(!BookingPolicy.canApprove(principal.role()))throw new BusinessException("APPROVAL_FORBIDDEN","Somente professor ou administrador pode aprovar",HttpStatus.FORBIDDEN);requirePending(reservation);rooms.findLockedById(reservation.getRoom().getId()).orElseThrow();validateRoomWindow(reservation.getRoom(),reservation.getStartsAt(),reservation.getEndsAt());if(reservations.countOverlaps(reservation.getRoom().getId(),reservation.getStartsAt(),reservation.getEndsAt(),List.of(ReservationStatus.APPROVED),reservation.getId())>0)throw new ConflictException("ROOM_TIME_CONFLICT","Outra reserva foi aprovada para este horário");reservation.setStatus(ReservationStatus.APPROVED);record(reservation,user(principal.id()),ReservationAction.APPROVED,request.reason().trim());return ReservationResponse.of(reservation);}
    @Transactional public ReservationResponse reject(Long id,DecisionRequest request,UserPrincipal principal){Reservation reservation=locked(id);if(!BookingPolicy.canApprove(principal.role()))throw new BusinessException("REJECTION_FORBIDDEN","Somente professor ou administrador pode rejeitar",HttpStatus.FORBIDDEN);requirePending(reservation);reservation.setStatus(ReservationStatus.REJECTED);record(reservation,user(principal.id()),ReservationAction.REJECTED,request.reason().trim());return ReservationResponse.of(reservation);}
    @Transactional public ReservationResponse cancel(Long id,DecisionRequest request,UserPrincipal principal){Reservation reservation=locked(id);if(principal.role()!=Role.ADMIN&&!reservation.getRequester().getId().equals(principal.id()))throw new BusinessException("CANCELLATION_FORBIDDEN","Somente o solicitante ou administrador pode cancelar",HttpStatus.FORBIDDEN);if(reservation.getStatus()!=ReservationStatus.PENDING&&reservation.getStatus()!=ReservationStatus.APPROVED)throw new BusinessException("INVALID_RESERVATION_STATUS","A reserva não pode mais ser cancelada");if(reservation.getEndsAt().isBefore(LocalDateTime.now(clock)))throw new BusinessException("RESERVATION_FINISHED","Reserva já encerrada");reservation.setStatus(ReservationStatus.CANCELLED);record(reservation,user(principal.id()),ReservationAction.CANCELLED,request.reason().trim());return ReservationResponse.of(reservation);}

    @Transactional(readOnly=true) public AvailabilityResponse availability(LocalDateTime start,LocalDateTime end,int capacity,Long buildingId,String resourceCode){BookingPolicy.validateInterval(start,end,clock,properties.maxDaysAhead());List<RoomResponse> available=rooms.availabilityCandidates(capacity,buildingId,blankToNull(resourceCode)).stream().filter(room->isAvailable(room,start,end)).map(RoomResponse::of).toList();return new AvailabilityResponse(start,end,available,available.size());}
    @Transactional(readOnly=true) public Page<ReservationResponse> list(ReservationStatus status,UserPrincipal principal,Pageable pageable){Page<Reservation> page;if(principal.role()==Role.STUDENT)page=reservations.findByRequesterId(principal.id(),pageable);else if(status!=null)page=reservations.findByStatus(status,pageable);else page=reservations.findAll(pageable);return page.map(ReservationResponse::of);}
    @Transactional(readOnly=true) public ReservationResponse get(Long id,UserPrincipal principal){Reservation r=reservations.findDetailedById(id).orElseThrow(()->new NotFoundException("RESERVATION_NOT_FOUND","Reserva não encontrada"));if(principal.role()==Role.STUDENT&&!r.getRequester().getId().equals(principal.id()))throw new BusinessException("RESERVATION_FORBIDDEN","Você não pode acessar esta reserva",HttpStatus.FORBIDDEN);return ReservationResponse.of(r);}
    @Transactional(readOnly=true) public List<HistoryResponse> history(Long id,UserPrincipal principal){get(id,principal);return events.findByReservationIdOrderByCreatedAt(id).stream().map(HistoryResponse::of).toList();}

    private boolean isAvailable(Room room,LocalDateTime start,LocalDateTime end){try{validateRoomWindow(room,start,end);return reservations.countOverlaps(room.getId(),start,end,BLOCKING,null)==0;}catch(ApiException ex){return false;}}
    private void validateRoomWindow(Room room,LocalDateTime start,LocalDateTime end){OperatingHour operating=hours.findByRoomIdAndDayOfWeek(room.getId(),start.getDayOfWeek()).orElseThrow(()->new BusinessException("ROOM_CLOSED","A sala não funciona neste dia"));BookingPolicy.validateOperatingHours(start,end,operating.getOpensAt(),operating.getClosesAt());if(maintenance.overlaps(room.getId(),start,end))throw new BusinessException("MAINTENANCE_CONFLICT","A sala está bloqueada para manutenção");}
    private void requirePending(Reservation reservation){if(reservation.getStatus()!=ReservationStatus.PENDING)throw new BusinessException("INVALID_RESERVATION_STATUS","Somente solicitação pendente pode receber esta decisão");}
    private Reservation locked(Long id){return reservations.findLocked(id).orElseThrow(()->new NotFoundException("RESERVATION_NOT_FOUND","Reserva não encontrada"));}
    private AppUser user(Long id){return users.findById(id).orElseThrow(()->new NotFoundException("USER_NOT_FOUND","Usuário não encontrado"));}
    private void record(Reservation reservation,AppUser actor,ReservationAction action,String reason){ReservationEvent event=new ReservationEvent();event.setReservation(reservation);event.setActor(actor);event.setAction(action);event.setReason(reason);events.save(event);}
    private String blankToNull(String value){return value==null||value.isBlank()?null:value.trim();}
}

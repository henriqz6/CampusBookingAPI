package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.campus.CampusDtos.RoomResponse;
import br.com.henrique.campusbooking.user.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class BookingDtos {
    private BookingDtos(){}
    public record ReservationRequest(@NotNull @Schema(example="1") Long roomId,@NotNull @Schema(example="2026-09-14T10:00:00") LocalDateTime startsAt,@NotNull @Schema(example="2026-09-14T11:30:00") LocalDateTime endsAt,@NotBlank @Size(max=300) @Schema(example="Reunião do projeto integrador") String purpose){}
    public record DecisionRequest(@NotBlank @Size(max=500) @Schema(example="Atividade acadêmica confirmada") String reason){}
    public record UserSummary(Long id,String name,String email,Role role){}
    public record ReservationResponse(Long id,RoomResponse room,UserSummary requester,LocalDateTime startsAt,LocalDateTime endsAt,String purpose,ReservationStatus status,Instant createdAt){public static ReservationResponse of(Reservation r){return new ReservationResponse(r.getId(),RoomResponse.of(r.getRoom()),new UserSummary(r.getRequester().getId(),r.getRequester().getName(),r.getRequester().getEmail(),r.getRequester().getRole()),r.getStartsAt(),r.getEndsAt(),r.getPurpose(),r.getStatus(),r.getCreatedAt());}}
    public record HistoryResponse(Long id,ReservationAction action,UserSummary actor,String reason,Instant createdAt){public static HistoryResponse of(ReservationEvent e){return new HistoryResponse(e.getId(),e.getAction(),new UserSummary(e.getActor().getId(),e.getActor().getName(),e.getActor().getEmail(),e.getActor().getRole()),e.getReason(),e.getCreatedAt());}}
    public record AvailabilityResponse(LocalDateTime startsAt,LocalDateTime endsAt,List<RoomResponse> rooms,int total){}
}

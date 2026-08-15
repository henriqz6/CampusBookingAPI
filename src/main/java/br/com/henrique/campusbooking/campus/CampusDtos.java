package br.com.henrique.campusbooking.campus;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class CampusDtos {
    private CampusDtos() {}
    public record BuildingRequest(@NotBlank @Size(max=20) String code, @NotBlank @Size(max=120) String name, @NotBlank @Size(max=240) String address, Boolean active) {}
    public record BuildingResponse(Long id, String code, String name, String address, boolean active) { public static BuildingResponse of(Building b) { return new BuildingResponse(b.getId(),b.getCode(),b.getName(),b.getAddress(),b.isActive()); } }
    public record ResourceRequest(@NotBlank @Size(max=40) String code, @NotBlank @Size(max=100) String name, @Size(max=300) String description, Boolean active) {}
    public record ResourceResponse(Long id,String code,String name,String description,boolean active) { public static ResourceResponse of(Resource r){return new ResourceResponse(r.getId(),r.getCode(),r.getName(),r.getDescription(),r.isActive());} }
    public record RoomRequest(@NotNull Long buildingId,@NotBlank @Size(max=30) String code,@NotBlank @Size(max=120) String name,@NotNull RoomType type,@Min(1) @Max(1000) int capacity,Boolean active,Set<Long> resourceIds) {}
    public record RoomResponse(Long id,BuildingResponse building,String code,String name,RoomType type,int capacity,boolean active,Set<ResourceResponse> resources) { public static RoomResponse of(Room r){return new RoomResponse(r.getId(),BuildingResponse.of(r.getBuilding()),r.getCode(),r.getName(),r.getType(),r.getCapacity(),r.isActive(),r.getResources().stream().map(ResourceResponse::of).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new)));} }
    public record OperatingHourRequest(@NotNull DayOfWeek dayOfWeek,@NotNull LocalTime opensAt,@NotNull LocalTime closesAt) {}
    public record OperatingHourResponse(Long id,DayOfWeek dayOfWeek,LocalTime opensAt,LocalTime closesAt) { public static OperatingHourResponse of(OperatingHour h){return new OperatingHourResponse(h.getId(),h.getDayOfWeek(),h.getOpensAt(),h.getClosesAt());} }
    public record MaintenanceRequest(@NotNull LocalDateTime startsAt,@NotNull LocalDateTime endsAt,@NotBlank @Size(max=300) String reason) {}
    public record MaintenanceResponse(Long id,Long roomId,LocalDateTime startsAt,LocalDateTime endsAt,String reason){public static MaintenanceResponse of(MaintenanceBlock m){return new MaintenanceResponse(m.getId(),m.getRoom().getId(),m.getStartsAt(),m.getEndsAt(),m.getReason());}}
}

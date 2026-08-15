package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.campus.Room;
import br.com.henrique.campusbooking.user.AppUser;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity @Table(name="reservations", indexes={@Index(name="idx_reservation_room_period",columnList="room_id,starts_at,ends_at,status"),@Index(name="idx_reservation_requester_status",columnList="requester_id,status,starts_at")})
@Getter @Setter @NoArgsConstructor
public class Reservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="room_id") private Room room;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="requester_id") private AppUser requester;
    @Column(name="starts_at",nullable=false) private LocalDateTime startsAt;
    @Column(name="ends_at",nullable=false) private LocalDateTime endsAt;
    @Column(nullable=false,length=300) private String purpose;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ReservationStatus status=ReservationStatus.PENDING;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
    @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
    @Version private long version;
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
}

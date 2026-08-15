package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.user.AppUser;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity @Table(name="reservation_events",indexes=@Index(name="idx_event_reservation_created",columnList="reservation_id,created_at"))
@Getter @Setter @NoArgsConstructor
public class ReservationEvent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reservation_id") private Reservation reservation;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="actor_id") private AppUser actor;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ReservationAction action;
    @Column(length=500) private String reason;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
}

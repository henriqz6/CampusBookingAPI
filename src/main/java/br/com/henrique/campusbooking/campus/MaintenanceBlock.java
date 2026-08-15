package br.com.henrique.campusbooking.campus;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity @Table(name="maintenance_blocks", indexes=@Index(name="idx_maintenance_room_period", columnList="room_id,starts_at,ends_at"))
@Getter @Setter @NoArgsConstructor
public class MaintenanceBlock {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="room_id") private Room room;
    @Column(name="starts_at", nullable=false) private LocalDateTime startsAt;
    @Column(name="ends_at", nullable=false) private LocalDateTime endsAt;
    @Column(nullable=false, length=300) private String reason;
}

package br.com.henrique.campusbooking.campus;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity @Table(name="operating_hours", uniqueConstraints=@UniqueConstraint(name="uk_room_weekday", columnNames={"room_id","day_of_week"}))
@Getter @Setter @NoArgsConstructor
public class OperatingHour {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="room_id") private Room room;
    @Enumerated(EnumType.STRING) @Column(name="day_of_week", nullable=false, length=12) private DayOfWeek dayOfWeek;
    @Column(name="opens_at", nullable=false) private LocalTime opensAt;
    @Column(name="closes_at", nullable=false) private LocalTime closesAt;
}

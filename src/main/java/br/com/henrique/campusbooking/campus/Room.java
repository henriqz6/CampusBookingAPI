package br.com.henrique.campusbooking.campus;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity @Table(name="rooms", uniqueConstraints=@UniqueConstraint(name="uk_room_building_code", columnNames={"building_id","code"}), indexes=@Index(name="idx_room_capacity_active", columnList="capacity,active"))
@Getter @Setter @NoArgsConstructor
public class Room {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="building_id") private Building building;
    @Column(nullable=false, length=30) private String code;
    @Column(nullable=false, length=120) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private RoomType type;
    @Column(nullable=false) private int capacity;
    @Column(nullable=false) private boolean active = true;
    @ManyToMany
    @JoinTable(name="room_resources", joinColumns=@JoinColumn(name="room_id"), inverseJoinColumns=@JoinColumn(name="resource_id"))
    private Set<Resource> resources = new LinkedHashSet<>();
    @Version private long version;
}

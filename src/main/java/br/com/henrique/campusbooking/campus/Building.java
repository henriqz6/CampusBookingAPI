package br.com.henrique.campusbooking.campus;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="buildings") @Getter @Setter @NoArgsConstructor
public class Building {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=20) private String code;
    @Column(nullable=false, length=120) private String name;
    @Column(nullable=false, length=240) private String address;
    @Column(nullable=false) private boolean active = true;
}

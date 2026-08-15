package br.com.henrique.campusbooking.campus;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="resources") @Getter @Setter @NoArgsConstructor
public class Resource {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=40) private String code;
    @Column(nullable=false, length=100) private String name;
    @Column(length=300) private String description;
    @Column(nullable=false) private boolean active = true;
}

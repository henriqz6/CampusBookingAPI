package br.com.henrique.campusbooking.campus;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BuildingRepository extends JpaRepository<Building, Long> { boolean existsByCodeIgnoreCase(String code); }

package br.com.henrique.campusbooking.campus;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ResourceRepository extends JpaRepository<Resource, Long> { boolean existsByCodeIgnoreCase(String code); }

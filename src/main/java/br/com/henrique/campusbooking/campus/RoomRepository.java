package br.com.henrique.campusbooking.campus;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface RoomRepository extends JpaRepository<Room, Long> {
    @EntityGraph(attributePaths={"building","resources"})
    @Query("select distinct r from Room r where (:search = '' or lower(r.name) like lower(concat('%',:search,'%')) or lower(r.code) like lower(concat('%',:search,'%'))) and (:buildingId is null or r.building.id=:buildingId) and (:minCapacity is null or r.capacity>=:minCapacity) and (:active is null or r.active=:active)")
    Page<Room> search(@Param("search") String search, @Param("buildingId") Long buildingId, @Param("minCapacity") Integer minCapacity, @Param("active") Boolean active, Pageable pageable);
    @EntityGraph(attributePaths={"building","resources"})
    @Query("select distinct r from Room r left join r.resources x where r.active=true and r.capacity>=:capacity and (:buildingId is null or r.building.id=:buildingId) and (:resourceCode is null or (upper(x.code)=upper(:resourceCode) and x.active=true)) order by r.name")
    List<Room> availabilityCandidates(@Param("capacity")int capacity,@Param("buildingId")Long buildingId,@Param("resourceCode")String resourceCode);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Room r where r.id=:id") Optional<Room> findLockedById(@Param("id") Long id);
}

package br.com.henrique.campusbooking.campus;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static br.com.henrique.campusbooking.campus.CampusDtos.*;

@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
public class CampusController {
    private final CampusService service;
    @GetMapping("/buildings") public Page<BuildingResponse> buildings(@PageableDefault(size=20,sort="name") Pageable p){return service.listBuildings(p);}
    @PostMapping("/buildings") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<BuildingResponse> createBuilding(@Valid @RequestBody BuildingRequest r){return ResponseEntity.status(201).body(service.createBuilding(r));}
    @PutMapping("/buildings/{id}") @PreAuthorize("hasRole('ADMIN')") public BuildingResponse updateBuilding(@PathVariable Long id,@Valid @RequestBody BuildingRequest r){return service.updateBuilding(id,r);}
    @DeleteMapping("/buildings/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteBuilding(@PathVariable Long id){service.deleteBuilding(id);}

    @GetMapping("/resources") public Page<ResourceResponse> resources(@PageableDefault(size=50,sort="name") Pageable p){return service.listResources(p);}
    @PostMapping("/resources") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<ResourceResponse> createResource(@Valid @RequestBody ResourceRequest r){return ResponseEntity.status(201).body(service.createResource(r));}
    @PutMapping("/resources/{id}") @PreAuthorize("hasRole('ADMIN')") public ResourceResponse updateResource(@PathVariable Long id,@Valid @RequestBody ResourceRequest r){return service.updateResource(id,r);}
    @DeleteMapping("/resources/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteResource(@PathVariable Long id){service.deleteResource(id);}

    @GetMapping("/rooms") public Page<RoomResponse> rooms(@RequestParam(defaultValue="") String search,@RequestParam(required=false) Long buildingId,@RequestParam(required=false) Integer minCapacity,@RequestParam(required=false) Boolean active,@PageableDefault(size=20,sort="name") Pageable p){return service.listRooms(search,buildingId,minCapacity,active,p);}
    @GetMapping("/rooms/{id}") public RoomResponse room(@PathVariable Long id){return service.getRoom(id);}
    @PostMapping("/rooms") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest r){return ResponseEntity.status(201).body(service.createRoom(r));}
    @PutMapping("/rooms/{id}") @PreAuthorize("hasRole('ADMIN')") public RoomResponse updateRoom(@PathVariable Long id,@Valid @RequestBody RoomRequest r){return service.updateRoom(id,r);}
    @DeleteMapping("/rooms/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteRoom(@PathVariable Long id){service.deleteRoom(id);}

    @GetMapping("/rooms/{id}/operating-hours") public List<OperatingHourResponse> hours(@PathVariable Long id){return service.listHours(id);}
    @PutMapping("/rooms/{id}/operating-hours") @PreAuthorize("hasRole('ADMIN')") public List<OperatingHourResponse> replaceHours(@PathVariable Long id,@Valid @RequestBody List<OperatingHourRequest> r){return service.replaceHours(id,r);}
    @GetMapping("/rooms/{id}/maintenance") public List<MaintenanceResponse> maintenance(@PathVariable Long id){return service.listMaintenance(id);}
    @PostMapping("/rooms/{id}/maintenance") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<MaintenanceResponse> createMaintenance(@PathVariable Long id,@Valid @RequestBody MaintenanceRequest r){return ResponseEntity.status(201).body(service.createMaintenance(id,r));}
    @DeleteMapping("/maintenance/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteMaintenance(@PathVariable Long id){service.deleteMaintenance(id);}
}

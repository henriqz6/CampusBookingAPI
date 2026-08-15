package br.com.henrique.campusbooking.campus;

import br.com.henrique.campusbooking.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import static br.com.henrique.campusbooking.campus.CampusDtos.*;

@Service @RequiredArgsConstructor
public class CampusService {
    private final BuildingRepository buildings; private final ResourceRepository resources; private final RoomRepository rooms; private final OperatingHourRepository hours; private final MaintenanceRepository maintenance;
    @Transactional public BuildingResponse createBuilding(BuildingRequest request) { if(buildings.existsByCodeIgnoreCase(request.code())) throw new ConflictException("BUILDING_CODE_EXISTS","Código de prédio já cadastrado"); Building b=new Building(); apply(b,request); return BuildingResponse.of(buildings.save(b)); }
    @Transactional public BuildingResponse updateBuilding(Long id, BuildingRequest request) { Building b=building(id); if(!b.getCode().equalsIgnoreCase(request.code())&&buildings.existsByCodeIgnoreCase(request.code())) throw new ConflictException("BUILDING_CODE_EXISTS","Código de prédio já cadastrado"); apply(b,request); return BuildingResponse.of(b); }
    public Page<BuildingResponse> listBuildings(Pageable pageable){return buildings.findAll(pageable).map(BuildingResponse::of);} public void deleteBuilding(Long id){buildings.delete(building(id));}
    private void apply(Building b,BuildingRequest r){b.setCode(r.code().trim().toUpperCase());b.setName(r.name().trim());b.setAddress(r.address().trim());if(r.active()!=null)b.setActive(r.active());}

    @Transactional public ResourceResponse createResource(ResourceRequest request){if(resources.existsByCodeIgnoreCase(request.code()))throw new ConflictException("RESOURCE_CODE_EXISTS","Código de recurso já cadastrado");Resource r=new Resource();apply(r,request);return ResourceResponse.of(resources.save(r));}
    @Transactional public ResourceResponse updateResource(Long id,ResourceRequest request){Resource r=resource(id);if(!r.getCode().equalsIgnoreCase(request.code())&&resources.existsByCodeIgnoreCase(request.code()))throw new ConflictException("RESOURCE_CODE_EXISTS","Código de recurso já cadastrado");apply(r,request);return ResourceResponse.of(r);}
    public Page<ResourceResponse> listResources(Pageable pageable){return resources.findAll(pageable).map(ResourceResponse::of);} public void deleteResource(Long id){resources.delete(resource(id));}
    private void apply(Resource resource,ResourceRequest r){resource.setCode(r.code().trim().toUpperCase());resource.setName(r.name().trim());resource.setDescription(r.description()==null?null:r.description().trim());if(r.active()!=null)resource.setActive(r.active());}

    @Transactional public RoomResponse createRoom(RoomRequest request){Room room=new Room();apply(room,request);return RoomResponse.of(rooms.save(room));}
    @Transactional public RoomResponse updateRoom(Long id,RoomRequest request){Room room=room(id);apply(room,request);return RoomResponse.of(room);}
    @Transactional(readOnly=true) public RoomResponse getRoom(Long id){return RoomResponse.of(room(id));}
    @Transactional(readOnly=true) public Page<RoomResponse> listRooms(String search,Long buildingId,Integer minCapacity,Boolean active,Pageable pageable){return rooms.search(search,buildingId,minCapacity,active,pageable).map(RoomResponse::of);}
    @Transactional public void deleteRoom(Long id){rooms.delete(room(id));}
    private void apply(Room room,RoomRequest r){room.setBuilding(building(r.buildingId()));room.setCode(r.code().trim().toUpperCase());room.setName(r.name().trim());room.setType(r.type());room.setCapacity(r.capacity());if(r.active()!=null)room.setActive(r.active());room.setResources(new LinkedHashSet<>(r.resourceIds()==null?List.of():resources.findAllById(r.resourceIds())));if(r.resourceIds()!=null&&room.getResources().size()!=r.resourceIds().size())throw new BusinessException("RESOURCE_NOT_FOUND","Um ou mais recursos não foram encontrados");}

    @Transactional public List<OperatingHourResponse> replaceHours(Long roomId,List<OperatingHourRequest> requests){Room room=room(roomId);Set<java.time.DayOfWeek> days=new HashSet<>();for(OperatingHourRequest r:requests){if(!r.opensAt().isBefore(r.closesAt()))throw new BusinessException("INVALID_OPERATING_HOUR","Abertura deve ser anterior ao fechamento");if(!days.add(r.dayOfWeek()))throw new BusinessException("DUPLICATE_WEEKDAY","Há dias da semana duplicados");}hours.deleteByRoomId(roomId);return requests.stream().map(r->{OperatingHour h=new OperatingHour();h.setRoom(room);h.setDayOfWeek(r.dayOfWeek());h.setOpensAt(r.opensAt());h.setClosesAt(r.closesAt());return OperatingHourResponse.of(hours.save(h));}).toList();}
    @Transactional(readOnly=true) public List<OperatingHourResponse> listHours(Long roomId){room(roomId);return hours.findByRoomIdOrderByDayOfWeek(roomId).stream().map(OperatingHourResponse::of).toList();}
    @Transactional public MaintenanceResponse createMaintenance(Long roomId,MaintenanceRequest request){if(!request.startsAt().isBefore(request.endsAt()))throw new BusinessException("INVALID_INTERVAL","Início deve ser anterior ao fim");if(request.endsAt().isBefore(LocalDateTime.now()))throw new BusinessException("PAST_MAINTENANCE","O bloqueio não pode terminar no passado");MaintenanceBlock m=new MaintenanceBlock();m.setRoom(room(roomId));m.setStartsAt(request.startsAt());m.setEndsAt(request.endsAt());m.setReason(request.reason().trim());return MaintenanceResponse.of(maintenance.save(m));}
    @Transactional(readOnly=true) public List<MaintenanceResponse> listMaintenance(Long roomId){room(roomId);return maintenance.findByRoomIdAndEndsAtAfterOrderByStartsAt(roomId,LocalDateTime.now()).stream().map(MaintenanceResponse::of).toList();}
    @Transactional public void deleteMaintenance(Long id){MaintenanceBlock block=maintenance.findById(id).orElseThrow(()->new NotFoundException("MAINTENANCE_NOT_FOUND","Bloqueio não encontrado"));maintenance.delete(block);}

    private Building building(Long id){return buildings.findById(id).orElseThrow(()->new NotFoundException("BUILDING_NOT_FOUND","Prédio não encontrado"));}
    private Resource resource(Long id){return resources.findById(id).orElseThrow(()->new NotFoundException("RESOURCE_NOT_FOUND","Recurso não encontrado"));}
    private Room room(Long id){return rooms.findById(id).orElseThrow(()->new NotFoundException("ROOM_NOT_FOUND","Sala não encontrada"));}
}

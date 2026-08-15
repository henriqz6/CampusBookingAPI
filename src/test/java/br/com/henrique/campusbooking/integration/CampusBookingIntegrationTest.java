package br.com.henrique.campusbooking.integration;

import br.com.henrique.campusbooking.booking.*;
import br.com.henrique.campusbooking.campus.*;
import br.com.henrique.campusbooking.security.UserPrincipal;
import br.com.henrique.campusbooking.user.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class CampusBookingIntegrationTest {
    @Autowired MockMvc mvc;@Autowired ReservationService service;@Autowired UserRepository users;@Autowired BuildingRepository buildings;@Autowired RoomRepository rooms;@Autowired OperatingHourRepository hours;@Autowired ReservationRepository reservations;@Autowired ReservationEventRepository events;@Autowired MaintenanceRepository maintenance;@Autowired ResourceRepository resources;@Autowired PasswordEncoder encoder;
    private AppUser studentA;private AppUser studentB;private AppUser professor;private Room room;private LocalDateTime start;

    @BeforeEach void setup(){events.deleteAll();reservations.deleteAll();maintenance.deleteAll();hours.deleteAll();rooms.deleteAll();resources.deleteAll();buildings.deleteAll();users.deleteAll();studentA=user("Aluno Um","a@campus.test",Role.STUDENT);studentB=user("Aluno Dois","b@campus.test",Role.STUDENT);professor=user("Professora","p@campus.test",Role.PROFESSOR);Building building=new Building();building.setCode("TST");building.setName("Bloco de Teste");building.setAddress("Campus");building=buildings.save(building);room=new Room();room.setBuilding(building);room.setCode("101");room.setName("Sala Teste");room.setType(RoomType.CLASSROOM);room.setCapacity(30);room=rooms.save(room);start=LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);OperatingHour hour=new OperatingHour();hour.setRoom(room);hour.setDayOfWeek(start.getDayOfWeek());hour.setOpensAt(LocalTime.of(7,0));hour.setClosesAt(LocalTime.of(22,0));hours.save(hour);}

    @Test void registerAndLoginReturnJwt() throws Exception {mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Novo Aluno\",\"email\":\"novo@campus.test\",\"password\":\"Campus123!\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.token").isNotEmpty()).andExpect(jsonPath("$.role").value("STUDENT"));mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"novo@campus.test\",\"password\":\"Campus123!\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.type").value("Bearer"));}
    @Test void availabilityAndApprovalFlowWork(){var request=new BookingDtos.ReservationRequest(room.getId(),start,start.plusHours(2),"Grupo de estudos");var created=service.request(request,principal(studentA));assertEquals(ReservationStatus.PENDING,created.status());assertEquals(0,service.availability(start,start.plusHours(2),1,null,null).total());var approved=service.approve(created.id(),new BookingDtos.DecisionRequest("Atividade acadêmica confirmada"),principal(professor));assertEquals(ReservationStatus.APPROVED,approved.status());assertEquals(2,service.history(created.id(),principal(studentA)).size());}
    @Test void simultaneousRequestsAllowOnlyOneWinner() throws Exception {ExecutorService executor=Executors.newFixedThreadPool(2);CountDownLatch ready=new CountDownLatch(2);CountDownLatch go=new CountDownLatch(1);Callable<Boolean> first=task(studentA,ready,go);Callable<Boolean> second=task(studentB,ready,go);Future<Boolean> a=executor.submit(first);Future<Boolean> b=executor.submit(second);assertTrue(ready.await(5,TimeUnit.SECONDS));go.countDown();int winners=(a.get(10,TimeUnit.SECONDS)?1:0)+(b.get(10,TimeUnit.SECONDS)?1:0);executor.shutdownNow();assertEquals(1,winners);assertEquals(1,reservations.count());}
    private Callable<Boolean> task(AppUser user,CountDownLatch ready,CountDownLatch go){return ()->{ready.countDown();go.await();try{service.request(new BookingDtos.ReservationRequest(room.getId(),start,start.plusHours(1),"Reserva concorrente"),principal(user));return true;}catch(RuntimeException ex){return false;}};}
    private AppUser user(String name,String email,Role role){AppUser u=new AppUser();u.setName(name);u.setEmail(email);u.setPasswordHash(encoder.encode("Campus123!"));u.setRole(role);return users.save(u);}
    private UserPrincipal principal(AppUser u){return UserPrincipal.from(u);}
}

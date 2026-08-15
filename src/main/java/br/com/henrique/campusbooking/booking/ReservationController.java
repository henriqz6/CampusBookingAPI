package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import static br.com.henrique.campusbooking.booking.BookingDtos.*;

@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
public class ReservationController {
    private final ReservationService service;
    @GetMapping("/availability") public AvailabilityResponse availability(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime startsAt,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime endsAt,@RequestParam(defaultValue="1") int capacity,@RequestParam(required=false) Long buildingId,@RequestParam(required=false) String resource){return service.availability(startsAt,endsAt,capacity,buildingId,resource);}
    @PostMapping("/reservations") @PreAuthorize("hasRole('STUDENT')") public ResponseEntity<ReservationResponse> request(@Valid @RequestBody ReservationRequest request,@AuthenticationPrincipal UserPrincipal principal){return ResponseEntity.status(201).body(service.request(request,principal));}
    @GetMapping("/reservations") public Page<ReservationResponse> list(@RequestParam(required=false) ReservationStatus status,@PageableDefault(size=20,sort="startsAt",direction=Sort.Direction.DESC) Pageable pageable,@AuthenticationPrincipal UserPrincipal principal){return service.list(status,principal,pageable);}
    @GetMapping("/reservations/{id}") public ReservationResponse get(@PathVariable Long id,@AuthenticationPrincipal UserPrincipal principal){return service.get(id,principal);}
    @GetMapping("/reservations/{id}/history") public List<HistoryResponse> history(@PathVariable Long id,@AuthenticationPrincipal UserPrincipal principal){return service.history(id,principal);}
    @PostMapping("/reservations/{id}/approve") public ReservationResponse approve(@PathVariable Long id,@Valid @RequestBody DecisionRequest request,@AuthenticationPrincipal UserPrincipal principal){return service.approve(id,request,principal);}
    @PostMapping("/reservations/{id}/reject") public ReservationResponse reject(@PathVariable Long id,@Valid @RequestBody DecisionRequest request,@AuthenticationPrincipal UserPrincipal principal){return service.reject(id,request,principal);}
    @PostMapping("/reservations/{id}/cancel") public ReservationResponse cancel(@PathVariable Long id,@Valid @RequestBody DecisionRequest request,@AuthenticationPrincipal UserPrincipal principal){return service.cancel(id,request,principal);}
}

package br.com.henrique.campusbooking.report;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController @RequestMapping("/api/v1/reports") @RequiredArgsConstructor @PreAuthorize("hasAnyRole('PROFESSOR','ADMIN')")
public class ReportController {
    private final UtilizationReportService service;
    @GetMapping("/utilization") public UtilizationReportService.UtilizationReport utilization(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end){return service.generate(start,end);}
    @GetMapping(value="/utilization.csv",produces="text/csv") public ResponseEntity<byte[]> csv(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end){return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=utilizacao-"+start+"-"+end+".csv").contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(service.csv(start,end));}
}

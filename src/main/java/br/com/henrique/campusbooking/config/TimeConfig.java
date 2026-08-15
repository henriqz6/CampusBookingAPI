package br.com.henrique.campusbooking.config;
import org.springframework.context.annotation.*;
import java.time.*;
@Configuration public class TimeConfig { @Bean Clock applicationClock(){return Clock.system(ZoneId.of("America/Sao_Paulo"));} }

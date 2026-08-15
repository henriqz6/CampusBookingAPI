package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.common.BusinessException;
import br.com.henrique.campusbooking.user.Role;
import java.time.*;

public final class BookingPolicy {
    private BookingPolicy(){}
    public static void validateInterval(LocalDateTime start,LocalDateTime end,Clock clock,int maxDaysAhead){LocalDateTime now=LocalDateTime.now(clock);if(!start.isBefore(end))throw new BusinessException("INVALID_INTERVAL","Início deve ser anterior ao fim");if(start.isBefore(now))throw new BusinessException("RESERVATION_IN_PAST","Não é possível reservar no passado");if(start.isAfter(now.plusDays(maxDaysAhead)))throw new BusinessException("TOO_FAR_AHEAD","A reserva excede a antecedência máxima");if(Duration.between(start,end).toMinutes()<30)throw new BusinessException("INTERVAL_TOO_SHORT","A reserva deve durar pelo menos 30 minutos");if(Duration.between(start,end).toHours()>12)throw new BusinessException("INTERVAL_TOO_LONG","A reserva não pode ultrapassar 12 horas");if(!start.toLocalDate().equals(end.toLocalDate()))throw new BusinessException("CROSS_DAY_RESERVATION","A reserva deve começar e terminar no mesmo dia");}
    public static void validateOperatingHours(LocalDateTime start,LocalDateTime end,LocalTime opens,LocalTime closes){if(start.toLocalTime().isBefore(opens)||end.toLocalTime().isAfter(closes))throw new BusinessException("OUTSIDE_OPERATING_HOURS","Horário fora do funcionamento da sala");}
    public static void validateFutureLimit(long current,int limit){if(current>=limit)throw new BusinessException("FUTURE_LIMIT_REACHED","Limite de reservas futuras atingido");}
    public static boolean canApprove(Role role){return role==Role.PROFESSOR||role==Role.ADMIN;}
    public static boolean overlaps(LocalDateTime firstStart,LocalDateTime firstEnd,LocalDateTime secondStart,LocalDateTime secondEnd){return firstStart.isBefore(secondEnd)&&firstEnd.isAfter(secondStart);}
}

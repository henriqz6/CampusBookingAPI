package br.com.henrique.campusbooking.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component @RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper mapper;
    @Override public void handle(HttpServletRequest request,HttpServletResponse response,AccessDeniedException exception)throws IOException{response.setStatus(403);response.setContentType(MediaType.APPLICATION_JSON_VALUE);mapper.writeValue(response.getOutputStream(),Map.of("code","ACCESS_DENIED","message","Você não possui permissão para esta operação","details",java.util.List.of(),"timestamp",Instant.now().toString(),"path",request.getRequestURI()));}
}

package br.com.henrique.campusbooking.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component @RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper mapper;
    @Override public void commence(HttpServletRequest request,HttpServletResponse response,AuthenticationException exception)throws IOException{response.setStatus(401);response.setContentType(MediaType.APPLICATION_JSON_VALUE);mapper.writeValue(response.getOutputStream(),Map.of("code","AUTHENTICATION_REQUIRED","message","Autenticação necessária","details",java.util.List.of(),"timestamp",Instant.now().toString(),"path",request.getRequestURI()));}
}

package com.kutepow.car_rental_service.controller;

import com.kutepow.car_rental_service.dto.UserLoginRequest;
import com.kutepow.car_rental_service.entity.User;
import com.kutepow.car_rental_service.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthenticationManager authenticationManager;
  private final UserRepository userRepository;
  private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

  @PostMapping("/login")
  public ResponseEntity<?> login(
      @Valid @RequestBody UserLoginRequest loginRequest,
      HttpServletRequest request,
      HttpServletResponse response
  ) {
    try {
      Authentication authentication = authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(
              loginRequest.email(),
              loginRequest.password()
          )
      );

      SecurityContext context = SecurityContextHolder.createEmptyContext();
      context.setAuthentication(authentication);
      SecurityContextHolder.setContext(context);
      securityContextRepository.saveContext(context, request, response);

      User user = userRepository.findByEmail(loginRequest.email()).orElseThrow();
      return ResponseEntity.ok(Map.of(
          "message", "Успешный вход",
          "userId", user.getId(),
          "email", user.getEmail(),
          "role", user.getRole()
      ));
    } catch (AuthenticationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "Неверный email или пароль"));
    }
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout(HttpServletRequest request) {
    SecurityContextHolder.clearContext();
    if (request.getSession(false) != null) {
      request.getSession(false).invalidate();
    }
    return ResponseEntity.ok(Map.of("message", "Успешный выход"));
  }
}
package com.procureflow.common.exception;
import com.procureflow.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.stream.Collectors;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ApiResponse<Void>> nf(ResourceNotFoundException e){ return error(HttpStatus.NOT_FOUND, e.getMessage()); }
  @ExceptionHandler(BadRequestException.class) public ResponseEntity<ApiResponse<Void>> br(BadRequestException e){ return error(HttpStatus.BAD_REQUEST, e.getMessage()); }
  @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ApiResponse<Void>> val(MethodArgumentNotValidException e){ String msg=e.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).collect(Collectors.joining(", ")); return error(HttpStatus.BAD_REQUEST, msg); }
  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class}) public ResponseEntity<ApiResponse<Void>> malformed(Exception e){ return error(HttpStatus.BAD_REQUEST, "Malformed request"); }
  @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class}) public ResponseEntity<ApiResponse<Void>> unauthorized(Exception e){ return error(HttpStatus.UNAUTHORIZED, "Invalid credentials"); }
  @ExceptionHandler(DisabledException.class) public ResponseEntity<ApiResponse<Void>> disabled(DisabledException e){ return error(HttpStatus.FORBIDDEN, "Account is disabled"); }
  @ExceptionHandler(AccessDeniedException.class) public ResponseEntity<ApiResponse<Void>> denied(AccessDeniedException e){ return error(HttpStatus.FORBIDDEN, "Access denied"); }
  @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<ApiResponse<Void>> conflict(DataIntegrityViolationException e){ log.warn("Data integrity violation", e); return error(HttpStatus.CONFLICT, "Duplicate or conflicting data"); }
  @ExceptionHandler(Exception.class) public ResponseEntity<ApiResponse<Void>> ex(Exception e){ log.error("Unhandled exception", e); return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"); }
  private ResponseEntity<ApiResponse<Void>> error(HttpStatus status, String message){ return ResponseEntity.status(status).body(ApiResponse.error(message)); }
}

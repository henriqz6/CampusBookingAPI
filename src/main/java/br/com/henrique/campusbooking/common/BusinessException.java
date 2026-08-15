package br.com.henrique.campusbooking.common;
import org.springframework.http.HttpStatus;
public class BusinessException extends ApiException { public BusinessException(String code, String message) { super(code, message, HttpStatus.UNPROCESSABLE_ENTITY); } public BusinessException(String code, String message, HttpStatus status) { super(code, message, status); } }

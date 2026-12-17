package ec.edu.ups.ingsoftware.consultorio.exception;

import ec.edu.ups.ingsoftware.consultorio.response.ErrorRest;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseRest<Object>> handleValidation(MethodArgumentNotValidException ex) {
        List<ErrorRest> errores = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> new ErrorRest(
                        HttpStatus.BAD_REQUEST.value(),
                        err.getDefaultMessage(),
                        err.getField()))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseRest.errors(errores));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseRest<Object>> handleMalformedJson(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseRest.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "El cuerpo JSON de la solicitud tiene un formato inválido o tipos incompatibles.",
                        "payload"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseRest<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String campo = ex.getName();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseRest.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "Valor inválido para el parámetro '" + campo + "'",
                        campo));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseRest<Object>> handleMissingParam(MissingServletRequestParameterException ex) {
        String campo = ex.getParameterName();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseRest.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "El parámetro obligatorio '" + campo + "' es requerido",
                        campo));
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ResponseRest<Object>> handleBusinessRule(BusinessRuleException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseRest.error(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), ex.getCampo()));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ResponseRest<Object>> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ResponseRest.error(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(), "X-Session-Token"));
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ResponseRest<Object>> handleForbidden(ForbiddenOperationException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ResponseRest.error(HttpStatus.FORBIDDEN.value(), ex.getMessage(), "rol"));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseRest<Object>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ResponseRest.error(HttpStatus.NOT_FOUND.value(), ex.getMessage(), ex.getCampo()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ResponseRest<Object>> handleConflict(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ResponseRest.error(HttpStatus.CONFLICT.value(), ex.getMessage(), ex.getCampo()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseRest<Object>> handleUnexpected(Exception ex) {
        LOGGER.error("Error inesperado procesando solicitud REST", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseRest.error(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Ocurrió un error interno controlado. Intente nuevamente.",
                        "sistema"));
    }
}

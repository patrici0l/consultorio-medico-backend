package ec.edu.ups.ingsoftware.consultorio.response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.exception.ForbiddenOperationException;
import ec.edu.ups.ingsoftware.consultorio.exception.GlobalExceptionHandler;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ResponseRestAndExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Código Limpio (02.03): ResponseRest nunca expone colecciones nulas")
    void responseRestEvitaColeccionesNulas() {
        ResponseRest<String> vacia = new ResponseRest<>(null, null);
        assertNotNull(vacia.getData());
        assertNotNull(vacia.getErrors());
        assertTrue(vacia.getData().isEmpty());
        assertTrue(vacia.getErrors().isEmpty());

        ResponseRest<String> itemNulo = ResponseRest.okItem(null);
        assertTrue(itemNulo.getData().isEmpty());
    }

    @Test
    @DisplayName("GlobalExceptionHandler traduce excepciones de dominio a códigos HTTP y ErrorRest exactos")
    void globalExceptionHandlerTraduceExcepcionesDeDominio() {
        ResponseEntity<ResponseRest<Object>> r400 = exceptionHandler.handleBusinessRule(
                new BusinessRuleException("Hora fin debe ser mayor a hora inicio", "horaFin"));
        assertEquals(HttpStatus.BAD_REQUEST, r400.getStatusCode());
        assertEquals(400, r400.getBody().getErrors().get(0).getCodigo());
        assertEquals("horaFin", r400.getBody().getErrors().get(0).getCampo());

        ResponseEntity<ResponseRest<Object>> r401 = exceptionHandler.handleUnauthorized(
                new UnauthorizedException("Sesión expirada tras 15 minutos"));
        assertEquals(HttpStatus.UNAUTHORIZED, r401.getStatusCode());

        ResponseEntity<ResponseRest<Object>> r403 = exceptionHandler.handleForbidden(
                new ForbiddenOperationException("Rol RECEPCIONISTA no autorizado"));
        assertEquals(HttpStatus.FORBIDDEN, r403.getStatusCode());

        ResponseEntity<ResponseRest<Object>> r404 = exceptionHandler.handleNotFound(
                new ResourceNotFoundException("Paciente no encontrado", "cedula"));
        assertEquals(HttpStatus.NOT_FOUND, r404.getStatusCode());

        ResponseEntity<ResponseRest<Object>> r409 = exceptionHandler.handleConflict(
                new ConflictException("El médico ya tiene una cita activa en ese bloque", "horaInicio"));
        assertEquals(HttpStatus.CONFLICT, r409.getStatusCode());
        assertEquals(409, r409.getBody().getErrors().get(0).getCodigo());
    }
}

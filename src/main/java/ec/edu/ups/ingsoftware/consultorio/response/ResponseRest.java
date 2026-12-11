package ec.edu.ups.ingsoftware.consultorio.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Collections;
import java.util.List;

@Schema(description = "Envoltorio estándar de respuesta REST con colecciones no nulas (Figura 1 - T02.03)")
public class ResponseRest<T> {

    @Schema(description = "Lista de elementos retornados por la operación (vacía si ocurre un error)")
    private List<T> data;

    @Schema(description = "Lista de errores reportados (vacía cuando la operación es exitosa)")
    private List<ErrorRest> errors;

    public ResponseRest() {
        this.data = Collections.emptyList();
        this.errors = Collections.emptyList();
    }

    public ResponseRest(List<T> data, List<ErrorRest> errors) {
        this.data = data == null ? Collections.emptyList() : List.copyOf(data);
        this.errors = errors == null ? Collections.emptyList() : List.copyOf(errors);
    }

    public static <T> ResponseRest<T> ok(List<T> data) {
        return new ResponseRest<>(data, Collections.emptyList());
    }

    public static <T> ResponseRest<T> okItem(T item) {
        if (item == null) {
            return new ResponseRest<>(Collections.emptyList(), Collections.emptyList());
        }
        return new ResponseRest<>(List.of(item), Collections.emptyList());
    }

    public static <T> ResponseRest<T> error(int codigo, String mensaje, String campo) {
        return new ResponseRest<>(Collections.emptyList(), List.of(new ErrorRest(codigo, mensaje, campo)));
    }

    public static <T> ResponseRest<T> errors(List<ErrorRest> errors) {
        return new ResponseRest<>(Collections.emptyList(), errors);
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data == null ? Collections.emptyList() : List.copyOf(data);
    }

    public List<ErrorRest> getErrors() {
        return errors;
    }

    public void setErrors(List<ErrorRest> errors) {
        this.errors = errors == null ? Collections.emptyList() : List.copyOf(errors);
    }
}

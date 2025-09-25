package co.com.sti.api;

import co.com.sti.model.approvedloanscount.DataValues;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {

    public static final String PATH_REPORTES = "/api/v1/reportes";

    @Bean
    @RouterOperation(
            path = PATH_REPORTES,
            beanClass = Handler.class,
            beanMethod = "getDataForReports",
            method = RequestMethod.GET,
            operation = @Operation(
                    operationId = "getDataForReports",
                    summary = "Obtener métricas de préstamos aprobados (Conteo y Monto Total)",
                    description = "Permite consultar la cantidad total de préstamos aprobados y el monto total acumulado.",
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Métricas de reportes obtenidas exitosamente",
                                    content = @Content(mediaType = "application/json",
                                            // Usamos un ejemplo para documentar el Map<String, String> de la respuesta
                                            schema = @Schema(example = "{\"total_prestamos_aprobados\": \"250\", \"total_monto_prestamos_aprobados\": \"15789450.55\"}"))),
                            @ApiResponse(responseCode = "503", description = "Error en la fuente de datos",
                                    content = @Content(mediaType = "application/json",
                                            schema = @Schema(implementation = String.class)))
                    }
            )
    )
    public RouterFunction<ServerResponse> routerFunction(Handler handler) {
        return route(GET(PATH_REPORTES).and(accept(MediaType.APPLICATION_JSON)), handler::getDataForReports);
    }
}
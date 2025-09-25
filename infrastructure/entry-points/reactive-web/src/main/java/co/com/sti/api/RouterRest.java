package co.com.sti.api;

import co.com.sti.model.approvedloanscount.ApprovedLoansCount;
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
            beanMethod = "getApprovedLoansCount",
            method = RequestMethod.GET,
            operation = @Operation(
                    operationId = "getApprovedLoansCount",
                    summary = "Obtener el conteo de préstamos aprobados",
                    description = "Permite consultar la cantidad total de préstamos que han sido aprobados.",
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Conteo de préstamos obtenido exitosamente",
                                    content = @Content(mediaType = "application/json",
                                            schema = @Schema(implementation = ApprovedLoansCount.class))),
                            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                                    content = @Content(mediaType = "application/json",
                                            schema = @Schema(implementation = String.class)))
                    }
            )
    )
    public RouterFunction<ServerResponse> routerFunction(Handler handler) {
        return route(GET(PATH_REPORTES).and(accept(MediaType.APPLICATION_JSON)), handler::getApprovedLoansCount);
    }
}

package co.com.sti.api;

import co.com.sti.usecase.approvedloans.ApprovedLoansUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON;

@Slf4j
@Component
@RequiredArgsConstructor
public class Handler {

    private final ApprovedLoansUseCase approvedLoansUseCase;

    public Mono<ServerResponse> getApprovedLoansCount(ServerRequest serverRequest) {
        return approvedLoansUseCase.getApprovedLoansCount()
                .flatMap(count -> {
                    log.info("Conteo de préstamos aprobados obtenido exitosamente.");
                    Map<String, Object> responseBody = new HashMap<>();
                    responseBody.put("message", "Conteo de préstamos aprobado obtenido con éxito.");
                    responseBody.put("data", count);
                    return ServerResponse.ok()
                            .contentType(APPLICATION_JSON)
                            .bodyValue(responseBody);
                });
    }
}

package co.com.sti.api;

import co.com.sti.model.approvedloanscount.DataValues;
import co.com.sti.usecase.reports.ReportsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.http.MediaType.APPLICATION_JSON;

@Slf4j
@Component
@RequiredArgsConstructor
public class Handler {

    private final ReportsUseCase reportsUseCase;

    public Mono<ServerResponse> getDataForReports(ServerRequest serverRequest) {
        return reportsUseCase.getDataForReports()
                .flatMap(dataList -> {
                    // Convierte la List<DataValues> a un Map<String, String> para la respuesta final
                    Map<String, String> dataMap = dataList.stream()
                            .collect(Collectors.toMap(DataValues::getMetric, DataValues::getValue));

                    log.info("Datos para reportes obtenidos exitosamente: {}", dataMap);

                    return ServerResponse.ok()
                            .contentType(APPLICATION_JSON)
                            .bodyValue(dataMap);
                });
    }
}

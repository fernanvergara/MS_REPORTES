package co.com.sti.sqs.listener;

import co.com.sti.model.DataForReports.DataForReports;
import co.com.sti.usecase.reports.ReportsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class SQSProcessor implements Function<Message, Mono<Void>> {

    private final ReportsUseCase reportsUseCase;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> apply(Message message) {
        return Mono.fromCallable(() -> objectMapper.map(message.body(), DataForReports.class))
                .flatMap(data -> {
                    log.info("Mensaje de SQS recibido. Monto del préstamo: {}", data.getAmount());
                    // 1. Delegamos el monto al caso de uso
                    return reportsUseCase.saveDataForReports(data.getAmount());
                })
                .doOnSuccess(v -> log.info("Mensaje de SQS procesado exitosamente: {}", message.body()))
                .doOnError(e -> log.error("Error al procesar mensaje de SQS: {}", e.getMessage()));
    }
}

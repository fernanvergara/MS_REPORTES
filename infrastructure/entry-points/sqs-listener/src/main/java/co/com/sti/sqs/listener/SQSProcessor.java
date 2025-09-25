package co.com.sti.sqs.listener;

import co.com.sti.usecase.approvedloans.ApprovedLoansUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class SQSProcessor implements Function<Message, Mono<Void>> {

    private final ApprovedLoansUseCase approvedLoansUseCase;

    @Override
    public Mono<Void> apply(Message message) {
        // Aquí simplemente delegamos la llamada.
        return approvedLoansUseCase.incrementApprovedLoansCount()
                .doOnSuccess(v -> System.out.println("Mensaje de SQS procesado exitosamente: " + message.body()))
                .doOnError(e -> System.err.println("Error al procesar mensaje de SQS: " + e.getMessage()));
    }
}

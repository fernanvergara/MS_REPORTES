package co.com.sti.usecase.approvedloans;

import co.com.sti.model.approvedloanscount.ApprovedLoansCount;
import co.com.sti.model.approvedloanscount.gateways.IReportsRepository;
import co.com.sti.usecase.exceptions.ReportOperationException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ApprovedLoansUseCase {

    private final IReportsRepository reportsRepository;

    public Mono<ApprovedLoansCount> getApprovedLoansCount() {
        return reportsRepository.getApprovedLoansCount()
                .onErrorMap(e -> new ReportOperationException("No fue posible consultar el conteo de préstamos aprobados.", e));
    }

    public Mono<Void> incrementApprovedLoansCount() {
        return reportsRepository.incrementApprovedLoansCount()
                .onErrorMap(e -> new ReportOperationException("No fue posible incrementar el conteo de préstamos.", e));
    }

}

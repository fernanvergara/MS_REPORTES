package co.com.sti.usecase.reports;

import co.com.sti.model.approvedloanscount.DataValues;
import co.com.sti.model.approvedloanscount.gateways.IReportsRepository;
import co.com.sti.usecase.exceptions.ReportOperationException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

public class ReportsUseCase {

    private final IReportsRepository reportsRepository;

    public ReportsUseCase(IReportsRepository reportsRepository) {
        this.reportsRepository = reportsRepository;
    }

    public Mono<List<DataValues>> getDataForReports() {
        return reportsRepository.getDataForReports()
                .onErrorMap(e -> new ReportOperationException("No fue posible consultar los datos para reportes.", e));
    }

    public Mono<Void> saveDataForReports(BigDecimal amount) {
        return reportsRepository.saveDataForReports(amount)
                .onErrorMap(e -> new ReportOperationException("No fue posible guardar/actualizarlos datos para reportes.", e));
    }

}

package co.com.sti.model.approvedloanscount.gateways;

import co.com.sti.model.approvedloanscount.DataValues;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

public interface IReportsRepository {
    Mono<List<DataValues>> getDataForReports();

    Mono<Void> saveDataForReports(BigDecimal amount);
}

package co.com.sti.model.approvedloanscount.gateways;

import co.com.sti.model.approvedloanscount.ApprovedLoansCount;
import reactor.core.publisher.Mono;

public interface IReportsRepository {
    Mono<ApprovedLoansCount> getApprovedLoansCount();

    Mono<Void> incrementApprovedLoansCount();
}

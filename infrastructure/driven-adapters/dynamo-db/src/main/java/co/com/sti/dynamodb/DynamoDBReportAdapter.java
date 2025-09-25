package co.com.sti.dynamodb;

import co.com.sti.dynamodb.helper.TemplateAdapterOperations;
import co.com.sti.model.approvedloanscount.ApprovedLoansCount;
import co.com.sti.model.approvedloanscount.gateways.IReportsRepository;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Repository
public class DynamoDBReportAdapter extends TemplateAdapterOperations<ApprovedLoansCount, String, ReportsEntity>
        implements IReportsRepository {

    private final DynamoDbAsyncClient dynamoDbAsyncClient;
    private static final String TABLE_NAME = "reporte_aprobados";
    private static final String METRIC_ID = "total_prestamos_aprobados";

    public DynamoDBReportAdapter(DynamoDbEnhancedAsyncClient connectionFactory, ObjectMapper mapper, DynamoDbAsyncClient dynamoDbAsyncClient) {
        super(connectionFactory, mapper, d -> mapper.map(d, ApprovedLoansCount.class), TABLE_NAME);
        this.dynamoDbAsyncClient = dynamoDbAsyncClient;
    }

    @Override
    public Mono<ApprovedLoansCount> getApprovedLoansCount() {
        Key key = Key.builder().partitionValue(METRIC_ID).build();
        return getById(key.partitionKeyValue().s())
                .map(approvedLoansCount -> {
                    // Si el conteo no existe, devolver 0
                    if (approvedLoansCount == null) {
                        return ApprovedLoansCount.builder().metric(METRIC_ID).value(0).build();
                    }
                    return approvedLoansCount;
                })
                .doOnSuccess(count -> log.info("Conteo de préstamos aprobados obtenido: {}", count.getValue()))
                .doOnError(error -> log.error("Error al obtener el conteo de préstamos: {}", error.getMessage()));
    }

    @Override
    public Mono<Void> incrementApprovedLoansCount() {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("metrica", AttributeValue.builder().s(METRIC_ID).build());

        Map<String, String> expressionAttributeNames = new HashMap<>();
        expressionAttributeNames.put("#V", "valor");

        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":inc", AttributeValue.builder().n("1").build());
        expressionAttributeValues.put(":start", AttributeValue.builder().n("0").build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .updateExpression("SET #V = if_not_exists(#V, :start) + :inc")
                .expressionAttributeNames(expressionAttributeNames)
                .expressionAttributeValues(expressionAttributeValues)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.updateItem(request))
                .doOnSuccess(response -> log.info("Contador de préstamos aprobado incrementado exitosamente"))
                .doOnError(error -> log.error("Fallo al incrementar el contador: {}", error.getMessage()))
                .then();
    }
}
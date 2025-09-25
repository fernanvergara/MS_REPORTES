package co.com.sti.dynamodb;

import co.com.sti.dynamodb.helper.TemplateAdapterOperations;
import co.com.sti.model.approvedloanscount.DataValues;
import co.com.sti.model.approvedloanscount.gateways.IReportsRepository;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class DynamoDBReportAdapter extends TemplateAdapterOperations<DataValues, String, ReportsEntity>
        implements IReportsRepository {

    private final DynamoDbAsyncClient dynamoDbAsyncClient;
    private static final String TABLE_NAME = "reporte_aprobados";
    private static final String METRIC_COUNT_LOANS = "total_prestamos_aprobados";
    private static final String METRIC_TOTAL_AMOUNT_LOAN = "total_monto_prestamos_aprobados";
    private static final String ATTRIBUTE_VALUE = "valor";
    private static final List<String> ALL_METRICS = Arrays.asList(METRIC_COUNT_LOANS, METRIC_TOTAL_AMOUNT_LOAN);

    public DynamoDBReportAdapter(DynamoDbEnhancedAsyncClient connectionFactory, ObjectMapper mapper, DynamoDbAsyncClient dynamoDbAsyncClient) {
        super(connectionFactory, mapper, d -> mapper.map(d, DataValues.class), TABLE_NAME);
        this.dynamoDbAsyncClient = dynamoDbAsyncClient;
    }

    @Override
    public Mono<List<DataValues>> getDataForReports() {
        List<Mono<DataValues>> metricMonos = ALL_METRICS.stream()
                .map(this::getMetricDataValue)
                .toList();

        return Mono.zip(metricMonos, objects -> Arrays.stream(objects)
                        .map(o -> (DataValues) o)
                        .collect(Collectors.toList()))
                .doOnSuccess(data -> log.info("Datos para reportes obtenidos exitosamente."))
                .doOnError(error -> log.error("Error al obtener los datos para reportes: {}", error.getMessage()));
    }

    private Mono<DataValues> getMetricDataValue(String metricId) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("metrica", AttributeValue.builder().s(metricId).build());

        GetItemRequest request = GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.getItem(request))
                .map(GetItemResponse::item)
                .map(item -> {
                    String value = "0"; // Valor por defecto si no existe
                    if (item != null && item.containsKey(ATTRIBUTE_VALUE)) {
                        value = item.get(ATTRIBUTE_VALUE).n(); // El valor está guardado como String (Number)
                    }
                    return DataValues.builder().metric(metricId).value(value).build();
                });
    }

    @Override
    public Mono<Void> saveDataForReports(BigDecimal amount) {
        Mono<Void> updateCount = updateAtomicMetric(METRIC_COUNT_LOANS, "1");

        Mono<Void> updateTotalAmount = updateAtomicMetric(METRIC_TOTAL_AMOUNT_LOAN, amount.toPlainString());

        return Mono.zip(updateCount, updateTotalAmount)
                .doOnSuccess(v -> log.info("Ambas métricas (Conteo y Monto Total) actualizadas exitosamente."))
                .doOnError(error -> log.error("Fallo al guardar los datos para reportes: {}", error.getMessage()))
                .then();
    }

    private Mono<Void> updateAtomicMetric(String metricId, String incrementValue) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("metrica", AttributeValue.builder().s(metricId).build());

        Map<String, String> expressionAttributeNames = new HashMap<>();
        expressionAttributeNames.put("#V", ATTRIBUTE_VALUE);

        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":inc", AttributeValue.builder().n(incrementValue).build());
        expressionAttributeValues.put(":start", AttributeValue.builder().n("0").build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .updateExpression("SET #V = if_not_exists(#V, :start) + :inc")
                .expressionAttributeNames(expressionAttributeNames)
                .expressionAttributeValues(expressionAttributeValues)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.updateItem(request))
                .then();
    }
}
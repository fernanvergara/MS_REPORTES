package co.com.sti.dynamodb;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ReportsEntity  {

    private String metric;
    private Long value;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("metrica")
    public String getMetric() {
        return metric;
    }

    @DynamoDbAttribute("valor")
    public Long getValue() {
        return value;
    }

}

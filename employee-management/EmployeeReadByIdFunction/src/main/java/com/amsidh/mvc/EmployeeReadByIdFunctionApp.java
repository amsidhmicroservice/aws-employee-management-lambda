package com.amsidh.mvc;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.amsidh.mvc.dto.Employee;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpStatus;

public class EmployeeReadByIdFunctionApp {


    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static DynamoDB DYNAMO_DB = new DynamoDB(AmazonDynamoDBClientBuilder
            .defaultClient());

    public APIGatewayProxyResponseEvent readByIdEmployee(APIGatewayProxyRequestEvent requestEvent) throws JsonProcessingException {
        System.out.println("Called readByIdEmployee method of EmployeeReadByIdFunctionApp");
        String idStr = requestEvent.getPathParameters() != null
                ? requestEvent.getPathParameters().get("id")
                : null;

        if (idStr == null) {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(HttpStatus.SC_BAD_REQUEST)
                    .withBody("Missing 'id' path parameter");
        }
        Long id = Long.parseLong(idStr);
        final String employeeTableName = System.getenv("EMPLOYEE_TABLE_NAME");
        final Item item = DYNAMO_DB.getTable(employeeTableName).getItem("id", id);
        if (item == null) {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(HttpStatus.SC_NOT_FOUND)
                    .withBody("Employee not found with id: " + id);
        }
        Employee retrivedEmployee = new Employee(item.getLong("id"), item.getString("name"), item.getString("email"), item.getLong("mobileNumber"));
        System.out.println("Found employee: " + retrivedEmployee);
        return new APIGatewayProxyResponseEvent().withStatusCode(HttpStatus.SC_OK)
                .withBody(OBJECT_MAPPER.writeValueAsString(retrivedEmployee));
    }
}

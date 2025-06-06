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

public class EmployeeUpdateFunctionApp {

    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static DynamoDB DYNAMO_DB = new DynamoDB(AmazonDynamoDBClientBuilder
            .defaultClient());

    public APIGatewayProxyResponseEvent updateEmployee(APIGatewayProxyRequestEvent requestEvent) throws JsonProcessingException {
        String idStr = requestEvent.getPathParameters().get("id");
        Long id = Long.parseLong(idStr);

        final String employeeTableName = System.getenv("EMPLOYEE_TABLE_NAME");

        // Step 1: Check if employee exists
        final Item item = DYNAMO_DB.getTable(employeeTableName).getItem("id", id);
        if (item == null) {
            // Step 4: Return error response
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(HttpStatus.SC_NOT_FOUND)
                    .withBody("Employee not found with id: " + id);
        }
        // Step 2: Parse request body
        Employee inputEmployee = OBJECT_MAPPER.readValue(requestEvent.getBody(), Employee.class);
        Employee updatedEmployee = new Employee(id, inputEmployee.name(), inputEmployee.email(), inputEmployee.mobileNumber());

        Item newItem = new Item()
                .withPrimaryKey("id", updatedEmployee.id())
                .withString("name", updatedEmployee.name())
                .withString("email", updatedEmployee.email())
                .withLong("mobileNumber", updatedEmployee.mobileNumber());

        // Step 3: Update employee
        DYNAMO_DB.getTable(employeeTableName).putItem(newItem);

        // Step 4: Return response
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(HttpStatus.SC_OK)
                .withBody(OBJECT_MAPPER.writeValueAsString(updatedEmployee));

    }
}

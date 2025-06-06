package com.amsidh.mvc;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import org.apache.http.HttpStatus;

public class EmployeeDeleteFunctionApp {

    private static final DynamoDB DYNAMO_DB = new DynamoDB(AmazonDynamoDBClientBuilder.defaultClient());

    public APIGatewayProxyResponseEvent deleteEmployee(APIGatewayProxyRequestEvent requestEvent) {

        String idStr = requestEvent.getPathParameters().get("id");
        if (idStr == null) {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(HttpStatus.SC_BAD_REQUEST)
                    .withBody("Missing 'id' path parameter");
        }
        Long id = Long.parseLong(idStr);
        final String employeeTableName = System.getenv("EMPLOYEE_TABLE_NAME");
        final Table employeeTable = DYNAMO_DB.getTable(employeeTableName);

        // Step 1: Check if item exists
        final Item existsEmployee = employeeTable.getItem("id", id);
        if (existsEmployee == null) {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(HttpStatus.SC_NOT_FOUND)
                    .withBody("Employee not found with id: " + id);
        }
        // Step 2: Delete item
        employeeTable.deleteItem("id", id);
        // Step 3: Return response
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(HttpStatus.SC_NO_CONTENT)
                .withBody("Employee with ID " + id + " deleted successfully.");
    }
}

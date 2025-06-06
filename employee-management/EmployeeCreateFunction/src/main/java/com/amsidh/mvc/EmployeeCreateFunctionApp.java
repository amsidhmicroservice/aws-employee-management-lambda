package com.amsidh.mvc;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.amsidh.mvc.dto.Employee;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpStatus;

public class EmployeeCreateFunctionApp {

    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static DynamoDB DYNAMO_DB = new DynamoDB(AmazonDynamoDBClientBuilder
            .defaultClient());

    public APIGatewayProxyResponseEvent createEmployee(APIGatewayProxyRequestEvent requestEvent) throws JsonProcessingException {
        System.out.println("Called createEmployee method of EmployeeCreateFunctionApp");
        final String requestEventBody = requestEvent.getBody();
        final Employee employee = OBJECT_MAPPER.readValue(requestEventBody, Employee.class);
        final String employeeTableName = System.getenv("EMPLOYEE_TABLE_NAME");
        System.out.println("Table name is : " + employeeTableName);
        Item item = new Item()
                .withPrimaryKey("id", employee.id())
                .withString("name", employee.name())
                .withString("email", employee.email())
                .withLong("mobileNumber", employee.mobileNumber());
        final Table employeeTable = DYNAMO_DB.getTable(employeeTableName);
        employeeTable.putItem(item);
        // By default, DynamoDB does not return the saved item after a putItem
        // So, Retrieve the item after saving it.
        Item savedItem = employeeTable.getItem("id", item.get("id"));
        Employee savedEmployee = new Employee(savedItem.getLong("id"), savedItem.getString("name"), savedItem.getString("email"), savedItem.getLong("mobileNumber"));
        System.out.println("Saved employee: " + savedEmployee);
        return new APIGatewayProxyResponseEvent().withStatusCode(HttpStatus.SC_CREATED)
                .withBody(OBJECT_MAPPER.writeValueAsString(savedEmployee));
    }
}

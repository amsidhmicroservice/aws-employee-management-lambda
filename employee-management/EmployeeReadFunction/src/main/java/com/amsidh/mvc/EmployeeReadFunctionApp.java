package com.amsidh.mvc;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.ItemCollection;
import com.amazonaws.services.dynamodbv2.document.ScanOutcome;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.amsidh.mvc.dto.Employee;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

public class EmployeeReadFunctionApp {


    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static DynamoDB DYNAMO_DB = new DynamoDB(AmazonDynamoDBClientBuilder
            .defaultClient());

    public APIGatewayProxyResponseEvent readEmployee(APIGatewayProxyRequestEvent requestEvent) throws JsonProcessingException {
        System.out.println("Called readEmployee method of EmployeeReadFunctionApp");
        final String employeeTableName = System.getenv("EMPLOYEE_TABLE_NAME");
        System.out.println("Table name is : " + employeeTableName);
        ItemCollection<ScanOutcome> items = DYNAMO_DB.getTable(employeeTableName).scan();

        List<Employee> employees = new ArrayList<>();
        items.forEach(item -> {
            System.out.println("Found employee: " + item);
            employees.add(new Employee(item.getLong("id"), item.getString("name"), item.getString("email"), item.getLong("mobileNumber")));
        });

        System.out.println("Total employees found in database : " + employees.size());
        return new APIGatewayProxyResponseEvent().withStatusCode(HttpStatus.SC_OK)
                .withBody(OBJECT_MAPPER.writeValueAsString(employees));
    }
}

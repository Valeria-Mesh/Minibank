package org.example.console;

import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Scanner;

@Component
public class ConsoleListener {

    private final Scanner scanner;
    private final Map<ConsoleOperationType, OperationCommandProcessor> processorMap;

    public ConsoleListener(
            Scanner scanner,
            Map<ConsoleOperationType, OperationCommandProcessor> processorMap
    ) {
        this.scanner = scanner;
        this.processorMap = processorMap;
    }

    public void start() {
        while (true) {
            ConsoleOperationType operationType = listenOperation();
            processOperation(operationType);
        }
    }

    private ConsoleOperationType listenOperation() {
        while (true) {
            System.out.print("Type operation: ");
            String operation = scanner.nextLine();
            try {
                return ConsoleOperationType.valueOf(operation);
            } catch (IllegalArgumentException e) {
                System.out.printf("Command %s not found%n", operation);
            }
        }
    }

    private void processOperation(ConsoleOperationType operationType) {
        try {
            OperationCommandProcessor processor = processorMap.get(operationType);
            processor.processOperation();
        } catch (Exception e) {
            System.out.printf("Error executing command %s, error=%s",
                    operationType,
                    e.getMessage());
        }
    }
}

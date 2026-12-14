# COMP301 – gRPC Product Service

**Course:** COMP301 – Software Architectures  
**Assignment:** Building a gRPC-Based Product Service  
**Student Name:** Selin Yaslan 
**Student Number:** 20241604011

## Project Description

This project implements a gRPC-based Product Service using Java, Maven, and Protocol Buffers. The application provides unary and server-streaming RPC operations using an in-memory product repository containing seven products across four categories.

## Technologies

- Java 21
- Maven
- gRPC Java
- Protocol Buffers (proto3)

No database, Spring Boot, or Docker is required.

## Prerequisites

- JDK 21
- Maven 3.9.x or compatible Maven 3.x

## Build

Run the following command from the project root:

```bash
mvn clean compile
```

## Run the Server

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```

- Host: localhost
- Port: 9090

## Run the Client

Open a separate terminal and run:

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

## Implemented RPC Operations

| RPC | Type | Description |
|---|---|---|
| GetProduct | Unary | Retrieves a product by ID. |
| GetAvailableProducts | Unary | Returns all available products in a single response. |
| StreamProducts | Server streaming | Sends available products individually. |

## Error Handling

When a requested product ID does not exist, the server returns the NOT_FOUND status.

Test result:

```text
Expected error: NOT_FOUND
```

## Deadline Testing

The client uses a two-second deadline. To test deadline expiration, start the server with artificial delay enabled:

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer" -Dexec.args="--slow"
```

Run the client normally in a separate terminal.

The server introduces a three-second delay when product ID 150 is requested.

Test result:

```text
Expected error: DEADLINE_EXCEEDED
```

For normal operation, restart the server without the `--slow` argument.

## Serialization and Deserialization

A ProductRequest containing product ID 150 is serialized using `toByteArray()` and deserialized using `parseFrom()`.

Test result:

```text
Hex: 08 96 01
Decoded ID: 150
```

## Schema Evolution

The Product message was extended with a new float field named `rating`, using field number 7.

Existing field numbers were preserved. The generated Java classes were updated, sample products were assigned ratings, and the client displays the rating of each product.

## Test Results

- [x] Product lookup using three existing product IDs
- [x] Available product listing
- [x] NOT_FOUND error handling
- [x] Two-second client deadline
- [x] DEADLINE_EXCEEDED error handling
- [x] Server-streaming RPC
- [x] Protobuf serialization
- [x] Protobuf deserialization
- [x] Schema evolution with the rating field
- [x] Graceful client channel shutdown

## Incomplete Features

None. All required laboratory features have been implemented and manually tested successfully.
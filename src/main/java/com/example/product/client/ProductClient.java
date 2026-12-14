package com.example.product.client;

import com.example.product.*;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * TODO: Connect to localhost:9090 using a ManagedChannel and generated stub(s).
 * Implement the unary calls, NOT_FOUND handling, a two-second deadline,
 * server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ManagedChannel.
        // TODO: Create generated blocking/asynchronous stub(s).
        // TODO: Test GetProduct and GetAvailableProducts.
        // TODO: Test NOT_FOUND and withDeadlineAfter(2, TimeUnit.SECONDS).
        // TODO: Consume StreamProducts and display products as they arrive.
        // TODO: Shut down the channel in a finally block.
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(HOST, PORT)
                .usePlaintext()
                .build();

        try {

            ProductServiceGrpc.ProductServiceBlockingStub stub =
                    ProductServiceGrpc.newBlockingStub(channel);

            ProductListRequest emptyRequest =
                    ProductListRequest.newBuilder().build();


            System.out.println("=== GetProduct ===");

            for (int id : new int[]{101, 102, 103}) {

                Product product = stub.getProduct(request(id));

                printProduct(product);
            }


            System.out.println("\n=== GetAvailableProducts ===");

            ProductListResponse response =
                    stub.getAvailableProducts(emptyRequest);

            for (Product product : response.getProductsList()) {
                printProduct(product);
            }



            System.out.println("\n=== NOT_FOUND test ===");

            try {
                stub.getProduct(request(999));

                throw new IllegalStateException(
                        "Expected NOT_FOUND");

            } catch (StatusRuntimeException e) {

                if (e.getStatus().getCode()
                        != Status.Code.NOT_FOUND) {
                    throw e;
                }

                System.out.println("Expected error: NOT_FOUND");
            }


            System.out.println("\n=== Deadline test ===");

            try {

                Product product = stub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(request(150));

                printProduct(product);

                System.out.println(
                        "Completed within deadline (normal mode)");

            } catch (StatusRuntimeException e) {

                if (e.getStatus().getCode()
                        != Status.Code.DEADLINE_EXCEEDED) {
                    throw e;
                }

                System.out.println(
                        "Expected error: DEADLINE_EXCEEDED");
            }


            System.out.println("\n=== StreamProducts ===");

            Iterator<Product> iterator =
                    stub.streamProducts(emptyRequest);

            while (iterator.hasNext()) {
                printProduct(iterator.next());
            }

            System.out.println("Stream completed.");


            System.out.println("\n=== Serialization ===");

            ProductRequest original = request(150);

            byte[] data = original.toByteArray();

            System.out.print("Hex: ");

            for (byte value : data) {
                System.out.printf("%02X ", value & 0xFF);
            }

            System.out.println();

            ProductRequest decoded =
                    ProductRequest.parseFrom(data);

            System.out.println(
                    "Decoded ID: " + decoded.getProductId());

            if (decoded.getProductId() != 150) {
                throw new IllegalStateException(
                        "Incorrect decoded ID");
            }

        } finally {

            channel.shutdown();

            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }
    }


    private static ProductRequest request(int id) {

        return ProductRequest.newBuilder()
                .setProductId(id)
                .build();
    }


    private static void printProduct(Product product) {

        System.out.printf(
                "ID: %d | Name: %s | Description: %s | Price: %.2f | "
                        + "Available: %b | Category: %s | Rating: %.1f%n",

                product.getProductId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getAvailable(),
                product.getCategory(),
                product.getRating()
        );
    }
}

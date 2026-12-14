package com.example.product.server;

import com.example.product.repository.ProductRepository;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;

import java.net.InetSocketAddress;
import java.util.Arrays;

/** TODO: Create and start the gRPC server on port 9090. */
public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ProductRepository and ProductServiceImpl.
        // TODO: Build the server, register the service and start it.
        // TODO: Keep the server running and add a shutdown hook.
        boolean slowMode =
                Arrays.asList(args).contains("--slow");

        ProductRepository repository =
                new ProductRepository();

        ProductServiceImpl service =
                new ProductServiceImpl(repository, slowMode);

        Server server = NettyServerBuilder
                .forAddress(new InetSocketAddress("localhost", PORT))
                .addService(service)
                .build()
                .start();

        System.out.println(
                "Product server started on localhost:" + PORT);

        System.out.println(
                "Deadline test mode: " + slowMode);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            server.shutdown();
        }));

        server.awaitTermination();
    }

}

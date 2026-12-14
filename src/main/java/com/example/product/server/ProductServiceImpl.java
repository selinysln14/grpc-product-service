package com.example.product.server;

import com.example.product.*;
import com.example.product.repository.ProductRepository;

import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.Optional;

/**
 * TODO: After defining product.proto and generating sources, extend the
 * generated ProductServiceGrpc.ProductServiceImplBase class.
 *
 * Implement the three RPC methods required by the lab handout:
 * - GetProduct: unary response; use NOT_FOUND for an unknown ID.
 * - GetAvailableProducts: return one response containing available products.
 * - StreamProducts: send available products individually to the observer.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase{

    private final ProductRepository repository;
    private final boolean slowMode;

    public ProductServiceImpl(ProductRepository repository) {
        this(repository, false);
    }

    // TODO: Extend the generated service base class and override RPC methods.
    public ProductServiceImpl(
            ProductRepository repository,
            boolean slowMode) {

        this.repository = repository;
        this.slowMode = slowMode;
    }

    @Override
    public void getProduct(
            ProductRequest request,
            StreamObserver<Product> responseObserver) {

        int id = request.getProductId();

        // Artificial delay for deadline testing
        if (slowMode && id == 150) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                responseObserver.onError(
                        Status.CANCELLED
                                .withDescription("Operation interrupted")
                                .asRuntimeException()
                );
                return;
            }

            if (Context.current().isCancelled()) {
                return;
            }
        }

        Optional<Product> product = repository.findById(id);

        if (product.isEmpty()) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(
                                    "Product " + id + " not found")
                            .asRuntimeException()
            );
            return;
        }

        responseObserver.onNext(product.get());
        responseObserver.onCompleted();
    }

    @Override
    public void getAvailableProducts(
            ProductListRequest request,
            StreamObserver<ProductListResponse> responseObserver) {

        ProductListResponse response =
                ProductListResponse.newBuilder()
                        .addAllProducts(repository.findAvailable())
                        .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void streamProducts(
            ProductListRequest request,
            StreamObserver<Product> responseObserver) {

        try {
            for (Product product : repository.findAvailable()) {

                if (Context.current().isCancelled()) {
                    return;
                }

                responseObserver.onNext(product);
            }

            responseObserver.onCompleted();

        } catch (RuntimeException e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Could not stream products" )
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}

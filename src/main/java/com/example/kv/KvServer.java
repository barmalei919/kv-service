package com.example.kv;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.tarantool.driver.TarantoolClient;
import io.tarantool.driver.TarantoolClientBuilder;
import io.tarantool.driver.api.sync.TarantoolSyncClient;

public class KvServer {

    public static void main(String[] args) throws Exception {

        TarantoolClientConfig config = new TarantoolClientConfig();

        TarantoolClient client = new TarantoolClientBuilder()
                .withAddress("localhost", 3301)
                .withConfig(config)
                .build();

        TarantoolSyncClient syncClient = client.sync();

        TarantoolRepository repository = new TarantoolRepository(client);

        Server server = ServerBuilder.forPort(9090)
                .addService(new KvServiceImpl(repository))
                .build();

        server.start();
        System.out.println("gRPC server started on 9090");

        server.awaitTermination();
    }
}
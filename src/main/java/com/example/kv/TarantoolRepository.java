package com.example.kv;

import io.tarantool.driver.api.TarantoolClient;
import io.tarantool.driver.api.sync.TarantoolSyncClient;

import java.util.List;
import java.util.Optional;

public class TarantoolRepository {

    private final TarantoolSyncClient client;
    private static final String SPACE = "kv";

    public TarantoolRepository(TarantoolClient client) {
        this.client = client.syncOps();
    }

    public void put(String key, byte[] value) {
        client.upsert(
                SPACE,
                List.of(key, value),
                List.of(List.of("=", 1, value))
        );
    }

    public Optional<byte[]> get(String key) {
        var result = client.select(SPACE, "primary", List.of(key));

        if (result.isEmpty()) return Optional.empty();

        List<?> tuple = result.get(0);
        return Optional.ofNullable((byte[]) tuple.get(1));
    }

    public void delete(String key) {
        client.delete(SPACE, "primary", List.of(key));
    }

    public List<List<?>> range(String from, String to) {
        var result = client.select(SPACE, "primary", List.of(from));

        return result.stream()
                .filter(t -> ((String) t.get(0)).compareTo(to) <= 0)
                .toList();
    }

    public long count() {
        return client.select(SPACE, "primary", List.of()).size();
    }
}
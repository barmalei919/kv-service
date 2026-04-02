package com.example.kv;

import com.google.protobuf.ByteString;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import com.example.kv.TarantoolRepository;

import java.util.List;

public class KvServiceImpl extends KvServiceGrpc.KvServiceImplBase {

    private final TarantoolRepository repository;

    public KvServiceImpl(TarantoolRepository repository) {
        this.repository = repository;
    }

    @Override
    public void put(KvProto.PutRequest request, StreamObserver<KvProto.PutResponse> responseObserver) {

        byte[] value = request.getValue().isEmpty() ? null : request.getValue().toByteArray();
        repository.put(request.getKey(), value);

        responseObserver.onNext(KvProto.PutResponse.newBuilder().build());
        responseObserver.onCompleted();
    }

    @Override
    public void get(KvProto.GetRequest request, StreamObserver<KvProto.GetResponse> responseObserver) {

        var result = repository.get(request.getKey());

        KvProto.GetResponse.Builder builder = KvProto.GetResponse.newBuilder();

        if (result.isPresent()) {
            byte[] value = result.get();
            if (value != null) {
                builder.setValue(ByteString.copyFrom(value));
            }
            builder.setFound(true);
        } else {
            builder.setFound(false);
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void delete(KvProto.DeleteRequest request, StreamObserver<KvProto.DeleteResponse> responseObserver) {

        repository.delete(request.getKey());

        responseObserver.onNext(KvProto.DeleteResponse.newBuilder().build());
        responseObserver.onCompleted();
    }

    @Override
    public void range(KvProto.RangeRequest request, StreamObserver<KvProto.RangeResponse> responseObserver) {

        List<List<?>> list = repository.range(request.getKeySince(), request.getKeyTo());

        for (List<?> tuple : list) {
            String key = (String) tuple.get(0);
            byte[] value = (byte[]) tuple.get(1);

            KvProto.RangeResponse.Builder builder =
                    KvProto.RangeResponse.newBuilder().setKey(key);

            if (value != null) {
                builder.setValue(ByteString.copyFrom(value));
            }

            responseObserver.onNext(builder.build());
        }

        responseObserver.onCompleted();
    }

    @Override
    public void count(KvProto.CountRequest request, StreamObserver<KvProto.CountResponse> responseObserver) {

        long count = repository.count();

        responseObserver.onNext(
                KvProto.CountResponse.newBuilder()
                        .setCount(count)
                        .build()
        );
        responseObserver.onCompleted();
    }
}
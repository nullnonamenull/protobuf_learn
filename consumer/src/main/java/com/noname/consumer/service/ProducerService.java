package com.noname.consumer.service;

import com.noname.proto.ShopProto;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ProducerService {

    private final RestClient restClient;

    public ProducerService(RestClient restClient) {
        this.restClient = restClient;
    }

    public ShopProto.Order getData() {
        byte[] response = restClient
                .get()
                .uri("http://localhost:8080/produce/data")
                .accept(MediaType.parseMediaType("application/x-protobuf"))
                .retrieve()
                .body(byte[].class);

        try {
            return ShopProto.Order.parseFrom(response);
        } catch (Exception e) {
            throw new RuntimeException("Błąd parsowania Protobuf", e);
        }
    }
}
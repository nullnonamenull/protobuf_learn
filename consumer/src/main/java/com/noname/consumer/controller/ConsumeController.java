package com.noname.consumer.controller;

import com.google.protobuf.util.JsonFormat;
import com.noname.consumer.service.ProducerService;
import com.noname.proto.ShopProto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/consume")
public class ConsumeController {

    private final ProducerService producerService;

    public ConsumeController(ProducerService producerService) {
        this.producerService = producerService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> consume() throws Exception {
        ShopProto.Order order = producerService.getData();
        StringBuilder info = new StringBuilder();
        String json = JsonFormat.printer()
                .includingDefaultValueFields()
                .print(order);
        info.append(json);
        return ResponseEntity.ok(info.toString());
    }

}
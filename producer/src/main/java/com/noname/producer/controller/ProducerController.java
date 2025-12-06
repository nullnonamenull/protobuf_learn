package com.noname.producer.controller;

import com.noname.proto.ShopProto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/produce/data")
public class ProducerController {

    private final Random random;

    public ProducerController(Random random) {
        this.random = random;
    }

    @GetMapping(produces = "application/x-protobuf")
    public ResponseEntity<byte[]> produceData() {

        //produkty (REPEATED)
        ShopProto.Product product1 = ShopProto.Product.newBuilder()
                .setProductId("PROD-001")
                .setName("Laptop Dell XPS")
                .setPrice(4999.99)
                .setQuantity(2)
                .setInStock(true)
                .setDescription("Najlepszy laptop na rynku") // OPTIONAL
                .build();

        ShopProto.Product product2 = ShopProto.Product.newBuilder()
                .setProductId("PROD-002")
                .setName("Mysz Logitech")
                .setPrice(199.99)
                .setQuantity(1)
                .setInStock(true)
                .build(); // description (optional)

        // 2. Adres (NESTED)
        ShopProto.Address address = ShopProto.Address.newBuilder()
                .setStreet("Floriańska 10")
                .setCity("Kraków")
                .setPostalCode("31-021")
                .setCountry("Polska")
                .build();

        // 3. Klient (NESTED + REPEATED previous_orders)
        ShopProto.Customer customer = ShopProto.Customer.newBuilder()
                .setCustomerId("CUST-12345")
                .setName("Jan Kowalski")
                .setEmail("jan.kowalski@example.com")
                .setAddress(address)
                .addPreviousOrders("ORDER-001")
                .addPreviousOrders("ORDER-002")
                .addPreviousOrders("ORDER-003")
                .build();

        // 4. Płatność (ONEOF - tylko jedna metoda!)
        boolean useCreditCard = random.nextBoolean();

        ShopProto.Order.Builder orderBuilder = ShopProto.Order.newBuilder()
                .setOrderId("ORD-" + UUID.randomUUID().toString().substring(0, 8))
                .setStatus(ShopProto.OrderStatus.PROCESSING) // ENUM
                .addProducts(product1) // REPEATED
                .addProducts(product2)
                .putMetadata("source", "mobile_app") // MAP
                .putMetadata("device", "iPhone 15")
                .putMetadata("version", "2.3.1")
                .setCustomer(customer)
                .setPromoCode("BLACKFRIDAY2025")
                .setCreatedAt(com.google.protobuf.Timestamp.newBuilder()
                        .setSeconds(System.currentTimeMillis() / 1000)
                        .build())
                .addTags("electronics")
                .addTags("express-shipping")
                .addTags("gift-wrap");

        // ONEOF - tylko jedno z dwóch!
        if (useCreditCard) {
            orderBuilder.setCreditCard(ShopProto.CreditCard.newBuilder()
                    .setCardNumber("4532-****-****-1234")
                    .setCvv("***")
                    .setExpiry("12/26")
                    .build());
        } else {
            orderBuilder.setPaypal(ShopProto.PayPal.newBuilder()
                    .setEmail("jan.kowalski@paypal.com")
                    .setTransactionId("TXN-" + UUID.randomUUID())
                    .build());
        }

        // 5. Statystyki (NESTED + MAP)
        ShopProto.Statistics stats = ShopProto.Statistics.newBuilder()
                .setTotalItems(3)
                .setTotalValue(5399.97)
                .putCategoryCounts("electronics", 2)
                .putCategoryCounts("accessories", 1)
                .build();

        orderBuilder.setStats(stats);

        ShopProto.Order order = orderBuilder.build();

        return ResponseEntity.ok(order.toByteArray());
    }

}
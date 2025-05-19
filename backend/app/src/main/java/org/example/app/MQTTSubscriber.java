package org.example.app;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivemq.client.mqtt.MqttGlobalPublishFilter;
import com.hivemq.client.mqtt.mqtt5.Mqtt5BlockingClient.Mqtt5Publishes;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish;
import org.example.app.database.DataRepository;
import org.example.app.database.JooqDataRepository;
import org.example.app.dto.DataDto;

public class MQTTSubscriber {

    private static final ObjectMapper mapper = new ObjectMapper();
    private final DataRepository dataRepo = new JooqDataRepository();

    public MQTTSubscriber() throws Exception {
        final var blockingClient = Mqtt5Client.builder()
                .identifier("blocking-subscriber") 
                .serverHost("broker.emqx.io") 
                .serverPort(1883) 
                .buildBlocking(); 

        try (final Mqtt5Publishes publishes = blockingClient.publishes(MqttGlobalPublishFilter.ALL)) { 
            try {
                blockingClient.connect(); 
            } catch (final Exception e) {
                System.out.println("Error while connecting!"); 
                throw e; 
            }
            System.out.println("Successfully connected!"); 

            try {
                blockingClient.subscribeWith().topicFilter("mistermister/topic/boundary").send();
                // we subscribe to one topic
                blockingClient.subscribeWith().topicFilter("mistermister/topic/readings").send();
                blockingClient.subscribeWith().topicFilter("mistermister/topic/desired").send();
                blockingClient.subscribeWith().topicFilter("mistermister/topic/mode").send();
            } catch (final Exception e) {
                System.out.println("Error while subscribing!"); 
                throw e; 
            }
            System.out.println("Successfully subscribed!"); 

            while (true) { 
                final Mqtt5Publish publish = publishes.receive();
                String payload = new String(publish.getPayloadAsBytes(), UTF_8);
                WebSocketEndpoint.forwardMessage(payload);
                //for saving objects to database
                DataDto dto = mapper.readValue(payload, DataDto.class);
                dataRepo.save(dto);
            }
        }
    }
}
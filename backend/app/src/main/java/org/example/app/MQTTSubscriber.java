package org.example.app;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.hivemq.client.mqtt.MqttGlobalPublishFilter;
import com.hivemq.client.mqtt.mqtt5.Mqtt5BlockingClient.Mqtt5Publishes;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish;

public class MQTTSubscriber {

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
                blockingClient.subscribeWith().topicFilter("mistermister/topic/humidity").send(); 
                blockingClient.subscribeWith().topicFilter("mistermister/topic/temperature").send();
                blockingClient.subscribeWith().topicFilter("mistermister/topic/boundary").send();
                blockingClient.subscribeWith().topicFilter("mistermister/topic/desired").send();
                blockingClient.subscribeWith().topicFilter("mistermister/topic/mode").send();
            } catch (final Exception e) {
                System.out.println("Error while subscribing!"); 
                throw e; 
            }
            System.out.println("Successfully subscribed!"); 

            while (true) { 
                final Mqtt5Publish publish = publishes.receive(); 
                String topic = publish.getTopic().toString();
                String payload = new String(publish.getPayloadAsBytes(), UTF_8);
                System.out.println("Received payload from topic " + topic + ": " + payload);
                WebSocketEndpoint.forwardMessage(topic, payload); // e.g. "{topic: temperature, value: 23}"
            }
        }
    }
}
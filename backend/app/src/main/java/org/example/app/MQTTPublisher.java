package org.example.app;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish;

public class MQTTPublisher {
    public MQTTPublisher() {
        final var blockingClient = Mqtt5Client.builder()
            .identifier("blocking-publisher")          // Blocking as opposed to async or reactive
            .serverHost("broker.emqx.io")                // Address
            .serverPort(1883)                                                   
            .buildBlocking();                                   // Finish build process

        try {
            blockingClient.connect();                               // Establish connection to the broker
        } catch (final Exception e) {
            System.out.println("Error while connecting!");
            throw e;
        }
        System.out.println("Successfully connected!");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        for (int i = 0; i < 50; i++) {                               // Try to publish three test messages
            try {
                Thread.sleep(250);
                try {
                    final Mqtt5Publish publish = Mqtt5Publish.builder()
                        .topic("test/test/test")
                        .payload(("Test mister #" + (i + 1)).getBytes(UTF_8))       // The payload, aka message, takes bytes as parameter.
                        .qos(MqttQos.AT_LEAST_ONCE)
                        .build();                                                   // Compile the command
                    blockingClient.publish(publish);                               // publish message
                } catch (final Exception e) {
                    System.out.println("Error while publishing!");
                    throw e;
                }
            } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        }
        System.out.println("Successfully published!");
        try {
            blockingClient.disconnect();
        } catch (final Exception e) {
            System.out.println("Error while disconnecting!");
            throw e;
        }
        System.out.println("Successfully disconnected!");
    }
}

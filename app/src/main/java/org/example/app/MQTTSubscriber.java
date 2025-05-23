package org.example.app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivemq.client.mqtt.MqttGlobalPublishFilter;
import com.hivemq.client.mqtt.mqtt5.Mqtt5BlockingClient.Mqtt5Publishes;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish;
import lombok.extern.slf4j.Slf4j;
import org.example.app.database.DataRepository;
import org.example.app.database.JooqDataRepository;
import org.example.app.dto.DataDto;

import java.util.function.Consumer;

import static java.nio.charset.StandardCharsets.UTF_8;

@Slf4j
public class MQTTSubscriber {

    private static final ObjectMapper mapper = new ObjectMapper();
    private final DataRepository dataRepo = new JooqDataRepository();

    public MQTTSubscriber() {
        final var asyncClient = Mqtt5Client.builder()
                .identifier("blocking-subscriber")
                .serverHost("broker.emqx.io")
                .serverPort(1883)
                .buildAsync();

        asyncClient.connect().whenComplete((connectResult, exception) -> {
            if (exception == null) {
                log.info("Connected to MQTT broker: {}", connectResult);
                asyncClient.subscribeWith().topicFilter("mistermister/topic/readings").callback(mqtt5Publish -> {
                    String payload = new String(mqtt5Publish.getPayloadAsBytes());
                    log.info(payload);

                    //Sending real-time readings to frontend
                    WebSocketEndpoint.forwardMessage(payload);

                    //Turning readings into a DTO for DB entry.
                    DataDto dto;
                    try {
                        dto = mapper.readValue(payload, DataDto.class);
                        dataRepo.save(dto);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                }).send();
            } else {
                log.error("Unable to connect to mqtt", exception);
            }
        });
    }
}
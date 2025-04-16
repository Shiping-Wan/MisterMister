import com.hivemq.client.mqtt.MqttGlobalPublishFilter;
import com.hivemq.client.mqtt.mqtt5.Mqtt5BlockingClient.Mqtt5Publishes;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish;
import static java.nio.charset.StandardCharsets.UTF_8;

public class MQTTSubscriber {

    public static void main(final String[] args) throws Exception {
        final var blockingClient = Mqtt5Client.builder()
                .identifier("blocking-subscriber") 
                .serverHost("test.mosquitto.org") 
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
                blockingClient.subscribeWith().topicFilter("mister/mister").send(); 
            } catch (final Exception e) {
                System.out.println("Error while subscribing!"); 
                throw e; 
            }
            System.out.println("Successfully subscribed!"); 

            while (true) { 
                final Mqtt5Publish publish = publishes.receive(); 
                System.out.println("Received publish with payload: " + new String(publish.getPayloadAsBytes(), UTF_8)); 
            }
        }
    }
}
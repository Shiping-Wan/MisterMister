import mqtt from 'mqtt';

// Publish via 8083 port but subscribe on 1883 port. Port 1883 is for standalone MQTT clients (like our Wio Terminal).
// Port 8083 is for MQTT over WebSockets. Under the hood, both ports use a different protocol.

export const client = mqtt.connect('wss://broker.emqx.io:8084/mqtt');
const TOPIC_BOUNDARY = 'mistermister/topic/boundary';
const TOPIC_DESIRED = 'mistermister/topic/desired';
const TOPIC_MODE = 'mistermister/topic/mode';

client.on('connect', () => {
    console.log("Connected to EMQX broker.");
});

export function publishLowerBoundary(boundary: number) {
    client.publish(TOPIC_BOUNDARY, boundary.toString())
};

export function publishDesiredHumidity(desired: number) {
    client.publish(TOPIC_DESIRED, desired.toString())
};

export function publishMode(mode: string) {
    client.publish(TOPIC_MODE, mode)
}
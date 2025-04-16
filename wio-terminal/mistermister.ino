#include "wifimqtt.h"
#include "TFT_eSPI.h"

TFT_eSPI tft;

void setup() {
    Serial.begin(115200);
    tft.begin();
    tft.fillScreen(TFT_BLACK);
    tft.setRotation(3);

    Serial.println();
    setupWifi();
    client.setServer(mqttServer, 1883);
    client.setCallback(callback);
}

void loop() {
    //READINGS
    float tempReading; //Will implement when time
    int humidReading; //Will implement when time

    if (!client.connected()) {
        setupMqtt();
    }
    client.loop();

    if (mqttConnected) {
        client.publish(TOPIC_PUB_TEMPERATURE, String(tempReading).c_str());
        client.publish(TOPIC_PUB_HUMIDITY, String(humidReading).c_str());
    }
}
#include "wifimqtt.h"
#include "TFT_eSPI.h"

TFT_eSPI tft;

void setUpDisplay() {
  tft.begin();
    tft.fillScreen(TFT_BLACK);
    tft.setRotation(3);
    tft.setTextSize(2);
    tft.setTextWrap(true);
}

void setUpWifi() {
    String connectingWiFiMessage = String("Connecting to Wi-Fi'") + ssid + "'...";
    wioPrintCenter(connectingWiFiMessage);
    connectToWifi();
    wioPrintCenter("Connected!");
}

void setup() {
    Serial.begin(115200);
    setUpDisplay();
    setUpWifi();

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
        client.publish(TOPIC_PUB_TEMP, String(tempReading).c_str());
        client.publish(TOPIC_PUB_HUMIDITY, String(humidReading).c_str());
    }
}
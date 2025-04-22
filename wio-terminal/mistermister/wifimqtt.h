#ifndef MQTT_H                                        
#define MQTT_H

#include "rpcWiFi.h"
#include "PubSubClient.h"
#include "TFT_eSPI.h"
    
extern WiFiClient wioClient;
extern PubSubClient client;
extern TFT_eSPI tft;

extern const char* ssid;
extern const char* password;
extern const char* mqttServer;

extern const int screenHeight;
extern const int screenWidth;

extern const char* TOPIC_PUB_TEMP;
extern const char* TOPIC_PUB_HUMIDITY;
extern const char* TOPIC_SUB_HUMID_TOGGLE;

extern bool mqttConnected;

extern void connectToWifi();
extern void wioPrintCenter(String text, bool willClearScreen = true);
extern void setupMqtt();
extern void callback(char* topic, byte* payload, unsigned int length);

#endif
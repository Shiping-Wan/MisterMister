#ifndef MQTT_H                                        
#define MQTT_H

#include "rpcWiFi.h"
#include "PubSubClient.h"
#include "TFT_eSPI.h"
#include "Grove_Temperature_And_Humidity_Sensor.h"

extern WiFiClient wioClient;
extern PubSubClient client;
extern TFT_eSPI tft;

//Wifi
extern const char* SSID;
extern const char* WIFI_PASSWORD;

//MQTT
extern const char* MQTT_SERVER;
extern const char* TOPIC_READINGS;
extern const char* TOPIC_TOGGLE;
extern const char* TOPIC_MODE;
extern const char* TOPIC_DESIRED;
extern const char* CLIENT_ID;
extern const char* TOPIC_BOUNDARY;

//Sensors
extern DHT climateSensor;
extern const int ATOMIZER_PIN;
extern const int SWITCH_PIN;
extern const int SPEAKER_PIN;
extern bool isAutomatic;
extern int desiredHumidity;
extern const int DESIRED_HUMIDITY_OFFSET;
extern int lowBoundary;
extern bool newBoundaryReceived;
extern bool notification;

//Display
extern const int SCREEN_HEIGHT;
extern const int SCREEN_WIDTH;
extern const int TEMP_X;
extern const int TEMP_Y;
extern const int HUMIDITY_X;
extern const int HUMIDITY_Y;
extern const int LINE_Y;

extern void connectToWifi();
extern void wioPrintCenter(String text, bool willClearScreen = true);
extern int connectToMQTT();
extern void callback(char* topic, byte* payload, unsigned int length);
extern void showAlert();
extern void clearAlert();

extern String formJson(int temperature, float humidity);

#endif
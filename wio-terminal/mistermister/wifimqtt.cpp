#include "wifimqtt.h"

#include <rpcWiFi.h>
#include "TFT_eSPI.h"
#include <PubSubClient.h>
 
//Creating connection objects
WiFiClient wioClient;
PubSubClient client(wioClient);

//Network Login & MQTT Broker URL
const char* ssid = "Stardew";           // WiFi Name
const char* password = "Junimoes";   // WiFi Password
const char* mqttServer = "test.mosquitto.org";  // MQTT Broker 

//Topics
const char* TOPIC_PUB_TEMP = "mistermister/topic/temperature";
const char* TOPIC_PUB_HUMIDITY = "mistermister/topic/humidity";
const char* TOPIC_SUB_HUMID_TOGGLE = "mistermister/topic/humidtoggle";

//LCD Screen measurements
const int screenWidth = 320;
const int screenHeight = 240;

bool mqttConnected = false;
 
void connectToWifi() {
  delay(10);

  WiFi.begin(ssid, password);  // Start trying to connect to WiFi on a new thread
 
  while (WiFi.status() != WL_CONNECTED) {  // Wait until connection is successful
    delay(500);
    Serial.print("Connecting to WiFi.");
  }
   Serial.println("\nWiFi connected");
 
  Serial.println("This device's local IP address: ");
  Serial.println(WiFi.localIP()); 
}

void setupMqtt() {
    // Loop until we're reconnected
    while (!client.connected()) {
      Serial.print("Attempting MQTT connection...");
      
      // Create a random client ID
      String clientId = "mmwioterminal";
      clientId += String(random(0xffff), HEX);
      
      // Attempt to connect
      if (client.connect(clientId.c_str())) {
        Serial.println("connected");
        
        // Once connected, publish connection message
        client.publish("mistermister/topic/test", "Wio Terminal Connected :)");
        
        //Subscribing
        client.subscribe("mistermister/topic/temperature");
        client.subscribe("mistermister/topic/humidity");

        mqttConnected = true;

      } else {
        mqttConnected = false;
        Serial.print("failed, rc=");
        Serial.print(client.state());
        Serial.println(" try again in 5 seconds");
        // Wait 5 seconds before retrying
        delay(5000);
      }
    }
  }

void wioPrintCenter(String text, bool willClearScreen) {
  if (willClearScreen) tft.fillScreen(TFT_BLACK);
  tft.setCursor((screenHeight - tft.textWidth(text)) / 2, screenWidth / 2);
  tft.print(text);
}
 
void callback(char* topic, byte* payload, unsigned int length) {
  Serial.print("Message arrived [");
  Serial.print(topic);
  Serial.print("] ");
  char buff_p[length];
  for (int i = 0; i < length; i++) {
    Serial.print((char)payload[i]);
    buff_p[i] = (char)payload[i];
  }

  Serial.println();
  buff_p[length] = '\0';
  String msg_p = String(buff_p);
}
 

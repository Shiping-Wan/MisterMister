#include wifimqtt.h

#include <rpcWiFi.h>
#include "TFT_eSPI.h"
#include <PubSubClient.h>
 
//Creating connection objects
WiFiClient wioClient;
PubSubClient client(wioClient);

//Network Login & MQTT Broker URL
const char* ssid = "Sebastian";           // WiFi Name
const char* password = "tntanitt7vjce";   // WiFi Password
const char* mqttServer = "test.mosquitto.org";  // MQTT Broker URL

//Topics
const char* TOPIC_PUB_TEMP = "mistermister/topic/temperature";
const char* TOPIC_PUB_HUMIDITY = "mistermister/topic/humidity";
const char* TOPIC_SUB_HUMID_TOGGLE = "mistermister/topic/humidtoggle";

bool mqttConnected = false;
 
void setupWifi() {
  delay(10);
 
  tft.setTextSize(2);
  tft.setCursor((320 - tft.textWidth("Connecting to Wi-Fi..")) / 2, 120);
  tft.print("Connecting to Wi-Fi..");

  WiFi.begin(ssid, password);  // Connecting WiFi
 
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
 
  Serial.println("");
  Serial.println("WiFi connected");
 
  tft.fillScreen(TFT_BLACK);
  tft.setCursor((320 - tft.textWidth("Connected!")) / 2, 120);
  tft.print("Connected!");
 
  Serial.println("IP address: ");
  Serial.println(WiFi.localIP());  // Display Local IP Address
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
        client.subscribe("mistermister/topic/temperature")
        client.subscribe("mistermister/topic/humidity")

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
  tft.fillScreen(TFT_BLACK);
  tft.setCursor((320 - tft.textWidth("MQTT Message")) / 2, 90);
  tft.print("MQTT Message: ");
  tft.setCursor((320 - tft.textWidth(msg_p)) / 2, 120);
  tft.print(msg_p);  // Print receved payload
}
 

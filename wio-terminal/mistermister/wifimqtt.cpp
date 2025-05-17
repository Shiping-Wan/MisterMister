#include "wifimqtt.h"
#include <rpcWiFi.h>
#include "TFT_eSPI.h"
#include <PubSubClient.h>
#include "Grove_Temperature_And_Humidity_Sensor.h"

//Creating connection objects
WiFiClient wioClient;
PubSubClient client(wioClient);

//Wifi
const char* SSID = "Redmi Note 13 Pro+ 5G";           // WiFi Name
const char* WIFI_PASSWORD = "ifv89tqeihytzcc";   // WiFi Password

//MQTT
const char* MQTT_SERVER = "broker.emqx.io";
const char* TOPIC_TEMP = "mistermister/topic/temperature";
const char* TOPIC_HUMIDITY = "mistermister/topic/humidity";
const char* TOPIC_TOGGLE = "mistermister/topic/toggle";
const char* TOPIC_MODE = "mistermister/topic/mode";
const char* TOPIC_DESIRED = "mistermister/topic/desired";
const char* TOPIC_BOUNDARY = "mistermister/topic/boundary";  
const char* CLIENT_ID = "wioTerminalGroup1";

//Sensors
DHT climateSensor(A0, DHT11); //A0 is the pin and DHT11 is the type of sensor.
const int SWITCH_PIN = 2;   // D2
const int ATOMIZER_PIN = 8; // D8
const int SPEAKER_PIN = 3; // D3
bool isAutomatic = false;
int desiredHumidity;
int lowBoundary;
bool newBoundaryReceived = false;
bool notification = false;
const int DESIRED_HUMIDITY_OFFSET = 5;

//Screen
const int SCREEN_WIDTH = 320;
const int SCREEN_HEIGHT = 240;
const int TEMP_X = 10;
const int TEMP_Y = 10;
const int HUMIDITY_X = 10;
const int HUMIDITY_Y = tft.fontHeight() + TEMP_Y + 10;
const int LINE_Y = HUMIDITY_Y + 20;

void connectToWifi() {
  delay(10);

  WiFi.begin(SSID, WIFI_PASSWORD);  // Start trying to connect to WiFi (on a new thread ?)

  Serial.println("Connecting to WiFi.");
  while (WiFi.status() != WL_CONNECTED) {  // Wait until connection is successful
    delay(500);
  }
   Serial.println("WiFi connected.");

  Serial.println("This device's local IP address: ");
  Serial.println(WiFi.localIP());
}

int connectToMQTT() {
  // Loop until we're connected
  Serial.println("Attempting MQTT connection...");
  int attempts = 1;
  while (!client.connect(CLIENT_ID)) {       // connect() attempts to connect, but also returns a boolean. Can hence be cleverly used this way.

    Serial.println("Failed attempt #" + String(attempts));
    Serial.print("State value: ");
    Serial.println(client.state());
    Serial.println("Trying again.");
    delay(500);
    attempts += 1;
  }
  Serial.println("MQTT Connection established in " + String(attempts) + " attempt(s).");

  return attempts;
}

void wioPrintCenter(String text, bool willClearScreen) {      // willClearScreen defaults to true. See header file. (.h)
  if (willClearScreen) tft.fillScreen(TFT_BLACK);
  tft.setCursor((SCREEN_WIDTH - tft.textWidth(text)) / 2, SCREEN_HEIGHT / 2);
  tft.print(text);
}
 
void callback(char* topic, byte* payload, unsigned int length) {
  // Print the topic name
  Serial.print("Message arrived [");
  Serial.print(topic);
  Serial.print("] ");

  // Payload is an array of bytes (not a normal string), so we copy it to a new char array
  char buff_p[length + 1]; // +1 to leave space for '\0' (null terminator)

  // Copy each byte into buff_p and also print the character
  for (unsigned int i = 0; i < length; i++) {
    Serial.print((char)payload[i]);
    buff_p[i] = (char)payload[i];
  }

  Serial.println();
  buff_p[length] = '\0'; // Add the null terminator to make it a valid string
  String msg_p = String(buff_p);
  Serial.print(msg_p);

  // Check if the message is from the topic we're interested in
  // "strcmp" compares two strings (letter by letter), returns 0 if they're the same
  if (strcmp(topic, TOPIC_MODE) == 0) {
    if(msg_p.equalsIgnoreCase("true")) {
      isAutomatic = true;
    } else if (msg_p.equalsIgnoreCase("false")){
      isAutomatic = false;
    }
  }

  String message = String((char*)payload);

  if (strcmp(topic, TOPIC_BOUNDARY) == 0) {
    lowBoundary = message.toInt();
  }

  if (strcmp(topic, TOPIC_DESIRED) == 0) {
    // Convert the incoming payload to an integer.
    desiredHumidity = atoi(msg_p.c_str());
  }
}

void showAlert() {
  String message = "Air humidity is LOW!";
  int msgWidth = tft.textWidth(message);
  int msgHeight = 20;
  int rectX = (SCREEN_WIDTH - msgWidth - 20) / 2;
  int rectY = (SCREEN_HEIGHT - msgHeight) / 2;

  tft.fillRect(rectX, rectY, msgWidth + 20, msgHeight, TFT_RED);
  tft.setTextColor(TFT_WHITE, TFT_RED);
  tft.drawString(message, (SCREEN_WIDTH - msgWidth) / 2, rectY);

  tft.setTextColor(TFT_WHITE, TFT_BLACK);
}

void clearAlert() {
  String message = ":)";
  int msgWidth = tft.textWidth(message);
  int msgHeight = 20;
  int rectX = (SCREEN_WIDTH - msgWidth - 20) / 2;
  int rectY = (SCREEN_HEIGHT - msgHeight) / 2;

  tft.fillRect(rectX, rectY, msgWidth + 20, msgHeight, TFT_DARKGREEN);
  tft.setTextColor(TFT_WHITE, TFT_DARKGREEN);
  tft.drawString(message, (SCREEN_WIDTH - msgWidth) / 2, rectY);
  tft.setTextColor(TFT_WHITE, TFT_BLACK);
  delay(1500);
}

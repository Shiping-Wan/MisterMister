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
    String connectingWiFiMessage = String("Connecting to Wi-Fi'") + SSID + "'...";
    wioPrintCenter(connectingWiFiMessage);
    connectToWifi();
    wioPrintCenter("Connected!");
}

void setUpMQTT() {
  wioPrintCenter("Connecting to MQTT broker...");
  client.setServer(MQTT_SERVER, 1883);
  client.setCallback(callback);
  int attempts = connectToMQTT();   // Try to connect to the broker, get # of attempts returned.
  wioPrintCenter("Connected in " + String(attempts) + " attempts.");
  client.subscribe(TOPIC_DESIRED);
  client.subscribe(TOPIC_MODE);
  client.subscribe(TOPIC_BOUNDARY);
  delay(1000);
}

void setup() {
    Serial.begin(115200);

    pinMode(SPEAKER_PIN,OUTPUT);
    pinMode(SWITCH_PIN, INPUT_PULLUP);
    pinMode(ATOMIZER_PIN, OUTPUT);

    setUpDisplay();
    setUpWifi();
    setUpMQTT();
    climateSensor.begin();
    tft.fillScreen(TFT_BLACK);
    tft.drawLine(0, LINE_Y, SCREEN_WIDTH, LINE_Y, TFT_WHITE);
}

void updateTemp(float temp) {
  String info = "Temperature: " + String(temp);
  tft.drawString(info, TEMP_X, TEMP_Y);
}

void updateHumidity(int humidity) {
  String info = "   Humidity: " + String(humidity);
  tft.drawString(info, HUMIDITY_X, HUMIDITY_Y);
}

void autoMonitor(int humidity, int desiredHumidity) {
    if (humidity < (desiredHumidity - DESIRED_HUMIDITY_OFFSET)) {
        digitalWrite(ATOMIZER_PIN, HIGH);
    } else {
        digitalWrite(ATOMIZER_PIN, LOW);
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


void loop() {
    //READINGS
    float temp = climateSensor.readTemperature();
    int humidity = climateSensor.readHumidity();

    if (isAutomatic) {
        autoMonitor(humidity, desiredHumidity);
    } else {
        digitalWrite(ATOMIZER_PIN, digitalRead(SWITCH_PIN));
    }

    updateTemp(temp);
    updateHumidity(humidity);
    // grouping temperature and humidity in one payload
    String message = formJson(temp, humidity);
    client.publish(TOPIC_READINGS, message.c_str());

    if ((int)lowBoundary > (int)humidity) {
      notification = true;
      tone(SPEAKER_PIN, 1000);
      delay(1000);
      noTone(SPEAKER_PIN);
      showAlert();
      delay(2000);
    }

    if (!(lowBoundary > humidity) && notification == true) {
      notification = false;
      tft.fillScreen(TFT_BLACK);
      clearAlert();
      delay(1000);
      tft.fillScreen(TFT_BLACK);
    }

    client.publish("mistermister/topic/test", "Works");
    client.publish(TOPIC_TEMP, String(temp).c_str());
    client.publish(TOPIC_HUMIDITY, String(humidity).c_str());


    if (!client.connected()) {
        Serial.println("Lost MQTT Connection. Attempting to reconnect.");
        wioPrintCenter("Lost MQTT Connection.");
        delay(1000);
        setUpMQTT();
    }
    client.loop();      // Allows client to process incoming payloads and maintain connection to the server.
}
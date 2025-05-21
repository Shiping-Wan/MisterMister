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
   wioPrintCenterX("Connecting to Wi-Fi",true,30);
    wioPrintCenterX(String(SSID),false, 60);
    wioPrintCenterX("...",false,90);

    connectToWifi();
    wioPrintCenter("");
    wioPrintCenter("Connected!");
    delay(1000);
}

void setUpMQTT() {
    wioPrintCenterX("Connecting to",true,30);
  wioPrintCenterX("MQTT broker...",false,60);
  delay(1000);
  wioPrintCenter("");
  client.setServer(MQTT_SERVER, 1883);
  client.setCallback(callback); // MQTT subscriber
  int attempts = connectToMQTT();   // Try to connect to the broker, get # of attempts returned.
  wioPrintCenter("Connected in " + String(attempts) + " attempts.");
  client.subscribe(TOPIC_DESIRED);
  client.subscribe(TOPIC_MODE);
  client.subscribe(TOPIC_BOUNDARY);
  delay(1000);
}

void setup() {
    Serial.begin(115200);
    tft.setRotation(3); // Landscape
    tft.fillScreen(TFT_BLACK);  // Clear screen before showing the message
    tft.setTextColor(TFT_WHITE, TFT_BLACK);

    pinMode(SPEAKER_PIN,OUTPUT);
    pinMode(SWITCH_PIN, INPUT_PULLUP);
    pinMode(ATOMIZER_PIN, OUTPUT);

    setUpDisplay();
    setUpWifi();
    delay(1000);
    setUpMQTT();
    climateSensor.begin();
    tft.fillScreen(TFT_BLACK);
    tft.setTextDatum(MC_DATUM); // Center alignment
}

String updateTemp(float temp) {
  String info = String(temp);
  return info +"C";
}

String updateHumidity(int humidity) {
  String info = String(humidity);
  return info +"%";
}

String updateLowBoundary(int lowBoundary) {
  String info = String(lowBoundary);
  return info +"%";
}

String updateDesired(int desiredHumidity) {
  String info = String(desiredHumidity);
  return info +"%";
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
  int angleY = (SCREEN_HEIGHT) / 2;

  tft.setTextColor(TFT_WHITE, TFT_RED);
  tft.drawString(message, (SCREEN_WIDTH) / 2, angleY);

  tft.setTextColor(TFT_WHITE, TFT_BLACK);
}

void clearAlert() {
  String message = ":)";
  int msgWidth = tft.textWidth(message);
  int msgHeight = 20;
  int angleY = (SCREEN_HEIGHT) / 2;

  tft.setTextColor(TFT_WHITE, TFT_DARKGREEN);
  tft.drawString(message, (SCREEN_WIDTH - msgWidth) / 2, angleY);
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

    // Draw horizontal and vertical lines
    tft.drawLine(SCREEN_WIDTH / 2, 0, SCREEN_WIDTH / 2, SCREEN_HEIGHT, TFT_WHITE); // vertical
    tft.drawLine(0, SCREEN_HEIGHT / 2, SCREEN_WIDTH, SCREEN_HEIGHT / 2, TFT_WHITE); // horizontal

    tft.drawString("Temperature:", SCREEN_WIDTH / 4, SCREEN_HEIGHT / 4 - 15, 1);
    tft.drawString(updateTemp(temp), SCREEN_WIDTH / 4, SCREEN_HEIGHT / 4 + 10, 2);

    updateTemp(temp);
    updateHumidity(humidity);
    // grouping temperature and humidity in one payload
    String message = formJson(temp, humidity);
    client.publish(TOPIC_READINGS, message.c_str());
    client.publish(TOPIC_HUMIDITY, String(humidity).c_str());

    // --- Top Right: Humidity ---
    tft.drawString("Humidity:", SCREEN_WIDTH * 3 / 4, SCREEN_HEIGHT / 4 - 15, 1);
    tft.drawString(updateHumidity(humidity) , SCREEN_WIDTH * 3 / 4, SCREEN_HEIGHT / 4 + 10, 2);

    // --- Bottom Left: Desired humidity ---
    int x1 = SCREEN_WIDTH / 4;
    int y1 = SCREEN_HEIGHT * 3 / 4;
    tft.drawString("Desired", x1, y1 - 25, 1);
    tft.drawString("humidity", x1, y1 - 10, 1);
    tft.drawString(updateDesired(desiredHumidity), x1, y1 + 25, 2);

    int x2 = SCREEN_WIDTH * 3 / 4;
    int y2 = SCREEN_HEIGHT * 3 / 4;
    tft.drawString("Low", x2, y2 - 25, 1);
    tft.drawString("boundary", x2, y2 - 10, 1);
    tft.drawString(updateLowBoundary(lowBoundary), x2, y2 + 25, 2);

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

    if (!client.connected()) {
        Serial.println("Lost MQTT Connection. Attempting to reconnect.");
        wioPrintCenter("Lost MQTT Connection.");
        delay(1000);
        setUpMQTT();
    }
    client.loop();      // Allows client to process incoming payloads and maintain connection to the server.
}
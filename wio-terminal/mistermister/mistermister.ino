#include "wifimqtt.h"

void setup() {
  Serial.begin(115200);   
  pinMode(SWITCH_PIN, INPUT_PULLUP);
  pinMode(ATOMIZER_PIN, OUTPUT);
}

void loop() {
  digitalWrite(ATOMIZER_PIN, digitalRead(SWITCH_PIN));
}
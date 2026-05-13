#include "Buttons.h"
#include <Arduino.h>

Buttons::Buttons(int next, int select) {

  nextPin = next;
  selectPin = select;
}

void Buttons::begin() {

  pinMode(nextPin, INPUT_PULLUP);
  pinMode(selectPin, INPUT_PULLUP);
}

void Buttons::update() {

  if (digitalRead(nextPin) == HIGH) {

    Serial.println("NEXT premuto");

    delay(300);
  }

  if (digitalRead(selectPin) == HIGH) {

    Serial.println("SELECT premuto");

    delay(300);
  }
}
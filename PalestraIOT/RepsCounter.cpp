#include "RepsCounter.h"
#include <Arduino.h>

RepsCounter::RepsCounter(int pin) {

  switchPin = pin;

  reps = 0;

  lastState = HIGH;
}

void RepsCounter::begin() {

  pinMode(switchPin, INPUT_PULLUP);
}

void RepsCounter::update() {

  bool currentState = digitalRead(switchPin);

  if (lastState == HIGH && currentState == LOW) {

    reps++;

    Serial.print("Ripetizioni: ");
    Serial.println(reps);

    delay(80);
  }

  lastState = currentState;
}

int RepsCounter::getReps() {

  return reps;
}
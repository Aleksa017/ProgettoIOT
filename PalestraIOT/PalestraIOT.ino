#include "Buttons.h"
#include "RepsCounter.h"
#include "SevenSegment.h"

Buttons buttons(2, 3);

RepsCounter reps(4);

SevenSegment display(
  5, 6, 7, 8, 9, 10, 11
);

void setup() {

  Serial.begin(9600);

  buttons.begin();

  reps.begin();

  display.begin();

  Serial.println("Sistema palestra avviato");
}

void loop() {

  buttons.update();

  reps.update();

  int currentReps = reps.getReps();

  display.displayNumber(currentReps % 10);
}
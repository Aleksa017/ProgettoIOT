#ifndef REPSCOUNTER_H
#define REPSCOUNTER_H

class RepsCounter {

  private:

    int switchPin;
    int reps;

    bool lastState;

  public:

    RepsCounter(int pin);

    void begin();

    void update();

    int getReps();
};

#endif
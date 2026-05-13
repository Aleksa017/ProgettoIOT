#ifndef BUTTONS_H
#define BUTTONS_H

class Buttons {

  private:

    int nextPin;
    int selectPin;

  public:

    Buttons(int next, int select);

    void begin();

    void update();
};

#endif
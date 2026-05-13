#ifndef SEVENSEGMENT_H
#define SEVENSEGMENT_H

class SevenSegment {

  private:

    int a, b, c, d, e, f, g;

  public:

    SevenSegment(
      int segA,
      int segB,
      int segC,
      int segD,
      int segE,
      int segF,
      int segG
    );

    void begin();

    void displayNumber(int number);
};

#endif
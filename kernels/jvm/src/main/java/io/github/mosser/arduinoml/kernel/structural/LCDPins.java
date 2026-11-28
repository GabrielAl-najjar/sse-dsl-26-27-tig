package io.github.mosser.arduinoml.kernel.structural;

public class LCDPins {

    // All pins are set to default values, but can be changed by the user
    private int rs = 12;
    private int enable = 11;
    private int d4 = 5;
    private int d5 = 4;
    private int d6 = 3;
    private int d7 = 2;

    public int getRs() {
        return rs;
    }

    public void setRs(int rs) {
        this.rs = rs;
    }

    public int getEnable() {
        return enable;
    }

    public void setEnable(int enable) {
        this.enable = enable;
    }

    public int getD4() {
        return d4;
    }

    public void setD4(int d4) {
        this.d4 = d4;
    }

    public int getD5() {
        return d5;
    }

    public void setD5(int d5) {
        this.d5 = d5;
    }

    public int getD6() {
        return d6;
    }

    public void setD6(int d6) {
        this.d6 = d6;
    }

    public int getD7() {
        return d7;
    }

    public void setD7(int d7) {
        this.d7 = d7;
    }
}
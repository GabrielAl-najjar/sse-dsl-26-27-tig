package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.DisplayLCD;

public class LCDAction extends Action {
    
    private DisplayLCD lcdScreen;
    private String message;
    private int line = 0;

    public DisplayLCD getLcdScreen() {
        return lcdScreen;
    }

    public void setLcdScreen(DisplayLCD lcdScreen) {
        this.lcdScreen = lcdScreen;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line = line;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
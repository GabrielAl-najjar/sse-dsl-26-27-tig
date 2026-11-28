package io.github.mosser.arduinoml.kernel.structural;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

public class DisplayLCD extends Brick {

    private int columns = 16; // Default number of columns for the LCD
    private int rows = 2; // Default number of rows for the LCD
    private LCDPins lcdPins = new LCDPins(); // Object to hold the pin configuration for the LCD

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getColumns() {
        return columns;
    }

    public void setColumns(int columns) {
        this.columns = columns;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public LCDPins getLcdPins() {
        return lcdPins;
    }

    public void setLcdPins(LCDPins lcdPins) {
        this.lcdPins = lcdPins;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
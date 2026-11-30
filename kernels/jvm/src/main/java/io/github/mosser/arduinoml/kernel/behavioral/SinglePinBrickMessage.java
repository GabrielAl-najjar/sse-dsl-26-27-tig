package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.SinglePinBrick;

public class SinglePinBrickMessage extends Message{
    private String message;
    private SinglePinBrick brick;
    public void setMessage(String message){
        this.message=message;
    }
    public String getMessage(){
        return this.message;
    }
    public void setSinglePinBrick(SinglePinBrick brick){
        this.brick=brick;
    }
    public SinglePinBrick getBrick(){
        return this.brick;
    }
    public int getPin(){
        return this.brick.getPin();
    }
    @Override 
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}

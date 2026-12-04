package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

public class ConstMessage extends Message{
    private String message;
    public void setMessage(String message){
        this.message=message;
    }
    public String getMessage(){
        return message;
    }

    @Override
	public void accept(Visitor visitor){
        visitor.visit(this);
    }
    
}

package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.generator.Visitable;

public abstract class Message implements Visitable{
    public abstract String getMessage();
    public abstract void setMessage(String message);
    public abstract int getMaxLength();
    @Override
	public abstract void accept(Visitor visitor);
}

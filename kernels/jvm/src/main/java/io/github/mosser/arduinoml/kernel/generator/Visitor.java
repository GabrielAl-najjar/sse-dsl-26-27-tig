package io.github.mosser.arduinoml.kernel.generator;

import io.github.mosser.arduinoml.kernel.behavioral.*;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.AndCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.OrCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.SignalCondition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.TimeTransition;
import io.github.mosser.arduinoml.kernel.structural.*;
import io.github.mosser.arduinoml.kernel.App;

import java.util.HashMap;
import java.util.Map;

public abstract class Visitor<T> {

	public abstract void visit(App app);

	public abstract void visit(State state);
	public abstract void visit(SignalTransition transition);
	public abstract void visit(TimeTransition transition);
	public abstract void visit(SignalAction action);
	public abstract void visit(StringAction action);

	public abstract void visit(Actuator actuator);
	public abstract void visit(Sensor sensor);
	public abstract void visit(DisplayLCD displayLCD);

	//conditions
	public abstract void visit(SignalCondition signalCondition);
	public abstract void visit(NotCondition notCondition);
	//binary cond
	public abstract void visit(AndCondition andCondition);
	public abstract void visit(OrCondition orCondition);


	public abstract void visit(ConstMessage message);
	public abstract void visit(SinglePinBrickMessage message);
	public abstract void visit(CompositeMessage message);


	/***********************
	 ** Helper mechanisms **
	 ***********************/

	protected Map<String,Object> context = new HashMap<>();

	protected T result;

	public T getResult() {
		return result;
	}

}


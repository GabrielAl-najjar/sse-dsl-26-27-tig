package main.groovy.groovuinoml.dsl;

import java.util.*;

import groovy.lang.Binding;
import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.*;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.AndCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.OrCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Condition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.SignalCondition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.TimeTransition;
import io.github.mosser.arduinoml.kernel.generator.ToWiring;
import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.Actuator;
import io.github.mosser.arduinoml.kernel.structural.Brick;
import io.github.mosser.arduinoml.kernel.structural.DisplayLCD;
import io.github.mosser.arduinoml.kernel.structural.LCDPins;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.Sensor;

public class GroovuinoMLModel {
	private List<Brick> bricks;
	private List<State> states;
	private State initialState;
	
	private Binding binding;
	
	public GroovuinoMLModel(Binding binding) {
		this.bricks = new ArrayList<Brick>();
		this.states = new ArrayList<State>();
		this.binding = binding;
	}
	
	public void createSensor(String name, Integer pinNumber) {
		Sensor sensor = new Sensor();
		sensor.setName(name);
		sensor.setPin(pinNumber);
		this.bricks.add(sensor);
		this.binding.setVariable(name, sensor);
//		System.out.println("> sensor " + name + " on pin " + pinNumber);
	}
	
	public void createActuator(String name, Integer pinNumber) {
		Actuator actuator = new Actuator();
		actuator.setName(name);
		actuator.setPin(pinNumber);
		this.bricks.add(actuator);
		this.binding.setVariable(name, actuator);
	}

	
	public DisplayLCD createDisplayLCD(String name) {
		return createDisplayLCD(name, new LCDPins());
	}

	public DisplayLCD createDisplayLCD(String name, LCDPins pins) {
		DisplayLCD lcd = new DisplayLCD();
		lcd.setName(name);
		lcd.setLcdPins(pins);
		this.bricks.add(lcd);
		this.binding.setVariable(name, lcd);
		return lcd;
	}

	public void updateDisplayLCDPins(DisplayLCD lcd, Map<String, Integer> pinMap) {
		LCDPins pins = lcd.getLcdPins();

		if (pinMap.containsKey("rs")) pins.setRs(pinMap.get("rs"));
		if (pinMap.containsKey("rw")) pins.setRw(pinMap.get("rw"));
		if (pinMap.containsKey("enable")) pins.setEnable(pinMap.get("enable"));
		if (pinMap.containsKey("d4")) pins.setD4(pinMap.get("d4"));
		if (pinMap.containsKey("d5")) pins.setD5(pinMap.get("d5"));
		if (pinMap.containsKey("d6")) pins.setD6(pinMap.get("d6"));
		if (pinMap.containsKey("d7")) pins.setD7(pinMap.get("d7"));
	}

	public void updateDisplayLCDPins(DisplayLCD lcd, int rs, int rw, int enable, int d4, int d5, int d6, int d7) {
		LCDPins pins = lcd.getLcdPins();
		pins.setRs(rs);
		pins.setRw(rw);
		pins.setEnable(enable);
		pins.setD4(d4);
		pins.setD5(d5);
		pins.setD6(d6);
		pins.setD7(d7);
	}
	
	public void createState(String name, List<Action> actions) {
		State state = new State();
		state.setName(name);
		state.setActions(actions);
		this.states.add(state);
		this.binding.setVariable(name, state);
	}
	
	public void createTransition(State from, State to, Sensor sensor, SIGNAL value) {
		SignalCondition signalCondition = new SignalCondition();
		signalCondition.setSensor(sensor);
		signalCondition.setValue(value);

		createTransition(from, to, signalCondition);
	}

	public void createTransition(State from, State to, Condition condition) {
		SignalTransition transition = new SignalTransition();
		transition.setNext(to);
		transition.setCondition(condition);
		from.setTransition(transition);
	}

	public void createTransition(State from, State to, int delay) {
		TimeTransition transition = new TimeTransition();
		transition.setNext(to);
		transition.setDelay(delay);
		from.setTransition(transition);
	}
	
	public void setInitialState(State state) {
		this.initialState = state;
	}

	public SignalCondition createSignalCondition(Sensor sensor, SIGNAL value){
		SignalCondition signalCondition = new SignalCondition();
		signalCondition.setValue(value);
		signalCondition.setSensor(sensor);

		return signalCondition;
	}

	public NotCondition createNotCondition(Condition operand){
		NotCondition notCondition = new NotCondition();
		notCondition.setOperand(operand);
		return notCondition;
	}
	public OrCondition createOrCondition(Condition leftOperand, Condition rightOperand){
		OrCondition orCondition = new OrCondition();
		orCondition.setLeftOperand(leftOperand);
		orCondition.setRightOperand(rightOperand);
		return orCondition;
	}
	public AndCondition createAndCondition(Condition leftOperand, Condition rightOperand){
		AndCondition andCondition = new AndCondition();
		andCondition.setLeftOperand(leftOperand);
		andCondition.setRightOperand(rightOperand);
		return andCondition;
	}
	
	@SuppressWarnings("rawtypes")
	public Object generateCode(String appName) {
		App app = new App();
		app.setName(appName);
		app.setBricks(this.bricks);
		app.setStates(this.states);
		app.setInitial(this.initialState);
		Visitor codeGenerator = new ToWiring();
		app.accept(codeGenerator);
		
		return codeGenerator.getResult();
	}
}

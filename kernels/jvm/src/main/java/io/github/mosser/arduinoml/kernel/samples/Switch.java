package io.github.mosser.arduinoml.kernel.samples;

import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.*;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.AndCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.OrCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Condition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.SignalCondition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.SignalTransition;
import io.github.mosser.arduinoml.kernel.generator.ToWiring;
import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.*;

import java.util.Arrays;

public class Switch {

	public static void main(String[] args) {

		// Declaring elementary bricks
		Sensor button = new Sensor();
		button.setName("button");
		button.setPin(9);

		Sensor button2 = new Sensor();
		button2.setName("analogue");
		button2.setPin(3);

		Actuator led = new Actuator();
		led.setName("LED");
		led.setPin(8);

		DisplayLCD lcd = new DisplayLCD();
		lcd.setName("lcd");

		// Declaring states
		State on = new State();
		on.setName("on");

		State off = new State();
		off.setName("off");

		// Creating actions
		SignalAction switchTheLightOn = new SignalAction();
		switchTheLightOn.setSinglePinBrick(led);
		switchTheLightOn.setValue(SIGNAL.HIGH);

		SignalAction switchTheLightOff = new SignalAction();
		switchTheLightOff.setSinglePinBrick(led);
		switchTheLightOff.setValue(SIGNAL.LOW);

		Message messageON = new ConstMessage();
		Message messageOFF = new ConstMessage();
		messageON.setMessage("Light is ON");
		messageOFF.setMessage("Light is OFF");

		StringAction displayOn = new StringAction();
		displayOn.setLcdScreen(lcd);
		displayOn.setMessage(messageON);
		displayOn.setLine(0);

		StringAction displayOff = new StringAction();
		displayOff.setLcdScreen(lcd);
		displayOff.setMessage(messageOFF);
		displayOff.setLine(0);

		// Binding actions to states
		on.setActions(Arrays.asList(switchTheLightOn, displayOn));
		off.setActions(Arrays.asList(switchTheLightOff, displayOff));

		// Creating transitions
		SignalTransition on2off = new SignalTransition();
		on2off.setNext(off);

		SignalCondition c1 = new SignalCondition();
		c1.setSensor(button);
		c1.setValue(SIGNAL.HIGH);

		//not conditiontest
		NotCondition notc1 = new NotCondition();
		notc1.setOperand(c1);


		on2off.setCondition(notc1);

		SignalTransition off2on = new SignalTransition();
		off2on.setNext(on);

		//condition
		SignalCondition c2= new SignalCondition();
		c2.setSensor(button2);
		c2.setValue(SIGNAL.HIGH);

		OrCondition orplusmaison = new OrCondition();
		orplusmaison.setLeftOperand(c1);
		orplusmaison.setRightOperand(c2);

		off2on.setCondition(orplusmaison);


		// Binding transitions to states
		on.setTransition(on2off);
		off.setTransition(off2on);

		// Building the App
		App theSwitch = new App();
		theSwitch.setName("Switch!");
		theSwitch.setBricks(Arrays.asList(button, button2 ,led, lcd));
		theSwitch.setStates(Arrays.asList(on, off));
		theSwitch.setInitial(off);

		// Generating Code
		Visitor codeGenerator = new ToWiring();
		theSwitch.accept(codeGenerator);

		// Printing the generated code on the console
		System.out.println(codeGenerator.getResult());
	}

}

package io.github.mosser.arduinoml.kernel.generator;

import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.*;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.AndCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.OrCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.SignalCondition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.transition.TimeTransition;
import io.github.mosser.arduinoml.kernel.structural.*;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Quick and dirty visitor to support the generation of Wiring code
 */
public class ToWiring extends Visitor<StringBuffer> {
	enum PASS {ONE, TWO}


	public ToWiring() {
		this.result = new StringBuffer();
	}

	private void w(String s) {
		result.append(String.format("%s",s));
	}

	@Override
	public void visit(App app) {
		//first pass, create global vars
		context.put("pass", PASS.ONE);
		w("// Wiring code generated from an ArduinoML model\n");
		w(String.format("// Application name: %s\n", app.getName())+"\n");

		for(Brick brick: app.getBricks()){
			if(brick instanceof DisplayLCD) {
				w("#include <LiquidCrystal.h>\n\n");
				break;
			}
		}

		w("long debounce = 200;\n");
		w("\nenum STATE {");
		String sep ="";
		for(State state: app.getStates()){
			w(sep);
			state.accept(this);
			sep=", ";
		}
		w("};\n");
		if (app.getInitial() != null) {
			w("STATE currentState = " + app.getInitial().getName()+";\n");
		}

		for(Brick brick: app.getBricks()){
			brick.accept(this);
		}

		//second pass, setup and loop
		context.put("pass",PASS.TWO);
		w("\nvoid setup(){\n");
		for(Brick brick: app.getBricks()){
			brick.accept(this);
		}
		w("}\n");

		w("\nvoid loop() {\n" +
			"\tswitch(currentState){\n");
		for(State state: app.getStates()){
			state.accept(this);
		}
		w("\t}\n" +
			"}");
	}

	@Override
	public void visit(Actuator actuator) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("  pinMode(%d, OUTPUT); // %s [Actuator]\n", actuator.getPin(), actuator.getName()));
			return;
		}
	}


	@Override
	public void visit(Sensor sensor) {
		if(context.get("pass") == PASS.ONE) {
			w(String.format("\nboolean %sBounceGuard = false;\n", sensor.getName()));
			w(String.format("long %sLastDebounceTime = 0;\n", sensor.getName()));
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("  pinMode(%d, INPUT);  // %s [Sensor]\n", sensor.getPin(), sensor.getName()));
			return;
		}
	}

	@Override
	public void visit(DisplayLCD displayLCD) {
		if(context.get("pass") == PASS.ONE) {
			LCDPins pins = displayLCD.getLcdPins();
			w(String.format("\nLiquidCrystal %s(%d, %d, %d, %d, %d, %d, %d);\n",
					displayLCD.getName(),
					pins.getRs(), pins.getRw(), pins.getEnable(),
					pins.getD4(), pins.getD5(), pins.getD6(), pins.getD7()));
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("  %s.begin(%d, %d); // %s [DisplayLCD]\n",
					displayLCD.getName(), displayLCD.getColumns(), displayLCD.getRows(), displayLCD.getName()));
			return;
		}
	}



	@Override
	public void visit(ConstMessage message) {
		if (context.get("pass") == PASS.ONE) {
			return;
		}

		if (context.get("pass") == PASS.TWO) {
			String lcdName = (String) context.get("lcdName");
			String escapedMsg = message.getMessage()
					.replace("\\", "\\\\")
					.replace("\"", "\\\"");

			w(String.format("\t\t\t%s.print(\"%s\");\n",
					lcdName, escapedMsg));
		}
	}

	@Override
	public void visit(SinglePinBrickMessage message) {
		if (context.get("pass") == PASS.ONE) {
			return;
		}

		if (context.get("pass") == PASS.TWO) {
			String lcdName = (String) context.get("lcdName");

			if (message.getMessage() != null && !message.getMessage().isEmpty()) {
				String escapedMsg = message.getMessage()
						.replace("\\", "\\\\")
						.replace("\"", "\\\"");
				w(String.format("\t\t\t%s.print(\"%s\");\n",
						lcdName, escapedMsg));
			}

			w(String.format("\t\t\t%s.print(digitalRead(%d));\n",
					lcdName, message.getPin()));
		}
	}

	@Override
	public void visit(CompositeMessage message) {
		if (context.get("pass") == PASS.ONE) {
			return;
		}

		if (context.get("pass") == PASS.TWO) {
			for (Message part : message.getParts()) {
				part.accept(this);
			}
		}
	}

	@Override
	public void visit(State state) {
		if(context.get("pass") == PASS.ONE){
			w(state.getName());
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w("\t\tcase " + state.getName() + ":\n");
			for (Action action : state.getActions()) {
				action.accept(this);
			}

			if (state.getTransition() != null) {
				state.getTransition().accept(this);
				w("\t\tbreak;\n");
			}
			return;
		}

	}



	@Override
	public void visit(TimeTransition transition) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			int delayInMS = transition.getDelay();
			w(String.format("\t\t\tdelay(%d);\n", delayInMS));
			w("\t\t\tcurrentState = " + transition.getNext().getName() + ";\n");
			return;
		}
	}

	@Override
	public void visit(SignalAction action) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("\t\t\tdigitalWrite(%d,%s);\n",action.getSinglePinBrick().getPin(),action.getValue()));
			return;
		}
	}

	@Override
	public void visit(StringAction action) {
		if (context.get("pass") == PASS.ONE) {
			return;
		}

		if (context.get("pass") == PASS.TWO) {
			DisplayLCD lcd = action.getLcdScreen();
			String lcdName = lcd.getName();
			int cols = lcd.getColumns();

			context.put("lcdName", lcdName);

			// Clear the current line
			w(String.format("\t\t\t%s.setCursor(0, %d);\n",
					lcdName, action.getLine()));

			w(String.format("\t\t\t%s.print(\"%s\");\n",
					lcdName, " ".repeat(cols)));

			// Reset the cursor
			w(String.format("\t\t\t%s.setCursor(0, %d);\n",
					lcdName, action.getLine()));

			// Print the new message
			action.getMessage().accept(this);

			context.remove("lcdName");
		}
	}
	//transition
	@Override
	public void visit(SignalTransition transition) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		Set<Sensor> sensors = new LinkedHashSet<>();
		transition.getCondition().collectSensors(sensors);

		if(context.get("pass") == PASS.TWO) {
			String sensorName;

			for (Sensor sensor: sensors){
				sensorName = sensor.getName();
				w(String.format("\t\t\t%sBounceGuard = millis() - %sLastDebounceTime > debounce;\n",
						sensorName, sensorName));
			}

			w(String.format("\t\t\tif("));
			transition.getCondition().accept(this);

			for (Sensor sensor: sensors){
				sensorName = sensor.getName();
				w(String.format(" && %sBounceGuard",
						sensorName));

			}
			w(String.format(" ){\n"));


			for (Sensor sensor: sensors){
				sensorName = sensor.getName();
				w(String.format("\t\t\t\t%sLastDebounceTime = millis();\n",
						sensorName));

			}
			w("\t\t\t\tcurrentState = " + transition.getNext().getName() + ";\n");
			w("\t\t\t}\n");
		}
	}
	//conditions

	@Override
	public void visit(SignalCondition signalCondition) {

		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			String sensorName = signalCondition.getSensor().getName();
			w(String.format("(digitalRead(%d) == %s)",
					signalCondition.getSensor().getPin(), signalCondition.getValue()));
		}

	}

	@Override
	public void visit(NotCondition notCondition) {

		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("!("));
			notCondition.getOperand().accept(this);
			w(String.format(")"));
		}


	}

	@Override
	public void visit(AndCondition andCondition) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("("));
			andCondition.getLeftOperand().accept(this);
			w(String.format(" && "));
			andCondition.getRightOperand().accept(this);
			w(String.format(")"));
		}
	}

	@Override
	public void visit(OrCondition orCondition) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("("));
			orCondition.getLeftOperand().accept(this);
			w(String.format(" || "));
			orCondition.getRightOperand().accept(this);
			w(String.format(")"));
		}

	}


}
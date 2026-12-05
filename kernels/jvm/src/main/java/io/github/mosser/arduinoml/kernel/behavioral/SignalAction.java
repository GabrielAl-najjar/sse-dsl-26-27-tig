package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.SinglePinBrick;

public class SignalAction extends Action {

	private SinglePinBrick singlePinBrick;
	private SIGNAL value;

	public SinglePinBrick getSinglePinBrick() {
		return singlePinBrick;
	}

	public void setSinglePinBrick(SinglePinBrick singlePinBrick) {
		this.singlePinBrick = singlePinBrick;
	}

	public SIGNAL getValue() {
		return value;
	}

	public void setValue(SIGNAL value) {
		this.value = value;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}

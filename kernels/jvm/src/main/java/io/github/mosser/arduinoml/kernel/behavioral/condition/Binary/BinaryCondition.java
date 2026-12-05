package io.github.mosser.arduinoml.kernel.behavioral.condition.Binary;

import io.github.mosser.arduinoml.kernel.behavioral.condition.Condition;
import io.github.mosser.arduinoml.kernel.structural.Sensor;

import java.util.Set;

public abstract class BinaryCondition extends Condition {

    //2 operandes
    private Condition leftOperand;
    private Condition rightOperand;

    public Condition getLeftOperand() {
        return leftOperand;
    }

    public void setLeftOperand(Condition leftOperand) {
        this.leftOperand = leftOperand;
    }

    public Condition getRightOperand() {
        return rightOperand;
    }

    public void setRightOperand(Condition rightOperand) {
        this.rightOperand = rightOperand;
    }

    @Override
    public void collectSensors(Set<Sensor> sensors) {

        this.leftOperand.collectSensors(sensors);
        this.rightOperand.collectSensors(sensors);

    }
}

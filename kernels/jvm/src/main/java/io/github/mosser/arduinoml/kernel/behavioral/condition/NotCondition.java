package io.github.mosser.arduinoml.kernel.behavioral.condition;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.Sensor;

import java.util.Set;

public class NotCondition extends Condition{
    private Condition operand;


    public Condition getOperand() {
        return operand;
    }

    public void setOperand(Condition operand) {
        this.operand = operand;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);

    }

    @Override
    public void collectSensors(Set<Sensor> sensors) {
        operand.collectSensors(sensors);
    }
}

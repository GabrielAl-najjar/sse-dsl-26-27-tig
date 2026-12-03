package io.github.mosser.arduinoml.kernel.behavioral.condition;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.Sensor;

import java.util.Set;

public class SignalCondition extends Condition{

    private SIGNAL value;
    private Sensor sensor;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public SIGNAL getValue() {
        return value;
    }

    public void setValue(SIGNAL value) {
        this.value = value;
    }

    public Sensor getSensor() {
        return sensor;
    }

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }

    @Override
    public void collectSensors(Set<Sensor> sensors) {
        sensors.add(this.sensor);
    }
}

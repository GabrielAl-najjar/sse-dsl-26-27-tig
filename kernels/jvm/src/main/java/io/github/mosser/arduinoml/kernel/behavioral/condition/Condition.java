package io.github.mosser.arduinoml.kernel.behavioral.condition;

import io.github.mosser.arduinoml.kernel.generator.Visitable;
import io.github.mosser.arduinoml.kernel.structural.Sensor;

import java.util.Set;

public abstract class Condition implements Visitable {

    public abstract void collectSensors(Set<Sensor> sensors);

}

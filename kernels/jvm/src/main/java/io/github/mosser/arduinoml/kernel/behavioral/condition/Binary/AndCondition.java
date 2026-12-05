package io.github.mosser.arduinoml.kernel.behavioral.condition.Binary;

import io.github.mosser.arduinoml.kernel.generator.Visitor;


public class AndCondition extends BinaryCondition{

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);

    }
}

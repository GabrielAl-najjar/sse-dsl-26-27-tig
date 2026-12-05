package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

import java.util.ArrayList;
import java.util.List;


public class CompositeMessage extends Message {
    private List<Message> parts = new ArrayList<>();

    public List<Message> getParts() {
        return parts;
    }

    public void setParts(List<Message> parts) {
        this.parts = parts;
    }

    public void addPart(Message part) {
        this.parts.add(part);
    }

    @Override
    public String getMessage() {
        StringBuilder sb = new StringBuilder();
        for (Message part : parts) {
            if (part.getMessage() != null) {
                sb.append(part.getMessage());
            }
        }
        return sb.toString();
    }

    @Override
    public void setMessage(String message) {
        throw new UnsupportedOperationException("Use addPart or setParts on CompositeMessage");
    }

    @Override
    public int getMaxLength() {
        int total = 0;
        for (Message part : parts) {
            total += part.getMaxLength();
        }
        return total;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}

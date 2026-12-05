package io.github.mosser.arduinoml.externals.antlr;

import io.github.mosser.arduinoml.externals.antlr.grammar.*;


import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.ActuatorAction;
import io.github.mosser.arduinoml.kernel.behavioral.ConstMessage;
import io.github.mosser.arduinoml.kernel.behavioral.LCDAction;
import io.github.mosser.arduinoml.kernel.behavioral.condition.SignalCondition;
import io.github.mosser.arduinoml.kernel.structural.DisplayLCD;
import io.github.mosser.arduinoml.kernel.structural.LCDPins;
import io.github.mosser.arduinoml.kernel.behavioral.transition.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.SinglePinBrickMessage;
import io.github.mosser.arduinoml.kernel.behavioral.State;
import io.github.mosser.arduinoml.kernel.behavioral.transition.Transition;
import io.github.mosser.arduinoml.kernel.structural.Actuator;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.Sensor;
import org.antlr.v4.runtime.Token;

import io.github.mosser.arduinoml.kernel.behavioral.condition.Condition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.SignalCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.AndCondition;
import io.github.mosser.arduinoml.kernel.behavioral.condition.Binary.OrCondition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelBuilder extends ArduinomlBaseListener {

    /********************
     ** Business Logic **
     ********************/

    private App theApp = null;
    private boolean built = false;
    private String initialStateName;

    public App retrieve() {
        if (built) { return theApp; }
        throw new RuntimeException("Cannot retrieve a model that was not created!");
    }

    /*******************
     ** Symbol tables **
     *******************/

    private Map<String, Sensor>   sensors   = new HashMap<>();
    private Map<String, Actuator> actuators = new HashMap<>();
    private Map<String, State>    states  = new HashMap<>();
    private Map<String, Binding>  bindings  = new HashMap<>();
    private final Map<String, DisplayLCD> displays = new HashMap<>();
    private LCDAction currentLCDAction = null;

    private class Binding { // used to support state resolution for transitions
        String to; // name of the next state, as its instance might not have been compiled yet
        Condition condition;
    }

    private State currentState = null;

    /**************************
     ** Listening mechanisms **
     **************************/

    @Override
    public void enterRoot(ArduinomlParser.RootContext ctx) {
        built = false;
        theApp = new App();
    }

    @Override public void exitRoot(ArduinomlParser.RootContext ctx) {
        // Resolving states in transitions
        bindings.forEach((key, binding) ->  {
            SignalTransition t = new SignalTransition();

            t.setCondition(binding.condition);
            t.setNext(states.get(binding.to));
            states.get(key).setTransition(t);
        });

        theApp.setInitial(states.get(initialStateName));
        this.built = true;
    }

    @Override
    public void enterDeclaration(ArduinomlParser.DeclarationContext ctx) {

        theApp.setName(ctx.name.getText());
        initialStateName = ctx.initial.getText();
    }

    @Override
    public void enterSensor(ArduinomlParser.SensorContext ctx) {
        Sensor sensor = new Sensor();
        sensor.setName(ctx.location().id.getText());
        sensor.setPin(Integer.parseInt(ctx.location().port.getText()));
        this.theApp.getBricks().add(sensor);
        sensors.put(sensor.getName(), sensor);
    }

    @Override
    public void enterActuator(ArduinomlParser.ActuatorContext ctx) {
        Actuator actuator = new Actuator();
        actuator.setName(ctx.location().id.getText());
        actuator.setPin(Integer.parseInt(ctx.location().port.getText()));
        this.theApp.getBricks().add(actuator);
        actuators.put(actuator.getName(), actuator);
    }

    @Override
    public void enterLcd(ArduinomlParser.LcdContext ctx) {
        DisplayLCD lcd = new DisplayLCD();
        lcd.setName(ctx.name.getText());

        LCDPins pins = new LCDPins();
        pins.setRs(Integer.parseInt(ctx.rs.getText()));
        pins.setEnable(Integer.parseInt(ctx.enable.getText()));
        pins.setD4(Integer.parseInt(ctx.d4.getText()));
        pins.setD5(Integer.parseInt(ctx.d5.getText()));
        pins.setD6(Integer.parseInt(ctx.d6.getText()));
        pins.setD7(Integer.parseInt(ctx.d7.getText()));

        lcd.setLcdPins(pins);
        lcd.setColumns(16);
        lcd.setRows(2);

        theApp.getBricks().add(lcd);
        displays.put(lcd.getName(), lcd);
    }

    @Override
    public void exitLcdAction(ArduinomlParser.LcdActionContext ctx) {
        currentLCDAction = null;
    }

    @Override
    public void enterState(ArduinomlParser.StateContext ctx) {
        State local = new State();
        local.setName(ctx.name.getText());
        this.currentState = local;
        this.states.put(local.getName(), local);
    }

    @Override
    public void exitState(ArduinomlParser.StateContext ctx) {
        this.theApp.getStates().add(this.currentState);
        this.currentState = null;
    }

    @Override
    public void enterActuatorAction(ArduinomlParser.ActuatorActionContext ctx) {
        ActuatorAction action = new ActuatorAction();

        action.setActuator(actuators.get(ctx.receiver.getText()));
        action.setValue(SIGNAL.valueOf(ctx.value.getText()));

        currentState.getActions().add(action);
    }

    @Override
    public void enterLcdAction(ArduinomlParser.LcdActionContext ctx) {
        currentLCDAction = new LCDAction();
        currentLCDAction.setLcdScreen(displays.get(ctx.receiver.getText()));
        currentLCDAction.setLine(0);

        currentState.getActions().add(currentLCDAction);
        
    }

    @Override
    public void enterConstantMessage(ArduinomlParser.ConstantMessageContext ctx) {
        ConstMessage message = new ConstMessage();

        String value = ctx.value.getText();
        message.setMessage(value.substring(1, value.length() - 1));

        currentLCDAction.setMessage(message);
    }

    @Override
    public void enterActuatorMessage(ArduinomlParser.ActuatorMessageContext ctx) {
        SinglePinBrickMessage message = new SinglePinBrickMessage();

        message.setSinglePinBrick(actuators.get(ctx.actuatorRef.getText()));

        currentLCDAction.setMessage(message);
    }

    @Override
    public void enterTransition(ArduinomlParser.TransitionContext ctx) {
        // Creating a placeholder as the next state might not have been compiled yet.
        Binding toBeResolvedLater = new Binding();
        toBeResolvedLater.to = ctx.next.getText();
        toBeResolvedLater.condition = buildCondition(ctx.condition());
        bindings.put(currentState.getName(), toBeResolvedLater);
    }

    private Condition buildSignalCondition(ArduinomlParser.SignalConditionContext ctx) {
        SignalCondition condition = new SignalCondition();
        condition.setSensor(sensors.get(ctx.sensorName.getText()));
        condition.setValue(SIGNAL.valueOf(ctx.value.getText()));
        return condition;
    }

    private Condition buildCondition(ArduinomlParser.ConditionContext ctx) {
        return buildOrCondition(ctx.orCondition());
    }

    private Condition buildOrCondition(ArduinomlParser.OrConditionContext ctx) {
        List<ArduinomlParser.AndConditionContext> parts = ctx.andCondition();
        Condition result = buildAndCondition(parts.get(0));

        for (int i = 1; i < parts.size(); i++) {
            OrCondition combined = new OrCondition();
            combined.setLeftOperand(result);
            combined.setRightOperand(buildAndCondition(parts.get(i)));
            result = combined;
        }

        return result;
    }

    private Condition buildAndCondition(ArduinomlParser.AndConditionContext ctx) {
        List<ArduinomlParser.NotConditionContext> parts = ctx.notCondition();
        Condition result = buildNotCondition(parts.get(0));

        for (int i = 1; i < parts.size(); i++) {
            AndCondition combined = new AndCondition();
            combined.setLeftOperand(result);
            combined.setRightOperand(buildNotCondition(parts.get(i)));
            result = combined;
        }

        return result;
    }

    private Condition buildNotCondition(ArduinomlParser.NotConditionContext ctx) {
        if (ctx.notCondition() != null) {
            NotCondition not = new NotCondition();
            not.setOperand(buildNotCondition(ctx.notCondition()));
            return not;
        }

        if (ctx.condition() != null) {
            return buildCondition(ctx.condition());
        }

        return buildSignalCondition(ctx.signalCondition());
    }

}


package main.groovy.groovuinoml.dsl

import io.github.mosser.arduinoml.kernel.behavioral.Action
import io.github.mosser.arduinoml.kernel.behavioral.CompositeMessage
import io.github.mosser.arduinoml.kernel.behavioral.ConstMessage
import io.github.mosser.arduinoml.kernel.behavioral.Message
import io.github.mosser.arduinoml.kernel.behavioral.SignalAction
import io.github.mosser.arduinoml.kernel.behavioral.SinglePinBrickMessage
import io.github.mosser.arduinoml.kernel.behavioral.StringAction
import io.github.mosser.arduinoml.kernel.behavioral.State
import io.github.mosser.arduinoml.kernel.behavioral.condition.Condition
import io.github.mosser.arduinoml.kernel.behavioral.transition.TimeUnit
import io.github.mosser.arduinoml.kernel.structural.Actuator
import io.github.mosser.arduinoml.kernel.structural.DisplayLCD
import io.github.mosser.arduinoml.kernel.structural.Sensor
import io.github.mosser.arduinoml.kernel.structural.SIGNAL
import io.github.mosser.arduinoml.kernel.structural.SinglePinBrick
import main.groovy.groovuinoml.dsl.GroovuinoMLBinding

abstract class GroovuinoMLBasescript extends Script {
//	public static Number getDuration(Number number, TimeUnit unit) throws IOException {
//		return number * unit.inMillis;
//	}

	// sensor "name" pin n
	def sensor(String name) {
		[pin: { n -> ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createSensor(name, n) },
		onPin: { n -> ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createSensor(name, n)}]
	}
	
	// actuator "name" pin n
	def actuator(String name) {
		[pin: { n -> ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createActuator(name, n) }]
	}

	// lcd "name" pins lcdPins (either default pins or custom pins)
	def lcd(String name) {
		def model = ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel()
		def lcd = model.createDisplayLCD(name)

		def builder = [:]
		builder.pins = { Object... args -> 
			if (args.length == 1 && args[0] instanceof Map) {
				model.updateDisplayLCDPins(lcd, (Map<String, Integer>) args[0])
			} else if (args.length == 7) {
				model.updateDisplayLCDPins(lcd, args[0] as int, args[1] as int, args[2] as int, args[3] as int, args[4] as int, args[5] as int, args[6] as int)
			} else {
				throw new IllegalArgumentException(
                    "Invalid pins for lcd '$name': expected Map, or 7 integers (rs, rw, enable, d4, d5, d6, d7)")
			}
		}
		return builder
	}
	
	// state "name" means (actuator becomes signal | lcd displays "msg" [onLine n | line n]) [and ...]*
	def state(String name) {
		List<Action> actions = new ArrayList<Action>()
		((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().createState(name, actions)
		// recursive closure to allow multiple and statements
		def closure
		closure = { target ->
			def brick = target instanceof String ? ((GroovuinoMLBinding)this.getBinding()).getVariable(target) : target
			if (brick instanceof DisplayLCD) {
				def toMessage
				toMessage = { part ->
					if (part instanceof SinglePinBrick) {
						SinglePinBrickMessage brickMessage = new SinglePinBrickMessage()
						brickMessage.setSinglePinBrick((SinglePinBrick) part)
						return brickMessage
					}
					if (part instanceof String) {
						ConstMessage constMessage = new ConstMessage()
						constMessage.setMessage((String) part)
						return constMessage
					}
					if (part instanceof Message) {
						return (Message) part
					}
					throw new IllegalArgumentException("Invalid message part for LCD '${brick.name}' in state '$name': $part")
				}
				def addStringAction = { Object... args ->
					StringAction action = new StringAction()
					action.setLcdScreen((DisplayLCD) brick)
					List<?> parts = (args.length == 1 && args[0] instanceof List) ? (List<?>) args[0] : Arrays.asList(args)
					if (parts.isEmpty()) {
						throw new IllegalArgumentException("Empty message for LCD '${brick.name}' in state '$name'")
					} else if (parts.size() == 1) {
						action.setMessage(toMessage(parts[0]))
					} else {
						CompositeMessage composite = new CompositeMessage()
						parts.each { composite.addPart(toMessage(it)) }
						action.setMessage(composite)
					}
					actions.add(action)
					[
						onLine: { int line -> action.setLine(line); [and: closure] },
						line: { int line -> action.setLine(line); [and: closure] },
						and: closure
					]
				}
				return [displays: addStringAction, becomes: addStringAction]
			}
			if (brick instanceof SinglePinBrick) {
				return [becomes: { signal ->
					SignalAction action = new SignalAction()
					action.setSinglePinBrick((SinglePinBrick) brick)
					action.setValue(signal instanceof String ? resolveSignal(signal) : (SIGNAL) signal)
					actions.add(action)
					[and: closure]
				}]
			}
			throw new IllegalArgumentException("Unknown actuator or LCD in state '$name': $target")
		}
		[means: closure]
	}
	
	// initial state
	def initial(state) {
		((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().setInitialState(state instanceof String ? (State)((GroovuinoMLBinding)this.getBinding()).getVariable(state) : (State)state)
	}
	
	// from state1 to state2 when sensor becomes signal
	def from(state1) {
		[to: { state2 -> 
			[when: { arg ->
				if (arg instanceof Condition){
					getModel().createTransition(
							state1 instanceof String ? resolveState(state1) : (State) state1,
							state2 instanceof String ? resolveState(state2) : (State) state2,
							(Condition) arg)
				} else{
					return [becomes: { signal ->
						getModel().createTransition(
								state1 instanceof String ? resolveState(state1) : (State) state1,
								state2 instanceof String ? resolveState(state2) : (State) state2,
								arg instanceof String ? resolveSensor(arg) : (Sensor) arg,
								signal instanceof String ? resolveSignal(signal) : (SIGNAL) signal)
					}]

				}

			},
			after: { delay ->
				((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().createTransition(
						state1 instanceof String ? (State)((GroovuinoMLBinding)this.getBinding()).getVariable(state1) : (State)state1,
						state2 instanceof String ? (State)((GroovuinoMLBinding)this.getBinding()).getVariable(state2) : (State)state2,
						delay)
			}]
		}]
	}

	def check(sensor, signal){

		def model = getModel();
		return model.createSignalCondition(
				sensor instanceof String ? resolveSensor(sensor): (Sensor) sensor,
				signal instanceof String ? resolveSignal(signal) : (SIGNAL) signal)

	}

	def not(Condition c){
		def model = getModel();
		return model.createNotCondition(c)
	}

	def and(Condition left, Condition right){
		def model = getModel();
		return model.createAndCondition(left, right)
	}

	def or(Condition left, Condition right){
		def model=getModel()
		return model.createOrCondition(left, right)
	}

	def getModel(){
		return ((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel();
	}

	def resolveState(String state){
		return (State)((GroovuinoMLBinding)this.getBinding()).getVariable(state);
	}
	def resolveSensor(String sensor){
		return (Sensor)((GroovuinoMLBinding)this.getBinding()).getVariable(sensor);
	}
	def resolveSignal(String signal){
		return (SIGNAL)((GroovuinoMLBinding)this.getBinding()).getVariable(signal);
	}


	
	// export name
	def export(String name) {
		println(((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().generateCode(name).toString())
	}
	
	// disable run method while running
	int count = 0
	abstract void scriptBody()
	def run() {
		if(count == 0) {
			count++
			scriptBody()
		} else {
			println "Run method is disabled"
		}
	}
}

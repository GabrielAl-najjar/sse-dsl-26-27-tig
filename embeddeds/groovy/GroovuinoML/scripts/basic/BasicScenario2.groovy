// 1. Very simple alarm: Pushing a button activates a LED and a buzzer. Releasing the button switches the actuators off.

sensor "b1" onPin 9
sensor "b2" onPin 8
actuator "led" pin 12
actuator "buzzer" pin 11

state "on" means "led" becomes "high"
state "off" means led becomes low

initial "off"

from off to on when and(check(b1, high), check(b2, high))
from on to off when not(and(check(b1, high), check(b2, high)))

export "Scenario2"
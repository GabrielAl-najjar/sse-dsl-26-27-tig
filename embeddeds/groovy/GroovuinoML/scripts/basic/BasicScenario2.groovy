//2. Dual-check alarm: It will trigger a buzzer if and only if two buttons are pushed at the very same
//time. Releasing at least one of the button stop the sound.

sensor "b1" onPin 9
sensor "b2" onPin 8
actuator "buzzer" pin 11

state "on" means buzzer becomes high
state "off" means buzzer becomes low

initial "off"

from off to on when and(check(b1, high), check(b2, high))
from on to off when not(and(check(b1, high), check(b2, high)))

export "Scenario2"
sensor "button" onPin 9
actuator "led" pin 8
lcd "screen"

state "on" means "led" becomes "high" and screen displays "Light is ON" onLine 0 and screen displays("led := ", led) onLine 1
state "off" means led becomes low and screen displays "Light is OFF" onLine 0 and screen displays("button := ", button) onLine 1

initial "off"

from "on" to "off" when "button" becomes "high"
from off to on when button becomes high

export "Switch!"
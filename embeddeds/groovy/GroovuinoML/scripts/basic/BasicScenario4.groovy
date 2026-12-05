sensor "button" onPin 9
actuator "led" pin 12
actuator "buzzer" pin 11

state "base" means "led" becomes "low" and "buzzer" becomes "low"
state "first" means "buzzer" becomes "high"
state "second" means "led" becomes "high" and "buzzer" becomes "low"

initial "base"

from "base" to "first" when "button" becomes "high"
from "first" to "second" when "button" becomes "high"
from "second" to "base" when "button" becomes "high"

export "Scenario4!"
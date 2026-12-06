// Message too big to be displayed scenario

lcd "screen"

state "idle" means screen displays "This message is too big!" onLine 0

initial "idle"

export "MessageTooBig!"


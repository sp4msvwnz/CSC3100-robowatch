# MQTT sensor subscription

`MqttSensorBrokerClient` connects to the configured MQTT broker, subscribes to
the proximity and temperature topics, validates JSON messages through
`MqttSensorMessageHandler`, and forwards valid values to
`MqttSensorSubscriber`. The subscriber publishes status changes through
synchronous Java property-change events; UI listeners must dispatch work to
Swing's event thread.

Connection loss marks the subscriber disconnected. The workflow clears current
readings, reports them as unavailable, and requires fresh readings after
reconnection. Invalid payloads are reported to the error handler and do not
replace readings or refresh their timestamps.

See [the MQTT message contract](mqtt-message-contract.md) and the root README
for the Docker simulator and dashboard launch commands.

# Sensor subscription placeholder

`MqttSensorSubscriber` holds an in-memory status snapshot and accepts validated
numeric updates. It starts disconnected and has no readings. Invalid numeric
updates throw and leave the previous snapshot unchanged.

Status listeners use the observer pattern via Java property-change events.
Notifications are synchronous, run on the updating thread, and include the old
and new snapshots; listeners should be short and dispatch GUI work to Swing's
event thread. Remove listeners when they are no longer needed. Listener
exceptions propagate to the caller after the status has changed.
Each valid sensor sample advances its sensor's revision, even if its value is
unchanged, allowing consumers to refresh freshness timestamps.

There is no broker connection, subscription, topic mapping, message parser, or
data collection yet. When the message contract and MQTT transport are ready,
they must validate each payload before calling the appropriate accept method
and report connection changes. Consumers must treat disconnected data as
unavailable, even though the last values remain available for display.

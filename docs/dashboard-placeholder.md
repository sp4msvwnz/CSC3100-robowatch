# Dashboard placeholder

Run `mvn compile` and then
`java -cp target/classes com.robowatch.dashboard.DashboardApp 40` with a
graphical desktop. Replace `40` with the configured temperature warning
threshold in Celsius; it is an example, not a prescribed safety limit.

The window starts disconnected with unavailable readings. A future integration
can call `DashboardPanel.updateStatus` with snapshots; updates are dispatched to
the Swing event thread. The producer must supply the detection count and use
null for unavailable or untrustworthy values. The panel does not connect to
MQTT, calculate detection events, or determine reading freshness yet.

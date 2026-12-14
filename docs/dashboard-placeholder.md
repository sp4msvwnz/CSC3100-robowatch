# Dashboard placeholder

Run `mvn compile` and then
`java -cp target/classes com.robowatch.dashboard.DashboardApp 40` with a
graphical desktop. Replace `40` with the configured temperature warning
threshold in Celsius; it is an example, not a prescribed safety limit.

The window starts disconnected with unavailable readings. A future integration
can call `DashboardPanel.updateStatus` with snapshots; updates are dispatched to
the Swing event thread. The producer supplies the detection count, freshness
states, and any retained readings. The panel displays stale readings without
calling them safe. A shared `SafetyMonitor` can be passed in to use the same
temperature policy as pickup validation. The panel does not connect to MQTT,
calculate detection events, or determine reading freshness itself.

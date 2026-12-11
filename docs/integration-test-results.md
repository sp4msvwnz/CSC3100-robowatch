# Simulated workflow

This branch combines the four feature branches and adds a simulated workflow.
There is no physical sensor collection, MQTT broker connection, real arm
control, or MCP integration. The simulated safety loop is not a real-time or
hardware safety controller.

## Run the window

On the integration branch, with Java 17 or newer and Maven installed:

```sh
mvn compile
java -cp target/classes com.robowatch.integration.SimulatedWorkflowApp 40 10 30
```

The arguments are the temperature threshold in Celsius, the maximum pickup
distance, and the number of seconds before a reading becomes stale. These
example values are not real-world safety limits.

Click **Connect simulation**, enter a proximity and temperature, and send each
value. For example, with the arguments above, `5` and `30` allow a simulated
pickup; `15` is out of range and `41` is overheating. Click **Request simulated
pickup** to check the conditions. Disconnecting or allowing readings to become
stale stops an active simulated pickup. Resetting the stopped arm does not make
unsafe readings safe.

On this Mac, if Maven uses the Homebrew JDK whose font library fails to load,
select the installed Temurin JDK first:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
export PATH="$JAVA_HOME/bin:$PATH"
```

## Workflow behavior

Manual samples pass through the observable in-memory subscriber. A shared
snapshot tracks each reading, freshness, connection, detection, and event
count. The dashboard and pickup checks use the same temperature strategy.
The workflow checks safety after updates and on a periodic timer, and rejects
unknown or stale data. Identical repeated samples refresh their timestamps.
After a disconnection, both sensors need new readings. A detection after
unknown or stale proximity starts a new detection event.

The timer is best-effort: JVM scheduling can delay a check, so this simulation
must not be used to protect hardware. Window closure stops the timer and
removes the observer.

## Test results

`JAVA_HOME=$(/usr/libexec/java_home -v 25) mvn test` on this branch:
24 passed, one skipped. The automated tests use simulated input and cover
dashboard updates, detection counts, shared temperature policy, unsafe and
unknown pickups, invalid data, repeated samples, stale readings, and connection
loss. The skipped scenario requires a real broker and MCP integration.

| Scenario | Expected | Actual |
| --- | --- | --- |
| Simulated readings and safe pickup | Dashboard updates and simulated pickup starts | Passed |
| Out-of-range, overheating, or unavailable reading | Pickup is rejected | Passed |
| Unsafe change, connection loss, or stale data during pickup | Simulated arm enters STOPPED | Passed |
| Real MQTT broker and MCP status | Sensor updates reach the real components | Not run |

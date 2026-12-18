
#!/bin/sh
set -eu

# Sprint 1 - Task #25
# Configurable pickup-zone distance.
pickup_range="${PICKUP_RANGE:-10}"

publish_proximity() {
    distance="$1"

    if awk -v d="$distance" -v r="$pickup_range" \
        'BEGIN { exit !(d >= 0 && d <= r) }'; then
        detected=true
    else
        detected=false
    fi

    timestamp=$(date -u +"%Y-%m-%dT%H:%M:%SZ")

    mosquitto_pub \
        -h broker \
        -q 1 \
        -t "robowatch/sensors/proximity" \
        -m "{\"distance\":$distance,\"objectDetected\":$detected,\"timestamp\":\"$timestamp\"}"
}

publish_temperature() {
    temperature="$1"

    timestamp=$(date -u +"%Y-%m-%dT%H:%M:%SZ")

    mosquitto_pub \
        -h broker \
        -q 1 \
        -t "robowatch/sensors/temperature" \
        -m "{\"value\":$temperature,\"timestamp\":\"$timestamp\"}"
}

while true; do
    publish_proximity 5
    publish_temperature 39
    sleep 2

    publish_proximity 15
    publish_temperature 39
    sleep 2

    publish_proximity 5
    publish_temperature 41
    sleep 2
done


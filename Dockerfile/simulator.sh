#!/bin/sh
set -eu

publish() {
    mosquitto_pub -h broker -q 1 -t "$1" -m "{\"value\":$2}"
}

publish_temperature() {
	temperature="$1"

	timestamp=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
	mosquitto_pub -h broker -q 1 -t "robowatch/sensors/temperature" \
	       	-m "{\"value\":$temperature,\"timestamp\":\"$timestamp\"}"
}
while true; do
    publish robowatch/sensors/proximity 5
    publish_temperature 39
    sleep 2
    publish robowatch/sensors/proximity 15
    publish_temperature 39
    sleep 2
    publish robowatch/sensors/proximity 5
    publish_temperature 41
    sleep 2
done

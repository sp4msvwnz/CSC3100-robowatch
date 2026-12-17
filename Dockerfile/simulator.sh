#!/bin/sh
set -eu

publish() {
    mosquitto_pub -h broker -q 1 -t "$1" -m "{\"value\":$2}"
}

while true; do
    publish robowatch/sensors/proximity 5
    publish robowatch/sensors/temperature 39
    sleep 2
    publish robowatch/sensors/proximity 15
    publish robowatch/sensors/temperature 39
    sleep 2
    publish robowatch/sensors/proximity 5
    publish robowatch/sensors/temperature 41
    sleep 2
done

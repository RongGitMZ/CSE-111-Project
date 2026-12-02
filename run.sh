#!/usr/bin/env sh
set -eu

cd "$(dirname "$0")"

javac -cp ".:sqlite-jdbc-3.47.0.0.jar" CostlyCoApp.java
exec java -cp ".:sqlite-jdbc-3.47.0.0.jar" CostlyCoApp "$@"

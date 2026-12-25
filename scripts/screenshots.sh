#!/usr/bin/env bash
# Captures README screenshots of the sample app on a running emulator.
#
#   bash scripts/screenshots.sh fold    # a foldable, half opened and then flat
#   bash scripts/screenshots.sh phone   # a phone without a fold
#
# The sample logs SCENE_READY <scene>-flex or <scene>-flat, so a capture only happens when the
# posture the app sees is the one the README claims.
set -euo pipefail
source "$(dirname "$0")/screenshot-lib.sh"

# Puts the foldable in the state with the given name, such as HALF_OPENED, and its hinge at the given angle.
fold_to() {
  local id
  adb shell cmd device_state print-states
  id="$(adb shell cmd device_state print-states | grep -iE "name='?$1" | grep -oE "identifier=[0-9]+" | head -1 | cut -d= -f2)"
  [ -n "$id" ] || { echo "This emulator has no $1 state." >&2; exit 1; }
  adb shell cmd device_state state "$id"
  # The state alone leaves the hinge sensor where it was.
  adb emu sensor set hinge-angle0 "$2"
  sleep 4
}

# scene <intent scene> <expected log suffix> <file> <text on screen>
scene() {
  fresh_launch --es scene "$1"
  wait_for_scene "$1-$2" 60
  capture "$3" "$4"
}

install_sample
set_night_mode light
if [ "${1:-fold}" = fold ]; then
  fold_to HALF_OPENED 100
  # Turned so the fold runs from left to right: the pose of a small laptop.
  adb shell settings put system accelerometer_rotation 0
  adb shell settings put system user_rotation 1
  sleep 3
  scene player flex tabletop-player "Dawn to Dusk"
  scene touchpad flex tabletop-touchpad "Drag to move, tap to pick"
  scene hinge flex tabletop-hinge "From the hinge sensor"
  adb shell settings put system user_rotation 0
  sleep 3
  scene player flex book-player "Dawn to Dusk"
else
  scene player flat phone-player "Dawn to Dusk"
fi

#!/usr/bin/env bash
# Logged phone helpers. Source this file, then: ph_do "<step>" "<shell cmd>" "<undo cmd>"
export MSYS_NO_PATHCONV=1  # keep /sdcard etc. as phone paths
ADB="${ADB:-adb}"                      # or the full path to adb(.exe)
LOG="${LOG:-$PWD/backup/changes.log}"  # every change + its undo, one line each
mkdir -p "$(dirname "$LOG")"
ph() { "$ADB" shell "$@" < /dev/null 2>&1 | tr -d '\r'; }  # stdin closed so loops work
ph_do() {  # runs the command, logs it with its undo only if adb reports no failure
  local step="$1" cmd="$2" undo="$3" out
  out=$(ph "$cmd")
  if echo "$out" | grep -qiE "fail|error|exception|not found|unknown"; then
    echo "FAILED [$step] $cmd -> $out"; return 1
  fi
  printf '%s | %s | %s | %s\n' "$(date '+%F %T')" "$step" "$cmd" "$undo" >> "$LOG"
  echo "ok  $cmd ${out:+-> $out}"
}
# health check after each batch: launcher, Settings, dialer, SIM service
ph_check() {
  echo "launcher: $(ph cmd package resolve-activity --brief -c android.intent.category.HOME -a android.intent.action.MAIN | tail -1)"
  ph am start -W -n com.android.settings/.Settings | grep -E "Status|Error"
  ph am start -W -a android.intent.action.DIAL | grep -E "Status|Error"
  echo "voice service: $(ph dumpsys telephony.registry | grep -m1 -oE 'mVoiceRegState=[0-9]+\([A-Z_]+\)')"
  ph input keyevent KEYCODE_HOME
}
# tap the first on-screen element whose text matches (regex); scrolls down up to 6 times
ph_tap() {
  local i b
  for i in 1 2 3 4 5 6 7; do
    ph uiautomator dump /sdcard/ui.xml >/dev/null
    b=$(ph cat /sdcard/ui.xml | grep -oE "text=\"($1)\"[^>]*bounds=\"\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]\"" | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]')
    if [ -n "$b" ]; then
      set -- $(echo "$b" | tr '[],' '   ')
      ph input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); sleep 1.5; return 0
    fi
    ph input swipe 360 1200 360 500 300; sleep 1
  done
  echo "not found: $1"; return 1
}
ph_texts() { ph uiautomator dump /sdcard/ui.xml >/dev/null; ph cat /sdcard/ui.xml | grep -oE 'text="[^"]+"' | sed 's/text=//' | tr '\n' ' '; echo; }
# drag a home icon from (x1,y1) one page to the left, drop at (x2,y2)
ph_drag_left() {
  local x1=$1 y1=$2 x2=$3 y2=$4 x
  ph input motionevent DOWN $x1 $y1; sleep 2.2
  for x in $(seq $x1 -40 20); do ph input motionevent MOVE $x $y1; done
  ph input motionevent MOVE 5 $y1; sleep 0.9   # hover at edge -> launcher flips page
  ph input motionevent MOVE 60 $y1; sleep 0.3
  for x in $(seq 60 40 $x2); do ph input motionevent MOVE $x $y2; done
  ph input motionevent MOVE $x2 $y2; sleep 0.6; ph input motionevent UP $x2 $y2; sleep 1.2
}
# long-press the first element with matching text (scrolls like ph_tap)
ph_hold() {
  local i b
  for i in 1 2 3 4 5; do
    ph uiautomator dump /sdcard/ui.xml >/dev/null
    b=$(ph cat /sdcard/ui.xml | grep -oE "text=\"($1)\"[^>]*bounds=\"\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]\"" | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]')
    if [ -n "$b" ]; then set -- $(echo "$b" | tr '[],' '   '); local x=$(( ($1+$3)/2 )) y=$(( ($2+$4)/2 - 60 )); ph input swipe $x $y $x $y 2200; sleep 1.5; return 0; fi
    ph input swipe 360 1100 360 500 300; sleep 1
  done
  echo "not found: $1"; return 1
}

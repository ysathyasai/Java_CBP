#!/bin/sh
# Compile and run the source-only Java checks without MySQL or the GUI.
set -eu

if [ "$#" -ne 0 ]; then
    printf '%s\n' 'Usage: sh verify-offline.sh (no arguments; never connects to MySQL)' >&2
    exit 2
fi

root=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
javac=javac
java=java
if [ -n "${JAVA_HOME:-}" ]; then
    javac=$JAVA_HOME/bin/javac
    java=$JAVA_HOME/bin/java
fi
if ! command -v "$javac" >/dev/null 2>&1 || ! command -v "$java" >/dev/null 2>&1; then
    printf '%s\n' 'A JDK 17 or newer is required; set JAVA_HOME or put java and javac on PATH.' >&2
    exit 1
fi

work=$(mktemp -d "${TMPDIR:-/tmp}/yieldgrid-offline.XXXXXXXX")
trap 'rm -rf -- "$work"' EXIT
trap 'exit 129' HUP
trap 'exit 130' INT
trap 'exit 143' TERM

cd -- "$root"
find src -type f -name '*.java' -print > "$work/paths"
test -s "$work/paths" || { printf '%s\n' 'No Java sources found under src.' >&2; exit 1; }
# Quote and escape each relative path for javac's argument-file parser.
sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/' "$work/paths" > "$work/sources"
mkdir -- "$work/classes"
"$javac" -version
"$javac" --release 17 -encoding UTF-8 -classpath "$work/classes" -d "$work/classes" "@$work/sources"

cd -- "$work"
"$java" -Djava.awt.headless=true -Dfile.encoding=windows-1252 -cp "$work/classes" yieldgrid.test.WorkflowVerificationTest
printf '%s\n' 'YieldGrid offline verification completed.'

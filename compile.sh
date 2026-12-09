#!/bin/sh
(
    set -e
    SCRIPT_PATH=${BASH_SOURCE:-$0}
    ROOT_DIR=$(CDPATH= cd -- "$(dirname -- "$SCRIPT_PATH")" && pwd)
    cd "$ROOT_DIR"
    export CLASSPATH="$ROOT_DIR/pg73jdbc3.jar${CLASSPATH:+:$CLASSPATH}"
    javac -cp "$CLASSPATH" PetAdoptionDbExplorer.java
    exec java -cp ".:$CLASSPATH" PetAdoptionDbExplorer "${USER}_DB" "$PGPORT" "$USER"
)


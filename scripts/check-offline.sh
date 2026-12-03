#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p target/offline
find src/main/java -name '*.java' ! -name 'MongoStore.java' ! -name 'MongoStoreFactory.java' ! -name 'Main.java' > target/offline/sources.txt
javac --release 21 -d target/offline @target/offline/sources.txt src/test/java/ca/ufv/tutoring/BehaviourChecks.java src/test/java/ca/ufv/tutoring/MemoryConsole.java
java -cp target/offline ca.ufv.tutoring.BehaviourChecks
if [[ "${1:-}" == "--console" ]]; then java -cp target/offline ca.ufv.tutoring.MemoryConsole; fi

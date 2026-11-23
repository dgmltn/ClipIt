#!/usr/bin/env bash
# Prints the latest STABLE version of every dependency in gradle/libs.versions.toml.
set -euo pipefail
stable() { grep -v -E -i 'alpha|beta|rc|dev|snapshot|eap|-M[0-9]' | sort -V | tail -1; }
mc() { curl -sf "https://repo.maven.apache.org/maven2/$1/maven-metadata.xml" | grep -o '<version>[^<]*' | sed 's/<version>//' | stable; }
gm() { curl -sf "https://dl.google.com/android/maven2/$1/group-index.xml" | grep -o "<$2 versions=\"[^\"]*\"" | sed 's/.*versions="//;s/"//' | tr ',' '\n' | stable; }
printf '%-28s %s\n' kotlin                "$(mc org/jetbrains/kotlin/kotlin-stdlib)"
printf '%-28s %s\n' agp                   "$(gm com/android/tools/build gradle)"
printf '%-28s %s\n' gradle                "$(curl -sf https://services.gradle.org/versions/current | sed -n 's/.*"version" *: *"\([^"]*\)".*/\1/p')"
printf '%-28s %s\n' composeMultiplatform  "$(mc org/jetbrains/compose/ui/ui)"
printf '%-28s %s\n' composeMaterial3      "$(mc org/jetbrains/compose/material3/material3)"
printf '%-28s %s\n' coroutines            "$(mc org/jetbrains/kotlinx/kotlinx-coroutines-core)"
printf '%-28s %s\n' serialization         "$(mc org/jetbrains/kotlinx/kotlinx-serialization-json)"
printf '%-28s %s\n' kermit                "$(mc co/touchlab/kermit)"
printf '%-28s %s\n' nav3Runtime           "$(gm androidx/navigation3 navigation3-runtime)"
printf '%-28s %s\n' nav3Ui                "$(mc org/jetbrains/androidx/navigation3/navigation3-ui)"
printf '%-28s %s\n' lifecycle             "$(mc org/jetbrains/androidx/lifecycle/lifecycle-viewmodel)"
printf '%-28s %s\n' activityCompose       "$(gm androidx/activity activity-compose)"
printf '%-28s %s\n' datastorePreferences  "$(gm androidx/datastore datastore-preferences-core)"
printf '%-28s %s\n' koin                  "$(mc io/insert-koin/koin-bom)"
printf '%-28s %s\n' kotlinxCollectionsImmutable "$(mc org/jetbrains/kotlinx/kotlinx-collections-immutable)"
printf '%-28s %s\n' ksp                   "$(mc com/google/devtools/ksp/symbol-processing-api)"
printf '%-28s %s\n' room3                 "$(gm androidx/room3 room3-runtime)"
printf '%-28s %s\n' sqlite                "$(gm androidx/sqlite sqlite-bundled)"
printf '%-28s %s\n' okio                  "$(mc com/squareup/okio/okio)"

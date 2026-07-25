#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

usage() {
  cat <<'EOF'
Usage:
  ./scripts/dev.sh compile
  ./scripts/dev.sh build
  ./scripts/dev.sh validate
  ./scripts/dev.sh smoke-server
  ./scripts/dev.sh gradle <task> [args...]

The historical Forge 1.12.2 harness is scripts/dev-1.12.2.sh.
EOF
}

check_jar() {
  local jar_path
  jar_path="$(find "$ROOT/build/libs" -maxdepth 1 -type f -name 'Thaumcraft-*.jar' ! -name '*-sources.jar' -print -quit)"
  if [[ -z "$jar_path" ]]; then
    printf 'No Thaumcraft jar found under build/libs.\n' >&2
    return 1
  fi
  if ! jar tf "$jar_path" | grep -Fxq 'META-INF/mods.toml'; then
    printf 'Built jar is missing META-INF/mods.toml: %s\n' "$jar_path" >&2
    return 1
  fi
  printf 'Jar verified: %s\n' "$jar_path"
}

smoke_server() {
  mkdir -p run
  printf 'eula=true\n' > run/eula.txt
  local status=0
  timeout "${THAUMCRAFT_SMOKE_TIMEOUT:-180s}" ./gradlew runServer --no-daemon \
    > run/smoke-server.log 2>&1 || status=$?

  if ! grep -Fq 'Done (' run/logs/latest.log 2>/dev/null; then
    printf 'Server did not reach ready state; see run/smoke-server.log.\n' >&2
    return 1
  fi
  if grep -Eq 'FATAL|Exception in server tick loop|Failed to start the minecraft server|ModLoadingException' \
      run/smoke-server.log run/logs/latest.log 2>/dev/null; then
    printf 'Server log contains a fatal marker; see run/smoke-server.log.\n' >&2
    return 1
  fi
  if [[ "$status" -ne 0 && "$status" -ne 124 ]]; then
    printf 'Server process exited unexpectedly with status %s.\n' "$status" >&2
    return "$status"
  fi
  printf 'Dedicated server reached ready state.\n'
}

case "${1:-help}" in
  help|-h|--help)
    usage
    ;;
  compile)
    ./gradlew compileJava
    ;;
  build)
    ./gradlew build
    ;;
  validate)
    ./gradlew build
    check_jar
    ;;
  smoke-server)
    smoke_server
    ;;
  gradle)
    shift
    ./gradlew "$@"
    ;;
  *)
    usage >&2
    exit 2
    ;;
esac

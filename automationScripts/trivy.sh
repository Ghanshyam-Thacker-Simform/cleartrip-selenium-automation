#!/usr/bin/env bash
# Runs the pinned Trivy image ($TRIVY_IMAGE) on the checkout, mounted at /src.
#   automationScripts/trivy.sh fs --format sarif --output /src/reports/trivy.sarif /src
# Maven POMs are read from ~/.m2 (filled by `mvn dependency:resolve`), so Trivy never hits Maven Central,
# which rate-limits bursts of POM downloads.
set -euo pipefail
cache="${RUNNER_TEMP:-/tmp}/trivy-cache"
mkdir -p "$cache"
subcommand="$1"; shift
docker run --rm -u "$(id -u):$(id -g)" -e HOME=/home/u \
  -v "$HOME/.m2:/home/u/.m2:ro" -v "$PWD:/src" -v "$cache:/cache" \
  "${TRIVY_IMAGE:?set TRIVY_IMAGE}" "$subcommand" \
  --cache-dir /cache --offline-scan --quiet \
  --skip-dirs /src/reports --skip-dirs /src/target --skip-dirs /src/.allure \
  "$@"

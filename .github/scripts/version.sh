#!/usr/bin/env bash
# Works out the version of a cloud build and hands it to the later steps of the job
# (KHARCHA_VERSION_CODE and KHARCHA_VERSION_NAME, read by app/build.gradle.kts).
# Needs the full history and the tags: check out with fetch-depth 0.
#
#   version.sh dev              1.0.1-dev.<short commit>
#   version.sh stable v1.0.1    1.0.1
#
# Version code = 1000 + the number of commits up to the commit being built. It only
# depends on the commit, so it cannot go backwards while main only moves forward, and it
# is the same number whichever workflow builds that commit. docs/RELEASE.md explains it.
set -euo pipefail

channel=$1
code=$((1000 + $(git rev-list --count HEAD)))

# The version after the newest stable tag: v1.0.3 -> 1.0.4. Before the first stable, 1.0.0.
next_patch() {
  local last
  last=$(git tag --list 'v[0-9]*.[0-9]*.[0-9]*' --sort=-v:refname | grep -E '^v[0-9]+\.[0-9]+\.[0-9]+$' | head -n 1 || true)
  if [ -z "$last" ]; then echo "1.0.0"; return; fi
  local major minor patch
  IFS=. read -r major minor patch <<< "${last#v}"
  echo "${major}.${minor}.$((patch + 1))"
}

case "$channel" in
  dev) name="$(next_patch)-dev.$(git rev-parse --short=7 HEAD)" ;;
  stable)
    tag=${2:?"stable needs the tag, e.g. v1.0.1"}
    if ! [[ "$tag" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
      echo "::error::'$tag' is not a stable tag. It must look like v1.0.1." >&2
      exit 1
    fi
    name=${tag#v}
    ;;
  *) echo "Unknown channel '$channel'" >&2; exit 1 ;;
esac

echo "Version ${name} (version code ${code})"
if [ -n "${GITHUB_ENV:-}" ]; then
  echo "KHARCHA_VERSION_CODE=${code}" >> "$GITHUB_ENV"
  echo "KHARCHA_VERSION_NAME=${name}" >> "$GITHUB_ENV"
fi
if [ -n "${GITHUB_OUTPUT:-}" ]; then
  echo "code=${code}" >> "$GITHUB_OUTPUT"
  echo "name=${name}" >> "$GITHUB_OUTPUT"
fi

#!/usr/bin/env bash

set -euo pipefail

LAST_TAG=$(git describe --tags --abbrev=0 2>/dev/null || echo "")
RANGE="${LAST_TAG:+${LAST_TAG}..}HEAD"
DATE=$(date +%Y-%m-%d)

echo "## Release ($DATE)"
echo ""

print_section() {
  local title="$1"
  local pattern="$2"
  local commits
  commits=$(git log "$RANGE" --no-merges --grep="$pattern" -E --pretty=format:"- %s (%h)")
  
  if [ -n "$commits" ]; then
    echo "### $title"
    echo "$commits" | sed -E 's/^- [a-z]+(\([^)]+\))?!?: /- /'
    echo ""
  fi
}

print_section "Breaking Changes" "^[a-z]+(\([^)]+\))?!:"
print_section "Features" "^feat(\([^)]+\))?:"
print_section "Bug Fixes" "^fix(\([^)]+\))?:"
print_section "Other Changes" "^(chore|docs|refactor|perf|ci|build)(\([^)]+\))?:"

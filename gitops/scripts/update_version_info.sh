#!/usr/bin/env bash

set -euo pipefail

apply_version_tag() {
  updated_version_tag="${1}"
  commit_hash="${2}"
  git tag "${updated_version_tag}" "${commit_hash}"
}

ROOT_DIR='.'
export VERSION_WAS_UPDATED='false'

TARGET_BRANCH="${CURRENT_BRANCH:-}" || "$(git branch --show-current)"
IS_TESTING="${TESTING:-false}"
SHOULD_PUSH="$([[ ${IS_TESTING} == 'false' ]] &&  echo 'true' || echo 'false' )"

echo "${TARGET_BRANCH}"
if [[ ! "${TARGET_BRANCH}" =~ main|staging ]]; then
  echo "Version updates are only permitted on the 'main' or 'staging' branch."
  return 
fi

GIT_TAG_ITEM="$(git for-each-ref refs/tags  --sort='authordate' --format='%(refname:short):%(objecttype):%(authordate:unix)' | grep -E '^v[[:digit:]]+\.[[:digit:]]+\.[[:digit:]]+(-beta.[[:digit:]]+)?:(tag|commit).*$' | tail -n 1 || echo '')"
IFS=':' read -r TAG_NAME OBJECT_TYPE TAG_TIME <<< $GIT_TAG_ITEM

CHANGES="$(git --no-pager  log --pretty='%s;%ct;%h' --date-order --branches ${TARGET_BRANCH} --after ${TAG_TIME:-'315532800'})"
FEAT_OR_FIX_ITEMS="$(grep -E '^(feat|fix)(\(.*\))?:.*;.*$' <<< ${CHANGES} || echo '')"
COMMIT_TYPE="$([[ -n "$(grep -E '^feat.*$' <<< ${FEAT_OR_FIX_ITEMS} || echo '')" ]] && echo 'feat' || echo 'fix')"
COMMIT_PREFIX="release(${COMMIT_TYPE})"

if [[ -z ${FEAT_OR_FIX_ITEMS} ]]; then
  return 
fi

source "${SCRIPTS_PATH}/bump_version.sh"
export VERSION_WAS_UPDATED="${VERSION_WAS_BUMPED}"

if [[ ${VERSION_WAS_UPDATED} == 'false' ]]; then
  return
fi

VERSION_TAG="v${BUMP_VERSION}"
"${SCRIPTS_PATH}/write_change_log.sh" > "${ROOT_DIR}/CHANGELOG.md"

if [[ "${IS_TESTING}" == 'false' ]]; then
  git config user.name "github-actions[bot]"
  git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
fi

git add "${ROOT_DIR}";git commit -m "${COMMIT_PREFIX}: release ${VERSION_TAG}"
apply_version_tag "${VERSION_TAG}" "$(git rev-parse HEAD)"

export VERSION_WAS_UPDATED='true'

if [[ ${SHOULD_PUSH} == 'true' ]]; then
  echo "${BUMP_VERSION}"
  git switch ${TARGET_BRANCH}
  git pull origin ${TARGET_BRANCH} --rebase -X theirs || 'true'
  git push origin ${TARGET_BRANCH} --follow-tags
 
  release_branch="release/${BUMP_VERSION}"
  git switch -C "${release_branch}"
  git pull origin ${release_branch} --rebase -X theirs || 'true'
  git push origin "${release_branch}" --follow-tags
fi
#!/usr/bin/env bash

set -euo pipefail

export RELEASE_MODE="$([[ ${CURRENT_BRANCH} == 'main' ]] && echo 'stable' || ([[ ${CURRENT_BRANCH} == 'staging' ]] && echo 'pre' || echo 'none'))"

echo "${FEAT_OR_FIX_ITEMS}"
if [[ -z ${FEAT_OR_FIX_ITEMS} ]]; then
  export VERSION_WAS_BUMPED='false'
  return 
fi

FEAT_ITEMS="$(echo "${FEAT_OR_FIX_ITEMS}" | grep -E '^feat.*$' || echo '')"
FIX_ITEMS="$(echo "${FEAT_OR_FIX_ITEMS}" | grep -E '^fix.*$' || echo '')"

get_initial_version() {
  initial_stable_version="0.1.0"
  
  case $RELEASE_MODE in
    'stable') 
      echo "${initial_stable_version}"
      ;;
    'pre')
      echo "${initial_stable_version}-beta.1"
      ;;
    *) echo ''
      ;;
  esac 
}

echo "${FEAT_ITEMS}"
echo "${FEAT_ITEMS}"

has_taggable_commits() {
  if [[ -z ${FEAT_ITEMS} ]] && [[ -z ${FIX_ITEMS} ]]; then
      echo 'false'
      return
  fi
  
  echo 'true'
}

if [[  "$(has_taggable_commits)" == 'false' ]]; then
  export BUMP_VERSION=''
  export VERSION_WAS_BUMPED='false'
  return 
fi

echo "Has taggable commits."

if [[ -z ${GIT_TAG_ITEM} ]]; then
  inital_version="$(get_initial_version)"
  export BUMP_VERSION="${inital_version}"
  export VERSION_WAS_BUMPED='true'
  return 
fi

INCREMENT="$([[ -n "${FEAT_ITEMS}" ]] &&  echo "minor" || echo "patch")"
VERSION=${TAG_NAME:1}

increment_stable_version() {
      major="$1"
      minor="$2"
      patch="$3"
 
      case $INCREMENT in
        'major') 
          major="$((major + 1))"
          ;;
        'minor') 
          minor="$((minor + 1))"
          ;;
        'patch') 
          patch="$((patch + 1))"
          ;;
      esac 
      
      echo "${major}.${minor}.${patch}"
}

get_updated_version() {
  if [[ ${RELEASE_MODE} == 'pre' ]]; then
    if [[ "${VERSION}" =~ (.+)-beta.([[:digit:]]+) ]]; then 
      stable="${BASH_REMATCH[1]}"
      pre="${BASH_REMATCH[2]}"
      pre_inc="$((pre + 1))"
      
      echo "${stable}-beta.${pre_inc}"
      return 
    fi
    
    if [[ "${VERSION}" =~ ([[:digit:]]+)\.([[:digit:]]+)\.([[:digit:]]+) ]]; then
      updated=$(increment_stable_version "${BASH_REMATCH[1]}" "${BASH_REMATCH[2]}" "${BASH_REMATCH[3]}")
      echo "${updated}-beta.1"
      return
    fi
  fi
  
  if [[ ${RELEASE_MODE} == 'stable' ]] && [[ "${VERSION}" =~ (.+)-beta.([[:digit:]]+) ]]; then 
        echo "${BASH_REMATCH[1]}"
        return 
  fi
  
  echo "${VERSION}"
}

BUMP_VERSION=$(get_updated_version)

if [[ -z {BUMP_VERSION} ]] || [[ ${VERSION} == ${BUMP_VERSION} ]]; then
  export BUMP_VERSION=''
  export VERSION_WAS_BUMPED='false'
  return 
fi

export BUMP_VERSION
export VERSION_WAS_BUMPED='true'


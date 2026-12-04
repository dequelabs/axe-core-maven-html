#!/bin/bash

# Fail on first error.
set -e

releaseLevel="$1"

oldVersion="$(node -pe 'require("./package.json").version')"

# The release actions that call this script check the repository out themselves
# and don't install dependencies, so install the release tooling here.
# --ignore-scripts skips the root "prepare" script so husky's git hooks aren't
# installed for the release commit the calling action creates.
pnpm install --frozen-lockfile --ignore-scripts

# TODO: standard-version is now deprecated: https://github.com/dequelabs/axe-core-maven-html/issues/366
# If no release level is specified, let standard-version handle versioning
if [ -z "$releaseLevel" ]
then
  pnpm exec standard-version --skip.commit=true --skip.changelog=true --skip.tag=true
else
  pnpm exec standard-version --release-as "$releaseLevel" --skip.commit=true --skip.changelog=true --skip.tag=true
fi

newVersion="$(node -pe 'require("./package.json").version')"


# xmlstarlet is used to edit xml files
sudo apt-get install -y xmlstarlet

updateXML() {
  xpath="$1"
  newValue="$2"
  file="$3"

  # Update file inplace (--inplace) and preserve formatting (-P)
  xmlstarlet edit -P --inplace --update "$xpath" --value "$newValue" "$file"
}

versionXpath=/_:project/_:version
parentVersionXpath=/_:project/_:parent/_:version
# Reads as: Select the "version" node of the "dependency" node that has a "groupId" node which matches "com.deque.html.axe-devtools"
dequeDepVersionXpath='/_:project/_:dependencies/_:dependency[_:groupId="com.deque.html.axe-core"]/_:version'
propertiesVersionXpath=/_:project/_:properties/_:version

updateXML "$versionXpath" "$newVersion" pom.xml

# Update version, the version of parent, and version of any ADT deps in our ADT packages
for package in utilities selenium playwright; do
  updateXML "$versionXpath" "$newVersion" "$package"/pom.xml
  updateXML "$parentVersionXpath" "$newVersion" "$package"/pom.xml
  # If no dep is found no change will be made
  updateXML "$dequeDepVersionXpath" "$newVersion" "$package"/pom.xml
done

pnpm exec conventional-changelog -p angular -i CHANGELOG.md -s


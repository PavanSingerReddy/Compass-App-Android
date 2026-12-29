#!/bin/sh
# Keeps README.md and ARCHITECTURE.md in step with the code. Configured in .claude/settings.json.
#
#   start  remembers how the code and the documents look when a session begins
#   stop   if the code has changed since then and the documents have not, sends Claude back once to
#          review them. It asks once for each change, so it can never keep a session from ending.
#
# Nothing here changes the project: it reads files and keeps two checksums in the temporary folder.

input=$(cat)
root=$(git -C "${CLAUDE_PROJECT_DIR:-.}" rev-parse --show-toplevel 2>/dev/null) || exit 0
cd "$root" || exit 0

session=$(printf '%s' "$input" | sed -n 's/.*"session_id" *: *"\([A-Za-z0-9_-]*\)".*/\1/p' | head -n 1)
state="${TMPDIR:-/tmp}/compass-docs-check-${session:-unknown}"

# One checksum over tracked and new files. Ignored files, such as build output, do not count.
checksum() {
    git ls-files -z --cached --others --exclude-standard -- "$@" | xargs -0 cksum 2>/dev/null | cksum
}

code=$(checksum app gradle build.gradle.kts settings.gradle.kts gradle.properties)
docs=$(checksum README.md ARCHITECTURE.md docs)

remember() { printf '%s\n%s\n' "$code" "$docs" > "$state"; }

if [ "$1" = start ] || [ ! -f "$state" ]; then
    # Resuming or compacting a session must not forget changes that were not reviewed yet.
    [ -f "$state" ] || remember
    exit 0
fi

code_before=$(sed -n 1p "$state")
docs_before=$(sed -n 2p "$state")
remember

[ "$code" = "$code_before" ] && exit 0
[ "$docs" != "$docs_before" ] && exit 0
printf '%s' "$input" | grep -q '"stop_hook_active" *: *true' && exit 0

cat <<'JSON'
{"decision": "block", "reason": "The code or build files changed, but README.md, ARCHITECTURE.md and docs/ did not. Follow 'Keep the documentation true' in AGENTS.md: compare your change with these documents and update every statement that is no longer correct or complete. If nothing in them is affected, change nothing and say so in one sentence."}
JSON

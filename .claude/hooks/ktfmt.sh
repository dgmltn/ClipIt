#!/usr/bin/env bash
f=$(jq -r '.tool_input.file_path // empty')
[[ "$f" == *.kt || "$f" == *.kts ]] || exit 0
cd "$CLAUDE_PROJECT_DIR" || exit 0
rel="${f#"$CLAUDE_PROJECT_DIR"/}"
./gradlew -q :ktfmtFormatFiles --include-only="$rel" >/dev/null 2>&1 || true
exit 0

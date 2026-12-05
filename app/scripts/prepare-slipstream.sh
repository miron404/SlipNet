#!/usr/bin/env bash
set -euo pipefail

script_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
patch_file="$script_dir/slipstream-runtime-key.patch"
cd "$script_dir/../src/main/rust/slipstream-rust"
if git apply --unidiff-zero --check --reverse "$patch_file" >/dev/null 2>&1; then
    exit 0
fi
git apply --unidiff-zero "$patch_file"

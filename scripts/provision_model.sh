#!/usr/bin/env bash
#
# Provision an on-device .task model for PrepareIt.
#
# Modes:
#   1) Gemma (gated) download — requires a Hugging Face token with the Gemma
#      license accepted on https://huggingface.co/litert-community/Gemma3-1B-IT
#        HF_TOKEN=hf_xxx ./scripts/provision_model.sh gemma
#
#   2) Use a local .task file you already downloaded:
#        ./scripts/provision_model.sh /path/to/model.task
#
#   3) Ungated validation model (Qwen2.5-0.5B, no token needed):
#        ./scripts/provision_model.sh qwen
#
# After provisioning it pushes to the shared, app-independent model folder used by all of the
# organisation's apps (see SharedModelStore.kt) and (optionally) runs the on-device inference test.
#
set -euo pipefail

DEVICE_DIR="/sdcard/Documents/com.navratansoni/models/gemma"
DEVICE_PATH="$DEVICE_DIR/model.task"
WORKDIR="${TMPDIR:-/tmp}/studymind-models"
mkdir -p "$WORKDIR"

GEMMA_REPO="litert-community/Gemma3-1B-IT"
GEMMA_FILE="Gemma3-1B-IT_multi-prefill-seq_q4_block128_ekv1280.task"
QWEN_REPO="litert-community/Qwen2.5-0.5B-Instruct"
QWEN_FILE="Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task"

arg="${1:-}"
local_file=""

download() { # repo file auth(0/1) -> echoes local path
  local repo="$1"
  local file="$2"
  local auth="$3"
  local out="$WORKDIR/$file"
  local url="https://huggingface.co/$repo/resolve/main/$file?download=true"
  echo ">> Downloading $repo/$file" >&2
  if [ "$auth" = "1" ]; then
    if [ -z "${HF_TOKEN:-}" ]; then
      echo "ERROR: HF_TOKEN is not set. Create a read token at" >&2
      echo "       https://huggingface.co/settings/tokens and accept the Gemma" >&2
      echo "       license at https://huggingface.co/$repo , then re-run:" >&2
      echo "       HF_TOKEN=hf_xxx $0 gemma" >&2
      exit 3
    fi
    curl -fL -H "Authorization: Bearer $HF_TOKEN" -o "$out" "$url"
  else
    curl -fL -o "$out" "$url"
  fi
  echo "$out"
}

case "$arg" in
  gemma) local_file="$(download "$GEMMA_REPO" "$GEMMA_FILE" 1)" ;;
  qwen)  local_file="$(download "$QWEN_REPO" "$QWEN_FILE" 0)" ;;
  "" )   echo "Usage: $0 {gemma|qwen|/path/to/model.task}" >&2; exit 2 ;;
  * )
    [ -f "$arg" ] || { echo "File not found: $arg" >&2; exit 1; }
    local_file="$arg" ;;
esac

echo ">> Model ready at: $local_file ($(du -h "$local_file" | cut -f1))"

echo ">> Pushing to device $DEVICE_PATH"
adb shell "mkdir -p $DEVICE_DIR"
adb push "$local_file" "$DEVICE_PATH"
adb shell ls -l "$DEVICE_PATH"

if [ "${RUN_TEST:-0}" = "1" ]; then
  echo ">> Running on-device inference test"
  ./gradlew :app:connectedDebugAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.class=com.navratan.prepareit.LocalInferenceSmokeTest
fi

echo ">> Done. Launch the app, tap Load model, then Run inference."

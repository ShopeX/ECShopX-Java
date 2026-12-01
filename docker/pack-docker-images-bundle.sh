#!/usr/bin/env bash
# Pack the CDN Docker image bundle the same way install-docker-images.sh expects:
#
#   docker save --platform linux/amd64 <tags...> | gzip > ecx-java-docker-images.zip
#   gunzip -c ecx-java-docker-images.zip | docker load
#
# Note: the file extension is .zip historically, but the payload is gzip'd
# docker save (not a ZIP archive). Docker Engine 29+ with containerd image
# store emits OCI layout; older engines emitted legacy docker-archive.
# Both load via the same gunzip | docker load pipeline.
#
# Always pass --platform (default linux/amd64). A bare multi-arch
# `docker save` embeds attestation / foreign-platform manifests that
# reference blobs not present in the tar; clients then fail mid-load with
# "blobs/sha256/...: no such file or directory".
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT_DIR="${OUT_DIR:-$PROJECT_ROOT/docker/images}"
OUT_FILE="${OUT_FILE:-$OUT_DIR/ecx-java-docker-images.zip}"
PLATFORM="${DOCKER_PLATFORM:-linux/amd64}"

# Keep in sync with docker-lite/images.env
IMAGES=(
  "${RUNTIME_BASE_IMAGE:-ecshopx-java:25-node22-openresty}"
  "${MAVEN_BUILD_IMAGE:-maven:3.9-eclipse-temurin-25}"
  "${MYSQL_IMAGE:-mysql:8.0}"
  "${REDIS_IMAGE:-redis:7-alpine}"
  "${XXL_JOB_IMAGE:-xuxueli/xxl-job-admin:2.5.0}"
)

usage() {
  cat <<'EOF'
Usage: ./docker/pack-docker-images-bundle.sh

Env:
  OUT_DIR / OUT_FILE   Output path (default docker/images/ecx-java-docker-images.zip)
  DOCKER_PLATFORM      Platform saved into the bundle (default linux/amd64)
  RUNTIME_BASE_IMAGE / MAVEN_BUILD_IMAGE / MYSQL_IMAGE / REDIS_IMAGE / XXL_JOB_IMAGE
EOF
}

if [ "${1:-}" = "-h" ] || [ "${1:-}" = "--help" ]; then
  usage
  exit 0
fi

for img in "${IMAGES[@]}"; do
  docker image inspect "$img" >/dev/null 2>&1 || {
    echo "ERROR: missing image: $img" >&2
    echo "HINT: pull with --platform $PLATFORM (DaoCloud prefix OK), then retag to $img" >&2
    exit 1
  }
done

mkdir -p "$(dirname "$OUT_FILE")"
tmp="${OUT_FILE}.partial"
rm -f "$tmp"
echo "[pack] docker save --platform $PLATFORM ${IMAGES[*]} | gzip > $OUT_FILE"
docker save --platform "$PLATFORM" "${IMAGES[@]}" | gzip -c > "$tmp"
mv "$tmp" "$OUT_FILE"

echo "[verify] format + tags"
file "$OUT_FILE"
# Prefer gzip -dc: macOS gunzip mis-handles a .zip suffix.
if gzip -dc "$OUT_FILE" | tar -t | grep -qx 'index.json'; then
  echo "[verify] OCI layout (index.json)"
  gzip -dc "$OUT_FILE" | tar -xO index.json | python3 -m json.tool | head -80
elif gzip -dc "$OUT_FILE" | tar -t | grep -qx 'repositories'; then
  echo "[verify] legacy docker-archive (repositories)"
  gzip -dc "$OUT_FILE" | tar -xO repositories | python3 -m json.tool
else
  echo "ERROR: neither index.json nor repositories found in bundle" >&2
  exit 1
fi

# Fail the pack if index/manifest digests point at blobs missing from the tar
# (Docker 29 multi-arch attestation failure mode). Do not walk image *config*
# JSON — those embed rootfs.diff_ids that are not separate blob files.
python3 - "$OUT_FILE" <<'PY'
import json, sys, tarfile

path = sys.argv[1]

def blob_path(digest: str) -> str:
    return "blobs/sha256/" + digest.split(":", 1)[1]

def load_json(tar, name):
    return json.load(tar.extractfile(name))

with tarfile.open(path, "r:gz") as tar:
    names = set(tar.getnames())
    if "index.json" not in names:
        print("[verify] legacy archive — skip OCI blob completeness check")
        sys.exit(0)

    missing = []
    index = load_json(tar, "index.json")
    for m in index.get("manifests") or []:
        dig = m.get("digest")
        if not isinstance(dig, str) or not dig.startswith("sha256:"):
            continue
        bp = blob_path(dig)
        if bp not in names:
            missing.append(("index.json", dig))
            continue
        manifest = load_json(tar, bp)
        for key in ("config",):
            cfg = manifest.get(key) or {}
            cd = cfg.get("digest")
            if isinstance(cd, str) and cd.startswith("sha256:") and blob_path(cd) not in names:
                missing.append((bp, cd))
        for layer in manifest.get("layers") or []:
            ld = layer.get("digest")
            if isinstance(ld, str) and ld.startswith("sha256:") and blob_path(ld) not in names:
                missing.append((bp, ld))

if missing:
    seen = set()
    uniq = []
    for item in missing:
        if item in seen:
            continue
        seen.add(item)
        uniq.append(item)
    print(f"ERROR: {len(uniq)} manifest digest(s) missing from tar", file=sys.stderr)
    for name, dig in uniq[:20]:
        print(f"  {dig}  (from {name})", file=sys.stderr)
    print("HINT: repack with docker save --platform linux/amd64 ...", file=sys.stderr)
    sys.exit(1)
print("[verify] OCI manifest/layer blob references are complete")
PY

ls -lh "$OUT_FILE"
echo "[ok] $OUT_FILE"
echo "[hint] upload to CDN path used by DOCKER_IMAGES_BUNDLE_URL, then clients run:"
echo "       gunzip -c ecx-java-docker-images.zip | docker load"

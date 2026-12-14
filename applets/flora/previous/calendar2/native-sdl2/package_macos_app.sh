#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
BUILD_DIR="${SCRIPT_DIR}/build-macos-app"
APP_BUNDLE="${REPO_ROOT}/bin/osx.app"
CONTENTS_DIR="${APP_BUNDLE}/Contents"
MACOS_DIR="${CONTENTS_DIR}/MacOS"
RESOURCES_DIR="${CONTENTS_DIR}/Resources"
FRAMEWORKS_DIR="${CONTENTS_DIR}/Frameworks"
EXECUTABLE_NAME="maeda_cal2"
ICON_SOURCE="${REPO_ROOT}/PR/cal3beta.jpg"
SDL2_BASENAME="libSDL2-2.0.0.dylib"

if [[ "${OSTYPE}" != darwin* ]]; then
    echo "This packaging script only runs on macOS." >&2
    exit 1
fi

if ! command -v cmake >/dev/null 2>&1; then
    echo "cmake is required to build the macOS app bundle." >&2
    exit 1
fi

if ! command -v iconutil >/dev/null 2>&1; then
    echo "iconutil is required to build the Finder icon." >&2
    exit 1
fi

cmake -S "${SCRIPT_DIR}" -B "${BUILD_DIR}" -DCMAKE_BUILD_TYPE=Release
cmake --build "${BUILD_DIR}" --config Release

mkdir -p "${REPO_ROOT}/bin"
rm -rf "${APP_BUNDLE}"
mkdir -p "${MACOS_DIR}" "${RESOURCES_DIR}" "${FRAMEWORKS_DIR}"

cp "${BUILD_DIR}/${EXECUTABLE_NAME}" "${MACOS_DIR}/${EXECUTABLE_NAME}"
cp -R "${SCRIPT_DIR}/assets" "${RESOURCES_DIR}/assets"

SDL2_SOURCE="$(otool -L "${BUILD_DIR}/${EXECUTABLE_NAME}" | awk -v lib="${SDL2_BASENAME}" '$1 ~ lib { print $1; exit }')"
if [[ -z "${SDL2_SOURCE}" ]]; then
    echo "Unable to locate ${SDL2_BASENAME} from the built executable." >&2
    exit 1
fi

cp "${SDL2_SOURCE}" "${FRAMEWORKS_DIR}/${SDL2_BASENAME}"
chmod 755 "${MACOS_DIR}/${EXECUTABLE_NAME}" "${FRAMEWORKS_DIR}/${SDL2_BASENAME}"

install_name_tool -id "@executable_path/../Frameworks/${SDL2_BASENAME}" "${FRAMEWORKS_DIR}/${SDL2_BASENAME}"
install_name_tool -change "${SDL2_SOURCE}" "@executable_path/../Frameworks/${SDL2_BASENAME}" "${MACOS_DIR}/${EXECUTABLE_NAME}"

ICONSET_DIR="${BUILD_DIR}/AppIcon.iconset"
ICON_MASTER="${BUILD_DIR}/AppIcon-master.png"
rm -rf "${ICONSET_DIR}"
mkdir -p "${ICONSET_DIR}"

sips -s format png "${ICON_SOURCE}" --out "${ICON_MASTER}" >/dev/null
sips --padToHeightWidth 1024 1024 --padColor F4F0E8 "${ICON_MASTER}" --out "${ICON_MASTER}" >/dev/null

for size in 16 32 128 256 512; do
    sips -z "${size}" "${size}" "${ICON_MASTER}" --out "${ICONSET_DIR}/icon_${size}x${size}.png" >/dev/null
    retina_size=$((size * 2))
    sips -z "${retina_size}" "${retina_size}" "${ICON_MASTER}" --out "${ICONSET_DIR}/icon_${size}x${size}@2x.png" >/dev/null
done

iconutil -c icns "${ICONSET_DIR}" -o "${RESOURCES_DIR}/AppIcon.icns"

cat > "${CONTENTS_DIR}/Info.plist" <<'PLIST'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>CFBundleDevelopmentRegion</key>
    <string>en</string>
    <key>CFBundleExecutable</key>
    <string>maeda_cal2</string>
    <key>CFBundleIconFile</key>
    <string>AppIcon</string>
    <key>CFBundleIdentifier</key>
    <string>com.fra.maeda-cal2</string>
    <key>CFBundleInfoDictionaryVersion</key>
    <string>6.0</string>
    <key>CFBundleName</key>
    <string>Maeda Calendar 2</string>
    <key>CFBundlePackageType</key>
    <string>APPL</string>
    <key>CFBundleShortVersionString</key>
    <string>1.0</string>
    <key>CFBundleVersion</key>
    <string>1</string>
    <key>LSMinimumSystemVersion</key>
    <string>12.0</string>
    <key>NSHighResolutionCapable</key>
    <true/>
</dict>
</plist>
PLIST

if command -v codesign >/dev/null 2>&1; then
    codesign --force --deep --sign - "${APP_BUNDLE}" >/dev/null
fi

touch "${APP_BUNDLE}"
echo "Created ${APP_BUNDLE}"

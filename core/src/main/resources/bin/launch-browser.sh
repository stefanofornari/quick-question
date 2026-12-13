#!/usr/bin/env bash
#
# Launches the system default web browser in full-screen kiosk mode on the
# VNC shared display and navigates to the given URL.
#
set -euo pipefail

usage() {
    cat <<'EOF'
Usage: launch-browser.sh <url> [--display <display>] [--pid-file <pid-file>] [--profile-dir <profile-dir>] [--browser-bin <browser-bin>] [--geometry <WxH>] [--dry-run]

Launches the system default web browser in full-screen kiosk mode on the
VNC shared display and navigates to the given URL.
EOF
    exit "${1:-0}"
}

if [[ "${1:-}" == "--help" || "${1:-}" == "-h" ]]; then
    usage 0
fi

DISPLAY_ARG=":5"
PID_FILE=""
PROFILE_DIR=""
BROWSER_BIN=""
GEOMETRY=""
DRY_RUN=false
URL=""
SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" &> /dev/null && pwd)

while [[ $# -gt 0 ]]; do
    case "$1" in
        --display)
            if [[ -z "${2:-}" ]]; then
                echo "quickquestion: --display requires a value" >&2
                usage 1
            fi
            DISPLAY_ARG="$2"
            shift 2
            ;;
        --pid-file)
            if [[ -z "${2:-}" ]]; then
                echo "quickquestion: --pid-file requires a value" >&2
                usage 1
            fi
            PID_FILE="$2"
            shift 2
            ;;
        --profile-dir)
            if [[ -z "${2:-}" ]]; then
                echo "quickquestion: --profile-dir requires a value" >&2
                usage 1
            fi
            PROFILE_DIR="$2"
            shift 2
            ;;
        --browser-bin)
            if [[ -z "${2:-}" ]]; then
                echo "quickquestion: --browser-bin requires a value" >&2
                usage 1
            fi
            BROWSER_BIN="$2"
            shift 2
            ;;
        --dry-run)
            DRY_RUN=true
            shift
            ;;
        --geometry)
            if [[ -z "${2:-}" ]]; then
                echo "quickquestion: --geometry requires a value" >&2
                usage 1
            fi
            GEOMETRY="$2"
            shift 2
            ;;
        -*)
            echo "quickquestion: unknown option $1" >&2
            usage 1
            ;;
        *)
            if [[ -z "$URL" ]]; then
                URL="$1"
            else
                echo "quickquestion: unexpected argument $1" >&2
                usage 1
            fi
            shift
            ;;
    esac
done

if [[ -z "$URL" ]]; then
    echo "quickquestion: url required" >&2
    usage 1
fi

if [[ -z "$PID_FILE" ]]; then
    echo "quickquestion: --pid-file is required" >&2
    usage 1
fi

if [[ -z "$PROFILE_DIR" ]]; then
    echo "quickquestion: --profile-dir is required" >&2
    usage 1
fi

WIDTH=""
HEIGHT=""
if [[ -n "$GEOMETRY" ]]; then
    if [[ ! "$GEOMETRY" =~ ^[0-9]+x[0-9]+$ ]]; then
        echo "quickquestion: invalid --geometry '$GEOMETRY' (expected WxH, e.g. 600x800)" >&2
        usage 1
    fi
    WIDTH="${GEOMETRY%x*}"
    HEIGHT="${GEOMETRY#*x}"
fi

DEFAULT_DESKTOP=""
if [[ -n "$BROWSER_BIN" ]]; then
    EXEC_CMD="$BROWSER_BIN"
else
    DEFAULT_DESKTOP=$(xdg-settings get default-web-browser 2>/dev/null || xdg-mime query default x-scheme-handler/https 2>/dev/null || true)

    if [[ -z "$DEFAULT_DESKTOP" ]]; then
        echo "quickquestion: could not detect default web browser" >&2
        exit 1
    fi

    DESKTOP_PATH=""
    XDG_DATA_DIRS="${XDG_DATA_HOME:-$HOME/.local/share}:${XDG_DATA_DIRS:-/usr/local/share:/usr/share}"
    IFS=':' read -ra DIRS <<< "$XDG_DATA_DIRS"
    for dir in "${DIRS[@]}"; do
        if [[ -f "$dir/applications/$DEFAULT_DESKTOP" ]]; then
            DESKTOP_PATH="$dir/applications/$DEFAULT_DESKTOP"
            break
        fi
    done

    EXEC_CMD=""
    if [[ -n "$DESKTOP_PATH" && -f "$DESKTOP_PATH" ]]; then
        EXEC_CMD=$(grep -m1 '^Exec=' "$DESKTOP_PATH" 2>/dev/null | cut -d'=' -f2- | awk '{print $1}')
    fi

    if [[ -z "$EXEC_CMD" ]]; then
        if [[ "$DEFAULT_DESKTOP" =~ [Ff]irefox ]]; then
            EXEC_CMD="firefox"
        elif [[ "$DEFAULT_DESKTOP" =~ [Cc]hrome ]]; then
            EXEC_CMD="google-chrome"
        elif [[ "$DEFAULT_DESKTOP" =~ [Cc]hromium ]]; then
            EXEC_CMD="chromium"
        fi
    fi

    if [[ -z "$EXEC_CMD" ]]; then
        echo "quickquestion: could not extract executable from '$DEFAULT_DESKTOP'" >&2
        exit 1
    fi
fi

mkdir -p "$PROFILE_DIR"
CMD=("$EXEC_CMD")
PROFILE_NAME=$(basename "${DEFAULT_DESKTOP:-browser}" .desktop | tr '[:upper:]' '[:lower:]')
PROFILE_DIR="$PROFILE_DIR/$PROFILE_NAME-profile"
mkdir -p "$PROFILE_DIR"

# 1. Base browser flags (isolating instance and profile)
case "${DEFAULT_DESKTOP_LOWER:-${PROFILE_NAME}}" in
    *chrome*|*chromium*|*brave*|*edge*|*vivaldi*)
        CMD+=(
            "--new-window"
            "--kiosk"
            "--no-first-run"
            "--user-data-dir=$PROFILE_DIR"
            "--ozone-platform=x11"
            "--display=$DISPLAY_ARG"
        )
        ;;
    *firefox*|*zen*|*waterfox*)
        CMD+=(
            "--no-remote"
            "--new-instance"
            "--kiosk"
            "--profile" "$PROFILE_DIR"
            "--display=$DISPLAY_ARG"
        )
        ;;
    *)
        CMD+=("--kiosk")
        ;;
esac

# 2. Window geometry flags
if [[ -n "$GEOMETRY" ]]; then
    case "${DEFAULT_DESKTOP_LOWER:-${PROFILE_NAME}}" in
        *chrome*|*chromium*|*brave*|*edge*|*vivaldi*)
            CMD+=("--window-position=0,0" "--window-size=$((WIDTH+1)),$((HEIGHT+1))")
            ;;
        *firefox*|*zen*|*waterfox*)
            CMD+=("--width" "$WIDTH" "--height" "$HEIGHT")
            ;;
    esac
fi

# 3. Add URL at the very end
CMD+=("$URL")

#
# Gives accented letters and common symbols a key in the VNC keymap. Xvnc
# otherwise adds them on first use, too late for the browser, which drops them.
# Unused keys and multimedia keys are reused.
#
map_extra_keys() {
    local keys=(
        "agrave Agrave" "egrave Egrave" "eacute Eacute" "igrave Igrave" "ograve Ograve" "ugrave Ugrave"
        "aacute Aacute" "iacute Iacute" "oacute Oacute" "uacute Uacute" "ccedilla Ccedilla" "ntilde Ntilde"
        "adiaeresis Adiaeresis" "odiaeresis Odiaeresis" "udiaeresis Udiaeresis" "ssharp" "EuroSign" "sterling"
        "acircumflex Acircumflex" "ecircumflex Ecircumflex" "icircumflex Icircumflex" "ocircumflex Ocircumflex"
        "ucircumflex Ucircumflex" "ediaeresis Ediaeresis" "idiaeresis Idiaeresis" "atilde Atilde" "otilde Otilde"
        "aring Aring" "ae AE" "oslash Oslash" "section" "degree"
    )
    local free i
    free=($(xmodmap -pke | awk '$1 == "keycode" { for (i = 4; i <= NF; i++) if ($i !~ /^(XF86|NoSymbol)/) next; print $2 }'))
    for ((i = 0; i < ${#keys[@]} && i < ${#free[@]}; i++)); do
        echo "keycode ${free[$i]} = ${keys[$i]}"
    done | xmodmap -
}

#
# Launching VNC server, saving its PID and waiting to be ready
#
VNC_BIN="${SCRIPT_DIR}/../tigervnc-1.16.2.x86_64/usr/bin/Xvnc"
if [[ ! -x "$VNC_BIN" ]]; then
    VNC_BIN="Xvnc"
fi

if [ "$DRY_RUN" != true ]; then
    mkdir -p "$(dirname "$PID_FILE")"
    "$VNC_BIN" "${DISPLAY_ARG}" -geometry "${GEOMETRY:-1280x800}" -depth 24 -SecurityTypes None -ac &
    echo $! > "$PID_FILE"

    TIMEOUT=100
    ELAPSED=0
    while ! DISPLAY="${DISPLAY_ARG}" xset q &>/dev/null; do
        sleep 0.1
        ELAPSED=$((ELAPSED + 1))
        if [ "$ELAPSED" -ge "$TIMEOUT" ]; then
            echo "quickquestion: timed out waiting for VNC display ${DISPLAY_ARG}" >&2
            exit 1
        fi
    done

    export DISPLAY="$DISPLAY_ARG"
    unset WAYLAND_DISPLAY
    map_extra_keys || echo "quickquestion: could not extend the VNC keymap" >&2
fi

#
# Finally, launching the browser
#
if [ "$DRY_RUN" = true ]; then
    echo "[DRY-RUN] Command to execute:"
    printf '%q ' "${CMD[@]}"
    echo ""
else
    "${CMD[@]}" >/dev/null 2>&1 &
    disown
fi
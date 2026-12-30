#!/usr/bin/env bash
# Installs the built APK in a running emulator, plays a test clip through it and
# captures what the screen shows. Run by .github/workflows/emulator.yml.
set -euo pipefail

ADB="${ANDROID_HOME}/platform-tools/adb"
PKG=com.mero.player
export ADB

mkdir -p shots
"$ADB" wait-for-device
"$ADB" shell settings put global window_animation_scale 0
"$ADB" shell settings put global transition_animation_scale 0
"$ADB" shell settings put global animator_duration_scale 0
# A slow emulator raises "isn't responding" boxes over the app, and every tap
# after that lands on the box instead of the screen. Keep them off the display.
"$ADB" shell settings put global hide_error_dialogs 1

APK=$(ls android/app/build/outputs/apk/release/*.apk | head -1)
echo "installing $APK"
"$ADB" install -r -g "$APK"
"$ADB" shell appops set --uid "$PKG" MANAGE_EXTERNAL_STORAGE allow
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true

# A clip with a title card, so the screenshot shows a real picture and a name.
ffmpeg -y -f lavfi -i "testsrc2=size=1280x720:rate=30:duration=40" \
    -f lavfi -i "sine=frequency=440:duration=40" \
    -vf "drawtext=text='Mero Player test clip':fontsize=72:fontcolor=white:box=1:boxcolor=black@0.5:x=(w-tw)/2:y=(h-th)/2" \
    -c:v libx264 -pix_fmt yuv420p -preset veryfast -c:a aac -shortest testclip.mp4
"$ADB" shell mkdir -p /sdcard/Movies
"$ADB" push testclip.mp4 /sdcard/Movies/MeroPlayerTestClip.mp4
"$ADB" shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE \
    -d file:///sdcard/Movies/MeroPlayerTestClip.mp4 > /dev/null || true

# 0. The launcher as it draws the icon: the home screen, then the app drawer
#    where the icon sits at its full launcher size.
"$ADB" shell input keyevent KEYCODE_HOME
sleep 3
"$ADB" exec-out screencap -p > shots/00-home.png
"$ADB" shell input swipe 540 1900 540 500 400
sleep 3
"$ADB" exec-out screencap -p > shots/00-drawer.png
"$ADB" shell input keyevent KEYCODE_HOME
sleep 2

# 1. The library screen as it opens.
"$ADB" shell am start -n "$PKG/dev.wplayer.app.MainActivity"
sleep 8
"$ADB" exec-out screencap -p > shots/01-library.png

# 2. The player, opened straight on the clip. Android shows its own
#    "Viewing full screen" tip the first time an app goes full screen; tap it
#    away so the pictures show the app and not the system's.
"$ADB" shell am start -a android.intent.action.VIEW \
    -d "file:///sdcard/Movies/MeroPlayerTestClip.mp4" -t video/mp4 \
    -n "$PKG/dev.wplayer.app.ui.player.OpenWithPlayer"
sleep 15
python3 scripts/tap_text.py "Got it" || true
sleep 3
"$ADB" exec-out screencap -p > shots/02-player.png
# Show the transport controls by tapping the picture once.
"$ADB" shell input tap 360 800
sleep 2
"$ADB" exec-out screencap -p > shots/03-player-controls.png

# 3. About, with the player closed first so its picture-in-picture window does
#    not sit on top of the list.
"$ADB" shell am force-stop "$PKG"
sleep 2
"$ADB" shell am start -n "$PKG/dev.wplayer.app.MainActivity"
sleep 5
python3 scripts/tap_text.py "Settings" "الإعدادات" || true
sleep 3
"$ADB" exec-out screencap -p > shots/04-settings.png
python3 scripts/tap_text.py "About" "حول التطبيق" --scroll=6 || true
sleep 3
"$ADB" exec-out screencap -p > shots/05-about.png

# 4. The accent colour row, scrolled to in Appearance.
python3 scripts/tap_text.py "Appearance" "المظهر" || true
sleep 3
python3 scripts/tap_text.py "Accent colour" "لون التمييز" --scroll=4 || true
"$ADB" exec-out screencap -p > shots/06-accent.png

# 5. The app in Arabic, which is the other language it ships.
"$ADB" shell cmd locale set-app-locales "$PKG" --locales ar || true
sleep 4
"$ADB" shell am force-stop "$PKG"
"$ADB" shell am start -n "$PKG/dev.wplayer.app.MainActivity"
sleep 6
"$ADB" exec-out screencap -p > shots/07-arabic.png
"$ADB" shell cmd locale set-app-locales "$PKG" --locales "" || true

# 6. A real notification from the app itself: Settings -> Subtitles ->
#    Download model starts the model-download worker, whose foreground
#    notification carries the app's own status-bar glyph. The walk is retried
#    until the notification is actually there, so a slow frame cannot leave a
#    screenshot of an empty status bar.
notified() {
    "$ADB" shell dumpsys notification --noredact 2>/dev/null | grep -q "pkg=com.mero.player"
}
for attempt in 1 2 3; do
    "$ADB" shell am force-stop "$PKG"
    sleep 2
    "$ADB" shell am start -n "$PKG/dev.wplayer.app.MainActivity"
    sleep 8
    python3 scripts/tap_text.py "Settings" "الإعدادات" || true
    sleep 4
    python3 scripts/tap_text.py "Subtitles" "الترجمة" --scroll=4 || true
    sleep 4
    "$ADB" exec-out screencap -p > shots/08-subtitles-settings.png
    python3 scripts/tap_text.py "Download model" "تنزيل النموذج" --scroll=6 || true
    sleep 10
    if notified; then
        echo "the app's notification is up (attempt $attempt)"
        break
    fi
    echo "no notification yet (attempt $attempt), clearing any dialog and retrying"
    python3 scripts/tap_text.py "Wait" || true
    sleep 3
done
"$ADB" exec-out screencap -p > shots/09-statusbar.png
"$ADB" shell cmd statusbar expand-notifications || true
sleep 3
"$ADB" exec-out screencap -p > shots/10-notification.png
"$ADB" shell cmd statusbar collapse || true
"$ADB" shell dumpsys notification --noredact 2>/dev/null | grep -iE "pkg=com.mero.player|android.title|smallIcon|icon=" | head -40 > shots/11-notification-dump.txt || true

ls -la shots

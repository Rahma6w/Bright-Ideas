#!/usr/bin/env sh
# Run once, from this folder, after installing Flutter. It creates the android/ and ios/ folders
# (the Dart code in lib/ is already here) and allows plain http to the local API during development.
set -e
flutter create --project-name bright_ideas_mobile --org com.brightideas --platforms android,ios .

MANIFEST=android/app/src/main/AndroidManifest.xml
if ! grep -q usesCleartextTraffic "$MANIFEST"; then
  sed -i.bak 's/<application/<application android:usesCleartextTraffic="true"/' "$MANIFEST" && rm -f "$MANIFEST.bak"
  echo "Android: http allowed for development (remove usesCleartextTraffic before publishing, use https)."
fi
# The app needs the network on Android release builds too.
grep -q 'android.permission.INTERNET' "$MANIFEST" || \
  sed -i.bak 's#<application#<uses-permission android:name="android.permission.INTERNET"/>\n    <application#' "$MANIFEST" && rm -f "$MANIFEST.bak"

if [ -x /usr/libexec/PlistBuddy ] && [ -f ios/Runner/Info.plist ]; then
  /usr/libexec/PlistBuddy -c "Add :NSAppTransportSecurity dict" ios/Runner/Info.plist 2>/dev/null || true
  /usr/libexec/PlistBuddy -c "Add :NSAppTransportSecurity:NSAllowsLocalNetworking bool true" ios/Runner/Info.plist 2>/dev/null || true
  echo "iOS: local network http allowed for development."
fi
flutter pub get
echo "Done. Start the backend, then: flutter run"

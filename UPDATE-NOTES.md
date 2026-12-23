# Version 0.15 update: make the widget your own

## What's new

- **Widget look screen** with a live preview: text size, transparency, background,
  font, text color and accent color.
  - One widget: press and hold it, then tap the pencil.
  - All widgets: Settings > Appearance > Change widget look.
- **More on a small widget.** Every size now shows as many lines as fit. With smaller
  text, even the small one can show the countdown, sunset time and next feast.
- Widgets keep the color theme they had until someone picks a new background.

---

## 1. Put it in (Termux)

Download `calendar-widgets-look.patch` to your phone's Download folder first, then:

```
cd ~/sabbath-feast-calendar
git checkout main
git pull
git am /storage/emulated/0/Download/calendar-widgets-look.patch
git push
gh run watch
```

Wait for the green check (5 to 10 minutes).

If `git am` stops with an error, run this and send Claude the message:

```
git am --abort
```

## 2. Try it on your own phone first

```
rm -rf /storage/emulated/0/Download/sabbath-apk
gh run download --name sabbath-feast-apk -D /storage/emulated/0/Download/sabbath-apk
```

Install the APK from the `sabbath-apk` folder. It goes over the app you have.
If the phone says it can't install, don't uninstall. Skip to step 3 and put the
bundle in **Internal testing** first, which reaches only you.

Check: open the app, change the look from Settings, press and hold a widget for the
pencil, then close and reopen the app.

## 3. Release it to your testers

```
rm -rf /storage/emulated/0/Download/sabbath-aab
gh run download --name sabbath-feast-aab -D /storage/emulated/0/Download/sabbath-aab
```

Play Console > Sabbath & Feast Days > Test and release > Testing > Closed testing >
Create new release > upload the .aab from the `sabbath-aab` folder.

Release notes (copy this):

```
New: make the home-screen widget your own. Change its text size, background, transparency, font and colors. Find it in Settings under Appearance, or press and hold a widget and tap the pencil. Small widgets now show more, too.
```

Tap Next, then Save and publish.

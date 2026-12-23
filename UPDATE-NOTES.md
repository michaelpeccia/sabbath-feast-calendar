# Version 0.16 update: widget look screen, and a fix for cut-off headings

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

Download `calendar-widget-fix-v2.patch` to your phone's Download folder first, then:

```
cd ~/sabbath-feast-calendar
git checkout main
git pull
git am /storage/emulated/0/Download/calendar-widget-fix-v2.patch
git push
gh run watch
```

Wait for the green check (5 to 10 minutes).

If `git am` stops with an error, run this and send Claude the message:

```
git am --abort
```

## 2. Get the App Bundle

```
rm -rf /storage/emulated/0/Download/sabbath-aab
gh run download --name sabbath-feast-aab -D /storage/emulated/0/Download/sabbath-aab
```

## 3. Internal testing first (reaches only you)

1. Play Console > Test and release > Testing > Internal testing > Create new release
2. Upload the .aab from the `sabbath-aab` folder **once**. If you ever need the same
   build again, use Add from library instead of uploading it twice.
3. Next, then Save and publish.
4. On your phone, update the app from the **Play Store**. Don't install the APK that
   Play Console lets you download; Google blocks copies that didn't come from the store.

## 4. Then your testers

On the Internal testing release: **Promote release** > **Closed testing** > Next >
Save and publish.

Release notes (copy this):

```
New: make the home-screen widget your own. Change its text size, background, transparency, font and colors. Find it in Settings under Appearance, or press and hold a widget and tap the pencil. Small widgets now show more, too.
```

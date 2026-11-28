# Version 0.13 update: Yahusha added to the Son's name

## What's new

**Name of the Son** (Settings > Names) now offers:
Yahshua, Yahushua, Yahusha, Yeshua, Jesus.

Picking Yahusha puts that name everywhere the app uses the Son's name, including in the
Scripture text. Nothing else changed. Anyone already using another name keeps it.

The Play Store full description now lists Yahusha too (store/full-description.txt).
Paste it into Play Console > Main store listing if you want
the listing to match.

---

## 1. Get the update into Termux

This update was pushed straight to GitHub, so there is no zip this time. Pull it:

```
cd ~/sabbath-feast-calendar
git pull
gh run watch
```

Wait for the green check (5 to 10 minutes).

If `git pull` complains about local changes, run this first, then pull again:

```
git stash
```

## 2. Get the App Bundle for Play Console

```
rm -r /storage/emulated/0/Download/sabbath-aab
gh run download --name sabbath-feast-aab -D /storage/emulated/0/Download/sabbath-aab
```

## 3. Release it to your testers

Play Console > Sabbath & Feast Days > Test and release > Testing > Closed testing >
Create new release > upload the .aab from the `sabbath-aab` folder.

Release notes (copy this):

```
New: Yahusha is now one of the choices for the Son's name. Find it in Settings under Names.
```

Tap Next, then Save and publish.

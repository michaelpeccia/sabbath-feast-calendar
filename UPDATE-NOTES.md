# Version 0.11 update: equinox setting and two new Enoch year starts

## What's new

**1. Spring equinox by** (Feasts tab > Calendar, for every calendar except Rabbinic and Zadok)
- Astronomical (about March 20): when the sun crosses the equator. This is the old behavior and still the default.
- Equal day and night, Enoch's 9 and 9 parts (about March 17): the first day with 12 hours from sunrise to sunset.
  For the sighted moon it is measured where the crescent is sighted (Jerusalem or My location).
  For everything else it is measured at your location.
The year note now says which equinox date was used, for example "Spring equinox used: equal day and night, Wed, Mar 17."

**2. Enoch year starts on: The Wednesday before equal day and night (9 and 9 parts)**
This is Daveed's calendar as best we can tell from his dates (he has not confirmed 2028 yet).
Day 1 is the Wednesday before the first day with 12 hours of daylight. Most years are 364 days;
some run 371 so the year stays in season. Matches his 2026 (March 11) and 2027 (March 10, every feast).
Coming up: 2028 Wednesday, March 15; 2029 March 14; 2030 March 13.

**3. Enoch year starts on: A date I set (my own Day 1)**
Enter the Day 1 your teacher gives and tap Save Day 1. Feasts count from it. Years without a date
are estimated 364 days on and marked expected.

## Michael's own settings

Feasts tab > Which calendar: Sighted moon > Spring equinox by: Equal day and night >
Crescent sighted from: My location.
From 2025 to 2040 only 2030 changes: Passover moves from April 17 to March 19, 2030.

---

## 1. Put the new files in place (Termux)

Clear old downloads first:

```
rm /storage/emulated/0/Download/sabbath-feast-calendar*.zip
```

Download the new `sabbath-feast-calendar.zip`, then:

```
cd ~
cp /storage/emulated/0/Download/sabbath-feast-calendar.zip ~
unzip -o sabbath-feast-calendar.zip
cd sabbath-feast-calendar
git add .
git commit -m "v0.11: equinox setting, Enoch Wednesday-before-equal-day and custom Day 1"
git push
gh run watch
```

Wait for the green check (5 to 10 minutes).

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
New: choose how the spring equinox is found, astronomical (about March 20) or equal day and night by Enoch's 9 and 9 parts (about March 17). Enoch calendar users can start the year on the Wednesday before equal day and night, or set their own Day 1. Find both on the Feasts tab under Calendar.
```

Tap Next, then Save and publish.

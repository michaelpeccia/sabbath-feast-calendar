# Version 0.12 update: choose when a day begins

## What's new

**A day begins and ends at** (Feasts tab > Calendar, right under "Which calendar")
- Sunset to sunset (evening to evening). The old behavior and still the default.
- Sunrise to sunrise (morning to morning).
- Sunrise to sunset (daylight hours only).

It changes the hours, not the dates. It works with every calendar and sets the times for:
the Sabbath countdown, the weekly Sabbath times, every feast, the month starts,
reminders, and the home-screen widget. The crescent watch still says "at sunset,"
since the moon is looked for at sunset either way.

Example, Tulsa, Sabbath of Nov 21, 2026:
- Sunset to sunset: Fri 5:13 PM to Sat 5:12 PM
- Sunrise to sunrise: Sat 7:06 AM to Sun 7:07 AM
- Sunrise to sunset: Sat 7:06 AM to Sat 5:12 PM

The reminder lead times now read "before it begins" instead of "before sunset."

## Daveed's Enoch calendar

He confirmed Wednesday, March 8, 2028 as his First Day. That is a straight 364-day count from
his 2026 (March 11) and 2027 (March 10), NOT "the Wednesday before equal day and night"
(that option gives March 15, 2028). He should use "A date I set (my own Day 1)" and enter
March 10, 2027. The app then shows March 8, 2028, March 7, 2029, March 6, 2030 as expected.
When he sends his 7-year list, enter each year so the leap week lands where he puts it.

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
git commit -m "v0.12: choose when a day begins (sunset, sunrise, or daylight)"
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
New: choose when your day begins. Sunset to sunset, sunrise to sunrise, or sunrise to sunset (daylight only). It sets the hours for the Sabbath, every feast, reminders and the widget. Find it on the Feasts tab under Calendar.
```

Tap Next, then Save and publish.

# Privacy

Last updated 29 December 2026.

Recognition happens on the phone. No recording, no detection and no location is ever sent
anywhere by this app.

The app does reach the network in three places, all of them listed below, and none of them
carry what you heard or where you were. The rest of this page is the evidence, because a
privacy policy that cannot be checked is just a promise.

## What is recorded, and what happens to it

The microphone is open while the app is listening. Audio goes into a buffer, the BirdNET
model runs on it in `SoundClassifier.kt`, and the buffer is overwritten by the next three
seconds. Nothing is uploaded, because there is no code that could upload it.

Audio is written to disk only if you turn on **Save recordings** in Settings, which is off
by default. Those files go to the app's own folder on external storage, not into your music.
A morning outdoors can write hundreds of megabytes — the recognizer runs every 800ms and every
detection above the threshold writes a file — and a music library is the wrong place for that:
every player, scanner and backup would find them and offer them as songs.

Being the app's own folder has a consequence worth stating plainly: **uninstalling takes the
recordings with it**, and the "keep recordings for one session only" setting deletes them too.
Copy anything you want to keep somewhere else first.

## Location

Only if you grant it. It is used to ask the second, much smaller model whether a given bird
can plausibly be where you are in the week you are in, which is what stops the app offering
you a species from another continent.

- Live updates come from the GPS receiver directly (`LocationManager.GPS_PROVIDER` in
  `LocationHelper.java`). There is no fused-location provider and the app never asks for a
  network fix, so asking for your position does not tell anyone that you asked. A recent
  position the phone already remembers, from any of its providers, is used meanwhile while it
  is fresh.
- The coordinates are stored with each detection in the app's own database, so a saved
  observation says where it was made. That database is in the app's private storage.
- You can set the place chip on the listening screen to **Any bird**, which ignores the place,
  or type a location in Settings and never grant the permission at all.
- The app asks for the microphone and then, separately, for the location, each with its reason
  shown first. Saying no to the location is fine; the chip then reads **Place not known**.
- A position is kept in memory for up to half an hour, so a phone standing still does not forget
  where it is. It is not written anywhere except to a hearing's row in the log.
- A hearing sent from the Heard screen carries the coordinates **only if you switch on
  "Include the place when sharing"** in Settings. It is off by default. The log you send from
  Settings, and a backup, do include each hearing's coordinates, because they are part of the log.

## Network

The BirdNET models are part of the app (earlier versions downloaded them on first
run), so nothing is downloaded to make it work, and it identifies birds with no network
at all, airplane mode included. Each time it starts, it checks both models against a SHA-256
built into it and will not use one that does not match.

1. **Bird photographs, when shown.** Images are fetched straight from Cornell's image
   server (`cdn.download.ams.birds.cornell.edu`) as a single jpeg, and kept in the app's
   cache so a species is fetched once. On the listening screen this is off by default
   (**Photo while listening** in Settings). In the observation and species lists, tapping an entry
   loads its photograph. Cornell's server therefore learns your IP address and which
   species you looked at. There is no web page involved — no scripts, no cookies — and no
   account or identifier is sent by the app (`BirdPhoto.kt`).
2. **eBird and Wikipedia, only if you tap them.** The eBird and Wikipedia buttons on a bird's photograph
   open its `ebird.org` page, and its Wikipedia page in the language the bird names are
   set to, in your own browser. The app itself fetches neither.
3. **The donation page, only if you press it.** "Feed the llamas" in About opens a donation
   page (`square.link`) in your own browser. The app sends nothing there; if you give, the
   payment is handled on that page by Square, not by this app.

There is no analytics, no crash reporting and no update check. The HTTP library the app
carried but never called has been removed.

## Backups by the phone

Android's own backup (to your Google account or by `adb backup`) is switched off for this
app (`allowBackup="false"`), so your log, with the place of each hearing, is not copied
anywhere by the system. Use Settings > Backup if you want a copy, and keep it where you choose.
The backup holds the log, the recordings its lines name, and the settings (including a place you
typed in, if you did).

## Photographs

The photograph is fetched from the Macaulay Library's image host when you open a species.

Every photograph belongs to its photographer and is published by the Macaulay Library of the
Cornell Lab of Ornithology. The app shows it so that you can tell the bird, keeps it in its
cache, and grants no other use of it. A credit line naming the Library is printed under every photograph.

## What is stored, and where

| | |
|---|---|
| `databases/BirdDatabase.db` | Your detections: time, species, probability, and coordinates if you granted location. App-private. |
| Shared preferences | Your settings. App-private. |
| `files/Recordings/*.wav` | Recordings, only if you turned that on, in the app's own folder on the shared storage (`Android/data/com.wanderwildwood.tancho/files/Recordings`): other apps cannot read it on Android 11 and later, a computer connected over USB can, and it is removed on uninstall and by the one-session setting. |

App-private means other apps cannot read it and it goes away when you uninstall. The
database can be exported, backed up, restored or deleted from inside the app, under Settings.

## Permissions

| Permission | Why |
|---|---|
| `RECORD_AUDIO` | To hear birds. This is the app. |
| `INTERNET` | Bird photographs, above. Nothing else. |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | The location model. Optional. |
| `BLUETOOTH_CONNECT` | To record from a Bluetooth microphone if you select one. |
| `MODIFY_AUDIO_SETTINGS` | To choose the audio input the recognizer reads. |

<!-- shared-about privacy section -->
## Who we are

Birding is made by wander wildwood, an independent developer: one person, not a company. wander wildwood is the data controller for anything the app itself handles, and that is very little. What you put in Birding stays on your phone. The only thing that goes out is the request described above: a request to the Cornell Lab of Ornithology's image server for a bird's photograph, which names that species. It carries nothing you heard, recorded or wrote, and not where you were. The developer receives nothing, so the developer holds no data about you.

## How to contact us

Write to email@wanderthe.dev about your data, this policy or anything else. The same address is in the app, under About.

## Your rights

If you are in the EU, the EEA or the UK, the GDPR gives you the right to:

- see the personal data held about you (access)
- have it corrected (rectification) or deleted (erasure)
- limit how it is used (restriction)
- object to its use (objection)
- get a copy to take elsewhere (portability)
- withdraw your consent at any time, where something rests on it
- complain to a data protection supervisory authority, for example the one where you live

Similar laws elsewhere, such as the CCPA in California, give you the right to know, delete and correct, and to opt out of the sale or sharing of your data. Nothing from Birding is sold or shared.

Since Birding keeps what it stores only on your phone, you can exercise most of these rights yourself: export, back up, restore or delete the log under Settings, clear the app's data in Android's settings, or uninstall the app, which deletes all of it. For anything you cannot do yourself, write to the address above.

Birding connects to the Cornell Lab of Ornithology, for photographs. It is separate from this app and from its developer, and what it receives is covered by its own privacy policy; ask it about what it holds.
<!-- /shared-about privacy section -->

<!-- shared-about legal section -->
## Legal basis (EU / EEA and UK)

The app gives the developer no personal data, so the developer needs no legal basis for it under the GDPR. What the app does on this phone, it does for you and for your own use. When it contacts a service or a server, it does so to provide a feature you use (Article 6(1)(b) GDPR).

## How long data is kept

What the app keeps on this phone stays until you delete it, clear the app's data in Android's settings or uninstall the app. Anything saved, shared or synced outside the app stays there until it is removed there. How long a service or a server keeps a request is set by whoever runs it.

## Dark mode

When Home, the author's launcher, is on the phone, the app follows its dark mode switch. It asks Home only whether dark mode is on, and the answer stays on the phone.
<!-- /shared-about legal section -->

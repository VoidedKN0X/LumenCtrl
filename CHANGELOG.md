# Changelog

What changed in each LumenCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/LumenCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.13.9 (2026-12-31)

Checked before this release was published, with made-up photos and films, with builds shrunk like the released one that had no network permission, and without a crash. **On a Samsung Galaxy S9:** updated from 0.13.8 with the app lock on, where the right PIN opened the app and a photo was still in the library; the app lock turned off and on again, with a restart after each; and a photo saved with a watermark, which stood in the saved picture. Made-up films of 1920 x 1080 exported there: wide, upright, turned in the camera, with AAC, PCM and Vorbis sound, one with only added music, and a reel of two clips with different sound. Each kept its size, had no line at its edges, and its sound came within 0.010 seconds of its moment. The phone's encoders were OMX.Exynos.AVC.Encoder for the picture and c2.android.aac.encoder for the sound. To force the moment at which an export with added music never ended, both versions were given half a second of rest there: 0.13.8 still stood at "Exporting video" after more than two minutes, and this version was done in 8 seconds, with the music in the film. With a copy that didn't find that sound encoder, and one where it refused, the phone's other choice was taken, and added music and PCM sound were in the film at the right moments. **On an Android emulator:** films of 1920 x 1080, wide and upright, and one that was turned in the camera, exported with 0.13.8 and with this version: they kept their size, and the black line of 0.13.8 was gone. Films with Vorbis, PCM and Opus sound, and a reel of three clips with different sound: the sound was in the exported film, at the right moments. Music added to a film: 0.043 to 0.046 seconds late in 0.13.8, 0.010 now. A film with AC3 sound was exported without its sound, because the emulator can't read that kind; LumenCtrl said so. A word typed in the library's search on its side with the keyboard open, in English and in German with the largest text, where it could be read; before, the keyboard covered it. A watermark typed in the export panel, in English and in German with the largest text, upright and on its side, where it could be read above the keyboard; and three switches of the settings changed, and still so after a restart. The encoders there were c2.android.avc.encoder and c2.android.aac.encoder. The two copies with another sound encoder did the same there. With a copy that took nothing from the sound encoder, the film was saved without the sound and LumenCtrl said so. **Not tried:** films with 10-bit colours, and a phone whose other sound encoder is of another make.

### Fixed
- **An exported film keeps its exact size and has no black line at its sides.** A film of 1920 x 1080 became 1920 x 1072, with a thin black line at the left and the right.
- **A film with sound that can't stand in an MP4 as it is, such as Vorbis or PCM, can be exported.** Before, the export failed with "Failed to add the track to the muxer". The sound is encoded again now. The same goes for a reel of clips with different kinds of sound.
- **Music you add starts with the picture.** In the exported film it came slightly late (0.04 seconds).
- **An export with added music no longer waits for its sound for good.** Now and then it stayed at "Exporting video" for good: the phone was done with the sound sooner than LumenCtrl expected, and LumenCtrl went on waiting. If the phone's sound encoder really stops, the film is saved without that sound after 15 seconds, and LumenCtrl says so.
- **With the phone on its side, what you type in the search field stays in sight.** It stood behind the keyboard. The title makes room for it while the keyboard is open.
- When something fails and Android gives no reason, the message names the kind of fault. It ended with nothing behind the colon.
- When some of the sound can't be taken along, LumenCtrl says so, also when you share the film.

## v0.13.8 (2026-12-31)

Checked before this release was published, with made-up pictures, with test copies that can't use the internet, and without a crash of LumenCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one: a picture was imported in 0.13.7 and the app lock was turned on; after the update the PIN opened LumenCtrl and the picture was still there. In Dutch with the largest text, "1080" on the export sheet was cut to "108" in 0.13.7 and is whole now. The app lock was turned off and on again, each with a restart. The library and the settings were looked at with the largest text upright, and on their side with the largest and the normal text. **On an Android emulator:** a settings file that changes nothing, in 0.13.7 and in this version. With copies that measure every page: German and French with the largest text upright, German on its side with the largest and the normal text, with the editor's tools, menus, panels and questions open. On the emulator the picture in the editor stays black; the pages around it were looked at there. **Not tried:** the camera, a video, choosing a subject with AI, and a real finger.

### Fixed
- **With large text, the choices for the long edge of an exported picture are whole.** In Dutch and French the last digit of "1080" was cut off. They wrap to the next line now. So do the formats and the choices for the metadata, which went on past the edge of the sheet.
- With large text, a question uses more of the screen and scrolls as a whole, as it did with the phone on its side.
- **With large text, "Reset" under "Crop" can be tapped.** It had no room beside "Rotate", "Flip" and "Auto". These and the other rows of buttons in the editor wrap to the next line now.
- With large text, the explanation under "Masks" can be scrolled to its end. The settings of a collage scroll too, also with the phone on its side.
- With large text, a choice with a long name, such as "Objekt entfernen" in German, gets a line of its own or a second line instead of being cut off.
- With large text, "Selected" above the chosen photos is one word on one line again, with "Select all" under it. In French it stood in four pieces.
- With large text or the phone on its side, the buttons for the tools in the editor keep their size. A long name, such as "Text und Zeichnen", pushed the others together. In "Info", each value stands under its name.
- With large text, the name of an album gets more lines instead of ending in dots.
- A settings file that only wants to turn off a privacy switch says that your settings are already the same. Before, it asked to replace settings without naming any, and changed nothing.

## v0.13.7 (2026-12-29)

Checked before this release was published, with test builds shrunk like the released ones and made-up photos, edits, albums and presets, without network permission and without a crash. **On a Samsung Galaxy S9:** updating from 0.13.6 with the app lock on, where photos, edits, albums, presets and settings stayed; a wrong PIN; turning the lock off and on again with a restart after each; typing a text for a photo while the phone changed from dark to light and was turned both ways; the settings file, also when Android had ended LumenCtrl behind the file page, and reading it in again; exporting a photo as JPEG, PNG, WebP, HEIC and AVIF; saving a preset, and importing a LUT. **On an Android emulator:** changing between light and dark in the editor, with a question, the export sheet and typed passwords open, on the lock page and while LumenCtrl was in the background; the library file without and with a password, a wrong password, and reading it into an empty LumenCtrl; Android ending LumenCtrl behind the file page, also with the app lock on and the PIN typed only after a minute, and a photo shared to it after that; a video with music, played and exported while the phone changed between light and dark; "Can't be read" and "Forgot PIN?" in German and French at the largest text, upright and on the side; and fingerprint unlock with the emulator's own finger: it asks for the PIN first, a finger nobody saved is refused, and a finger added afterwards asks for the PIN again. **Not tried:** taking a photo, importing from a camera, a full storage, and a real finger.

### Fixed
- **When the phone changes between light and dark, the page you are on stays as it is.** Before, the editor went back to its first tool, and text you were typing was gone.
- With large text, the words of a question can be scrolled. Before, their end was cut off. With the phone on its side the question is also wider. Buttons that don't fit beside each other go under each other, and a button with a long label shows all of it.
- When Android ended the app while its file page was open, the exported settings file or library file stayed empty. Now it is written. A library file with a password can't be, because the password isn't kept: the empty file is deleted and a message says so.
- With large text or the phone on its side, "Export", "Export video" and "Info" can be scrolled to their last button or line.
- When a settings file couldn't be written to its end, the new file is deleted instead of left behind half.

## v0.13.6 (2026-12-26)

Checked before this release was published, with test builds shrunk like the released ones and made-up photos, edits, albums and presets, without network permission and without a crash. **On a Samsung Galaxy S9:** updating from 0.13.5 with the app lock on, where photos, edits, albums and presets stayed; a wrong PIN, after which every key looked as before; turning the lock off and on again with a restart after each, also with Cancel and Back tapped while it was being saved; typing four digits, turning the phone and finishing the PIN, in Dutch and German with large text; damaged settings, which were said and kept, with cautious values meanwhile, the own ones back once the file was whole again, and "Start over"; a damaged lock file, where the PIN still worked; exporting the library into a new file, and into the same file after Android had ended LumenCtrl behind the file page, where nothing was exported and the earlier file stayed as it was; and "Forgot PIN?" while a photo was being imported, after which nothing was left and a new photo was kept after a restart. Every switch in Settings, with a stand-in for the finger, and those of the export sheet and a video's sound changed exactly once with a tap on the text and with one on the switch, and Settings were looked at in both themes with large and the largest text. It opened in 0.32 seconds instead of 0.48 (average of three starts). **On an Android emulator:** the turned PIN page, the fingerprint, which now asks for the PIN first, the first page in Dutch and German, the lock page in French, and the settings with large text and in the light theme. **Only in automatic tests:** a full storage, a lock that can't be turned off or reset because nothing can be saved, both lock files damaged, and what an export says about edits that can't be read. **Not tried:** taking a photo, importing from a camera, playing or exporting a video, and a real fingerprint.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **A damaged file can no longer turn the app lock off.** Android reads such a file as empty, and LumenCtrl then took it for "no PIN was ever set". The lock now has a second copy. If neither can be read, LumenCtrl stays locked and offers the reset with the phone's own screen lock.
- **Turning the app lock off only counts once that's saved.** If it can't be saved, for example on a full phone, the lock stays on with the same PIN and says so.
- **Settings that can't be read are no longer taken for the standard ones.** They have a second copy too. If neither can be read, LumenCtrl says so, keeps the file, and lets you try again or start over. Until then "Hide in screenshots" and "Hide in recent apps" count as on, the app locks as soon as you leave it, and the settings file isn't exported or imported. Without a PIN, LumenCtrl then asks for the phone's own screen lock when it starts, because it can't know whether the lock of older versions was on.
- **"Forgot PIN?" only turns the lock off when everything is really gone.** Work that is still running, such as an import, is stopped first, so nothing appears in the library afterwards. If something can't be deleted, the lock stays on and says so. Before, a file that couldn't be deleted was left behind without a word.
- A library export says how many edits or lists in it can't be read. They are still copied exactly as they are.
- If Android closed LumenCtrl while you chose where to save a library with a password, LumenCtrl now says that nothing was exported.
- **An export that doesn't happen no longer deletes an earlier one.** If you picked an existing file to replace, and the export was refused or couldn't start, LumenCtrl deleted that file. It now only takes away a file that is empty.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- After a wrong PIN, some of the keys you had pressed lost their background.
- **A row with a switch reacts to a tap anywhere on it,** in Settings, when exporting and for the sound of a video. Before, only the switch itself did. Its text also keeps some distance from the switch, and a screen reader finds one switch per row.

## v0.13.5 (2026-12-25)

Checked on a Samsung Galaxy S9 with made-up photos, in a build shrunk like the released one. In 0.13.4, opening and closing a photo whose edit couldn't be read deleted that edit and its AI mask. After the update to 0.13.5 all edits, masks, versions and albums were still there, and opening and closing a photo changed no file. An edit that couldn't be read stayed as it was and was back, masks included, once the file was readable again; after "Start over" it came back as a saved version. Albums and presets that couldn't be read stayed too. Only checked by automatic tests: the list of LUTs, a photo's name and rating, and the library file.

### Fixed
- **An edit that can't be read is no longer taken for "no edits" and deleted.** Up to 0.13.4 it was enough to open such a photo and close it again: the edit was gone, with its AI masks, removals and added music. The original photo was never touched. LumenCtrl now says that the edit can't be read, and lets you try again.
- **"Start over" is your own choice, and nothing is deleted then either.** What can't be read is put aside. If it can be read again later, it comes back by itself: an edit comes back as a saved version.
- The same for saved versions, albums, your presets, the list of LUTs, and a photo's name, rating and albums. Before, the next change wrote over them.
- **Opening and closing a photo without a change writes nothing.**
- A photo whose edit can't be read is no longer exported as if it had no edit.
- **The library file now holds the names of your albums.** They were missing from it: after an import on another phone, photos were no longer in their albums. Make a new library file if you count on that.

## v0.13.4 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with made-up photos and test builds shrunk like the released ones: updating from 0.13.3 with an edited photo, its rating, an album and a preset; and an edit while the library folder couldn't be written. 0.13.3 closed then, this version says so, keeps what was saved, and saved the edit on leaving the editor once the folder could be written again. A refused last step of a save only has automatic tests.

### Fixed
- **A save that can't be put in its place no longer removes the copy that was there.** This is about your edits, versions, ratings, albums, presets, LUTs and AI masks. If the phone's storage refused the last step of a save twice in a row, the good copy was already deleted.
- **LumenCtrl no longer closes when saving an edit, a version, an album or a rating fails,** for example because the storage is full. It says so, and what was saved before is still there.

## v0.13.3 (2026-12-24)

Checked before this release was published, with test builds on a Samsung Galaxy S9: updating from 0.13.2 with the app lock on, a wrong and the right PIN and a second start, in builds shrunk like the released ones. In a debug build: the page for a lost key, that trying the PIN there doesn't count as a wrong try, and the digits with the phone on its side. The way back in with a fingerprint or by resetting the lock is the same code as in the other apps of the series; it was not tried in this app itself.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. LumenCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again; your library and edits stay. Without a fingerprint, the phone's screen lock lets you reset the lock and keep everything. If the secure storage only didn't answer, it says that instead, and it doesn't count as a wrong try.
- With the phone on its side, the PIN digits are next to the dots instead of below the edge of the screen.

### Security
- New keys are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself at the next unlock with the PIN. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v0.13.2 (2026-12-23)

Checked before this release was published, with test builds on a Samsung Galaxy S9 and made-up files: updating from 0.13.1 keeps the library; with a photo open in the editor, the phone's own sensor log shows the motion sensor going off when you leave and on again when you come back; an edit is still there after leaving; a video export finishes in the background. Not tried: shaking the phone, and updating with the app lock on.

### Fixed
- **The motion sensor stops when you leave the editor**: the "shake for a surprise look" extra kept listening for as long as a photo was open in the editor, also after you left LumenCtrl. It now listens only while the editor is in front. Measured over 20 seconds in the background with a photo open, three times each: 0.13.1 used 380, 410 and 500 ms of processor time, this version 60, 0 and 0 ms.

## v0.13.1 (2026-12-23)

### Fixed
- The library grid keeps at most 32 MB of small pictures in memory. In a library of 200 photos LumenCtrl now uses about 30 MB less after scrolling through it.
- The accent follows your wallpaper colours; it was always green.

### Changed
- The app's name is written the way it is in the other Ctrl apps.
- A photo's edits are only saved once they have been loaded, so opening and closing photos very quickly can't mix them up.

### Security
- If the app is closed while "Forgot PIN?" is erasing, it finishes at the next start.

## v0.13.0 (2026-12-22)

Checked on a test phone (Galaxy S9, Android 16) with generated test pictures and a generated 60 fps clip, updating from 0.12.3 with a library. Seen there: "Edit in LumenCtrl" from another app for a picture and for a video, the protected export and its import (wrong and right password), and a 60 fps clip exported as 60 fps with every frame.

### Added
- **A password for the library export.** Export library now asks for a password and writes one protected file that only LumenCtrl opens (Import library asks for the password). "Without a password" still writes an ordinary ZIP, after a warning that anyone who gets it can see your photos and where they were taken.

### Changed
- **Video export keeps the clip's own frame rate.** The encoder was always set up for 30 frames a second, so a 60 fps clip got half the bits it needed; it is now told the clip's real rate (speed changes included) and given bits to match. The export screen says so.

### Fixed
- **Labels follow a change of language right away.** After switching the app's language, the library filters (All, Picks, Rejected…), the sort order, the editor's tool and group names, the names of the sliders, mask types and export choices stayed in the old language until the app was restarted.
- **The editor works with the phone on its side.** The photo (or video) had no room there and the bottom bar was crushed; the picture now sits beside the controls.
- **A video open in the editor said "Can't play this video: null"** after turning the phone or changing the language, although it plays fine.
- The accent colours in Settings and the video speeds scroll sideways instead of being squeezed on a narrow screen or with large text.
- The search field's hint stays on one line with large text.

### Security
- **A library file can't write outside its own folder.** Every file taken from a library archive is checked twice: its name must be a plain file name of the library, and the place it would be written to must be inside the import folder once every "..", link and odd separator is worked out. (The names were already checked; this closes a code-scanning finding properly.)
- Keyboards are asked not to learn from what you type in the app's fields.
- Releases are now also signed with APK Signature Scheme v3, and every build checks the app's permissions, its libraries for known vulnerabilities and that the app writes nothing to the system log. Updates install over earlier versions as before.

## v0.12.3 (2026-12-16)

Checked on a phone (Android 17) with made-up pictures copied into the app's own library (no photos of the phone's owner): the library, the editor, Settings, large text and display size, and landscape.

### Fixed
- **A shared picture or "Edit in LumenCtrl" works after Android closed the app in the background.** Opening LumenCtrl that way after Android had ended it to free memory could ignore the picture; one already handled is never imported twice.
- **Landscape: nothing sits under the navigation buttons or the camera cutout.** The background still runs edge to edge.
- **No stale font credit.** Settings no longer lists Space Grotesk and JetBrains Mono: the app uses your phone's fonts.

### Documentation
- README: LumenCtrl bundles no fonts, so the font licence note and file are gone.

## v0.12.2 (2026-12-15)

### Changed
- **The floating bars sit lower.** The bottom bars of the library and USB camera import are now 12 dp above the navigation bar instead of 20 dp, like the tab bar in every other Ctrl app, so they cover less of your photos. Pop-up messages above the bar and the room left at the end of the photo grid move down with them, so the gaps stay the same. The editor's tool bars were already there.

### Documentation
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.12.1 (2026-12-13)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed
- **Shaking the phone no longer changes your photo's edit.** The hidden shake easter egg in the editor used to apply random colours (temperature, tint, saturation, contrast) straight to the edit and save it, so a bump or a shake in your hand quietly changed the photo. Now the surprise look is only a preview: the photo shows it with a small bar under it ("Surprise look: only a preview") with **Keep** and **Discard**. Keep makes it a normal edit you can undo; Discard, moving any slider or other edit, undo/redo, exporting or leaving the photo throw the preview away, and your edit stays exactly as it was. Nothing is saved until you tap Keep. Texts in English, Dutch, French and German.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.

## v0.12.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **LumenCtrl now looks like the other Ctrl apps (Ctrl Tonal).** It still used parts of the older design:
  - The bottom bars of the library and USB camera import are now floating pills that blur the photos scrolling under them, with a soft shadow. With "Reduce transparency" on they stay solid.
  - The editor's and video editor's tool bars are pills too: the active tool is a soft accent pill with its name, the others are icons.
  - Buttons, chips and switches are fully rounded and filled with a tone from your wallpaper (or your chosen accent) instead of an outline. Selected chips use the same soft accent as the active tool.
  - Cards are rounder (28dp) and have no outlines; text fields, menus and the snackbar lost their outlines as well.
  - Unselected photo thumbnails no longer have a thin border; selected ones keep their accent ring.

## v0.11.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Shake your phone while editing a photo for a surprise look: random warmth, tint, saturation and contrast, as one step you can undo.

### Changed
- **System fonts only.** The app no longer bundles a font of its own; all text uses your phone's built-in fonts. The app is a little smaller too.

## v0.10.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with your chosen accent setting the tones when wallpaper colours are off.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the accent you picked instead.

## v0.9.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** The background is true black (or light) with soft glows in two colours behind every screen, lined up so they flow from one part of the screen to the next.
- **New app icon.** A drawn magic wand with sparkles on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own green, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.

## v0.8.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.

## v0.8.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.8.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.7.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.

## v0.6.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper" (under "Hide in recent apps"), lets LumenCtrl use your wallpaper's colour (Material You) as its accent instead of its own mint, for switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

## v0.5.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** LumenCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** LumenCtrl's accent is now mint instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **Selected chips are white pills** (black in light mode) instead of violet.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.4.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **A photo taken with "Take photo" always reaches your library.** If you turned the phone while the camera app was open, or Android closed LumenCtrl in the background while you were taking the picture, LumenCtrl forgot where the camera was saving the photo. The photo was then never added to the library and its file stayed behind in LumenCtrl's cache. LumenCtrl now remembers it across that, so the photo is added when you come back.
- **A failed import no longer leaves a half-copied file behind.** If copying a photo or video into the library failed part-way (the file couldn't be read, the phone was full, or the other app took back access), the partial copy stayed in the library folder, counted towards the storage shown in Settings and was only removed by "Forgot PIN?". It's now deleted straight away.
- **HDR merge and video export start without a small stutter.** Looking up the chosen photos (a quick disk read) happened on the screen's thread; it now happens in the background.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock first.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on LumenCtrl's lock screen and, after one confirmation, wipe your library and turn the app lock off. Now LumenCtrl first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is deleted. The warning that your library, presets and LUTs will be deleted is still shown first. If your phone has no screen lock at all, the reset works as before (just the confirmation).
- **Importing a settings file can only make privacy stricter.** A settings file could turn "Hide in screenshots" and "Hide in recent apps" off, or switch exports to "Keep all" metadata (including your location). Now an import can only turn those switches on, and can only move the metadata choice towards removing more (Keep all, then Remove location, then Strip all). Accent colour and the other export defaults are imported as before, and the list of changes shown before importing only lists what will really change.

### Privacy

- **Edited copies made for sharing are cleaned up.** Photos and videos rendered for the share sheet stayed in LumenCtrl's private cache until the next time you shared something, also after you deleted the photo. They are now removed every time LumenCtrl starts. A photo or video export to Pictures/Lumen or Movies/Lumen that fails part-way no longer leaves its file in the cache either.
- **The last two log lines are gone.** Two warning lines (a failed import, with the address of the shared file, and failed video details) were still in the code. Release builds already stripped them, so only test builds could write them; they are removed now.

### Project

- Unit tests (JUnit 4, test-only, not in the app) for the settings import rule, run by CI on every build. `gradle/verification-metadata.xml` gains the checksums of JUnit 4.13.2 and Hamcrest 1.3, and the verification-metadata workflow now includes the test downloads.

## v0.4.1 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **German mask messages keep their capital letters.** "Select: sky", "Finding sky on this phone", "Add sky mask" and "No sky found in this photo" put the mask name in lower case, which reads wrong in German, where nouns are always capitalised. German now keeps the capital; the other languages are unchanged. Not run on a phone.

### Removed

- **No more lines in Android's log.** LumenCtrl wrote timing and detail lines to the phone's system log after AI denoise, an AI mask, removing an object and an HDR merge, while denoising (patch size and count) and while finding a mask (what the model found), plus a warning when a song for a video couldn't be read or the music mix failed. All nine log lines are gone, and so is the switched-off timer for how long each preview frame takes to draw. Nothing else changes: the messages you see on screen, the time shown after AI denoise, and what happens when a song can't be read or the music mix fails stay exactly the same.
- **Log lines are stripped from the release build.** The release build already removed debug, verbose and info log lines; it now also removes warning, error and other log lines, so anything a library writes to Android's log, or a log line that sneaks in later, doesn't end up in the app you install.

## v0.4.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Added

- **LumenCtrl in French and German, following the phone's language.** Every screen, slider, preset name, setting and message now also has a French translation (polite "vous", as Android itself uses) and a German one (informal "du", as modern Android apps use). Android picks French or German when your phone is set to that language; otherwise LumenCtrl stays in English, or Dutch as before. LumenCtrl now also tells Android which languages it has (English, Dutch, French, German), so you can choose one for LumenCtrl alone in Android's per-app language setting. Built-in presets are shown with French or German names but edits still store the English names, so a photo keeps its preset whatever language the phone uses. Product and model names (AI Denoise, NAFNet, U-Net, Ultra HDR, LUT), units, folder names and the app name stay as they are.

### Project

- `CLAUDE.md` now lists the French and German string files next to the Dutch one, and says every new string needs a Dutch, French and German line.

## v0.3.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Your library, edits, masks, AI masks, versions and settings from 0.2.0 open unchanged: everything new (LUTs, layers, removals, music) is stored as extra fields in the same files, which older versions simply ignore. If you used the old app lock, see Security below: you'll be asked to choose an app PIN.

### New

- **"Edit in LumenCtrl" from your gallery.** Gallery apps now offer LumenCtrl when you tap Edit (or "Edit with") on a photo or video. LumenCtrl copies the item into its library and opens it straight in the editor; with the app lock on, it waits until you unlock. The gallery's own file is never changed: your edit is kept in LumenCtrl and saved to the gallery through Export, as with any other photo. Built and checked by CI only; not yet tried on a phone.
- **Your own presets.** In Presets, **Save current look** keeps the open photo's look (all the global sliders, the curves and the LUT) as a preset of your own. Crop, straighten, the blur focus point, AI Denoise, masks and spots belong to one photo and are not saved in it. Your presets appear under **Your presets**, with the same amount slider as the built-in looks (0 to 200%), and can be renamed or deleted; a photo that used a deleted preset keeps its look. They're kept in LumenCtrl's private storage (`presets.json`).
- **LUT import.** In Edit > Color, **Import .cube** reads a 3D LUT from a colour-grading app or LUT pack (Adobe/Resolve `.cube` format, sizes 2 to 96, with its input domain) and puts it on the photo or video, with an amount slider. LUTs are stored once in LumenCtrl and listed there for every photo; they can be renamed or deleted (edits that used a deleted LUT then render without it). The LUT is applied after colour grading and before vignette and grain, in the same shader for preview, thumbnails, photo export and video export. 1D LUTs aren't supported and are refused with a message. Edits saved by earlier versions open unchanged; an edit with a LUT opened in an older LumenCtrl shows without the LUT.
- **HEIC and AVIF export.** The export sheet now offers HEIC and AVIF next to JPEG, PNG and WebP, for single photos and batches, with the same quality slider. LumenCtrl writes them with the phone's own encoders and Android's HEIF writer, in 512-pixel tiles joined into one image (the way Android's own HEIF tools do it), so there is no new library. HEIC uses the HEVC encoder every phone has; AVIF needs an AV1 encoder, which many phones don't have, so AVIF only appears where there is one (the sheet says so otherwise). These files are saved **without any metadata**: no camera details, date, location or edit record, and Ultra HDR stays JPEG-only. Built and checked by CI only: the encoders differ per phone, so try both formats on yours and open the results in your gallery.
- **Text and drawing layers.** A new **Text & draw** tool in the photo editor. **Text:** add a line of text (up to 200 characters), drag it into place, and set its size, one of eight colours and an optional background box; tap a text to select it, change or delete it. **Draw:** draw freehand with one finger in a chosen colour and line width; every line is its own layer, so Undo takes away the last one, and **Clear drawing** removes them all. Layers are stored in the edit (non-destructive, with undo, history and versions), positioned on the cropped picture, and drawn with the same code on screen and into exports, thumbnails, slideshows and collages, in the bundled Space Grotesk font. They're for photos; the video editor doesn't have them. Up to 100 layers per photo.
- **Object removal.** Heal has a new **Remove object** mode: paint over something you don't want (a passer-by, a sign, a wire, a bin), a little past its edges, and tap **Remove**. LumenCtrl fills the area in from the rest of the photo, on the phone, with no AI model and nothing downloaded: a content-aware fill (PatchMatch on a coarse-to-fine pyramid, written for LumenCtrl) copies matching texture from around the object. Each removal is part of the edit: it shows in the history, Undo takes it away, and **Undo last removal** does the same from the panel. The fill is stored as a small picture beside the photo and laid over the original whenever the photo is shown or exported; the original itself is never changed, and heal spots, masks, AI masks, AI Denoise and every slider then work on the cleaned-up picture. It works best against grass, sky, water, walls and other plain or repeating backgrounds; big objects in busy scenes can leave visible repeats, and the filled area is worked out at preview resolution (up to 3072 px), so it can look a little softer than the rest in a full-size export of a very large photo. For photos; up to 24 removals per photo. Built and checked by CI only; the fill was tested on a computer with test pictures, not yet on a phone.
- **Video crop with a frame you can drag.** The video editor's Crop tab now shows the whole frame with the same crop box as the photo editor: drag its corners and edges, or drag inside it to move it, with or without an aspect lock. Rotate and flip were already there; the crop is applied in the preview and in the export.
- **Music for videos.** In the video editor's Video tab, **Add music** picks a song or sound file from your phone (anything Android can play: MP3, AAC/M4A, Ogg, Opus, FLAC, WAV). LumenCtrl keeps its own copy beside the video, plays it along in the preview, and mixes it into the export: it starts with the clip (after the trim), has a volume slider, and fades out over the last 1.5 seconds. The clip's own sound stays in the mix unless you turn Sound off or change the speed, in which case you hear only the music. In a reel, each clip plays its own music. Mixing and AAC encoding happen on the phone with Android's own codecs, before the picture is rendered. Change or remove the music at any time; it's part of the edit, with undo.
- **Library export and import.** **Settings > Library backup** has **Export**, which writes your whole library to one ZIP file wherever you choose: every original photo and video as imported, edits, saved versions, ratings, flags, albums, AI masks, denoised copies, object-removal patches, video music, your presets and your LUTs. **Import** first reads the file and shows what it would add (new photos and videos, albums, presets, LUTs and the size) before anything happens. It only adds what's missing: photos you already have are skipped, albums, presets and LUTs are added by their id, and nothing in your library is replaced or deleted. Only file names LumenCtrl itself uses are read from the ZIP (anything else, such as a path with "../", is ignored), everything is unpacked to a private folder first and only moved into the library once the whole file was read, and the import stops before it would fill the phone. The ZIP isn't encrypted, so keep it somewhere private: it contains your originals with their metadata.
- **Settings export and import.** **Settings > Settings file** exports your settings to a small JSON file (Hide in screenshots, Hide in recent apps, accent colour and the export defaults: format, quality, size, metadata, watermark text, edit record, Ultra HDR) and imports one. Before importing, LumenCtrl lists every setting that would change, with its current and new value, and asks. The app lock and its PIN are never in the file, and an import never turns the app lock off.

### Security

- **The app lock is now the same PIN lock as in every Ctrl app.** Until now LumenCtrl's lock used the phone's own screen lock or a strong biometric. It now uses its own **app PIN** (at least 6 digits, separate from the phone's PIN, never stored: it unlocks a key protected by the phone's secure hardware), with optional **fingerprint unlock** (strong biometrics only; the PIN is still needed after a restart and every 72 hours), a growing wait after wrong PINs, **Change PIN**, and a **Lock again** choice (as soon as you leave, after 1, 5 or 15 minutes, after an hour, or only on restart; 1 minute, as before, until you choose). The picker, camera and share sheet LumenCtrl opens itself don't count as leaving. While a lock or PIN screen shows, the window is always hidden from screenshots and other apps' overlays, and with the lock on the recent-apps card is always blank. **Forgot PIN?** deletes what the lock protects (your library, presets and LUTs, not your exports or the gallery's originals), resets the settings and turns the lock off. Photos shared in or opened from a gallery while locked still wait until you unlock. **If you had the old lock on,** LumenCtrl asks for your screen lock once more after this update and then asks you to choose an app PIN; cancelling turns the lock off. The lock code is copied from SumCtrl and adapted to LumenCtrl's look.
- The AndroidX Biometric library is no longer used (the lock uses Android's own BiometricPrompt), so it was removed from the build. LumenCtrl now declares the fingerprint permission (`USE_BIOMETRIC`) itself; it used to come in through that library, so the app asks for nothing new.
- **New permission: hide other apps' floating windows** (`HIDE_OVERLAY_WINDOWS`, granted at install without a prompt). The shared app lock uses it, as in the other Ctrl apps, to hide chat heads and other overlays over the lock and PIN screens while they show, so nothing can cover or imitate them. Overlays work as usual everywhere else in LumenCtrl.

### Language

- **LumenCtrl now speaks Dutch.** Every screen, menu, message, slider and screen-reader label has a Dutch translation (informal "je"), and LumenCtrl follows your phone's language: Dutch when the phone is set to Dutch, English otherwise. There's no language setting in the app. Technical names and units (HDR, LUT, RAW, EV, MB) and the app name stay as they are. The names of the built-in presets are now translated on screen too; edits keep storing their English names, so existing edits open exactly as before. The last few lines that mixed text with numbers in the code (the library size in Settings, the Ultra HDR source line and the AI Denoise progress line) now come from the text resources as well. If you switch the phone's language while LumenCtrl is open, some labels (slider and menu names) follow after the app is restarted.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 345 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.

## v0.2.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Performance

- **Rating, flagging and album changes are quicker in a large library.** After every change (a star rating, a flag, adding to or removing from an album, an import, a delete) LumenCtrl lists the library again, and for that it used to open and read one small file per photo, every time: thousands of file reads for one star in a big library. The facts of each photo are now kept in memory after the first read and replaced whenever LumenCtrl writes them, so listing the library again only looks at which files exist. The files on the phone are written exactly as before and remain the source of truth: the memory copy starts empty every time the app starts.
- Keeping your selection after such a change no longer compares every selected photo with every photo in the library.

### Maintenance

- **The app's text moved out of the code.** The words on the screens, in menus, messages, the edit history and screen-reader labels (some 440 pieces of text: slider and section names, filter and sort names, buttons, hints, error messages) were written straight into the code; they now live in the app's text resources (`strings.xml`), where they can be reviewed and, later, translated. The wording is the same, character for character, and numbers inside a sentence ("Imported 3 of 5") are filled in the same way as before. Left in the code on purpose: the names of the presets (they are stored in your edits), number and unit formats such as "+0.50 EV", file and folder names, the "Lumen" and "CTRL" marks, and five lines that mix text with a number format (the library size in Settings, the photo size and file size in Info, the "Ultra HDR source" line and the AI Denoise progress line).
- Removed checks for Android versions LumenCtrl can't be installed on (it needs Android 15): the "is this Android 14?" test before HDR preview and Ultra HDR, the Android 13 test before hiding the app in the recent-apps overview, and the Android 11 test before WebP export. Nothing changes on the phone.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Builds are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. Nothing in the app changed for this. The release job itself has not run with the new workflow yet; the next version is its first use.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache, and the Gradle plugin portal is no longer a plugin source.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and `settings.gradle.kts` lists only Maven Central and Google's Maven for plugins; everything LumenCtrl's build needs is there. A build takes a minute or two longer. Dependency verification itself is unchanged and as strict as before.

### Changed

- **Newer build tools and libraries; nothing is meant to change in how LumenCtrl looks or works.** LumenCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.7.3 → 9.5.1, Gradle 8.11.1 → 9.9.2, Kotlin 2.0.21 → 2.4.21 (with its Compose compiler plugin) and Compose BOM 2024.10.01 → 2026.09.00 (Compose 1.7 → 1.12.1, Material 3 1.3 → 1.4.0). The libraries move to the versions the newest Ctrl apps use: AndroidX Activity 1.9.3 → 1.13.0, Core 1.15.0 → 1.18.0, Lifecycle 2.8.7 → 2.10.0 and ExifInterface 1.3.7 → 1.4.1. Material icons are now pinned to 1.7.8, the version the app already used. Biometric (1.1.0) and LiteRT (1.4.0) are unchanged. No library was added. This is a large jump for the interface library (five Compose releases), so the screens need a look on a phone before the next release.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 35 to 37. The Android versions LumenCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 35), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. LumenCtrl's own keep rules are unchanged. The newer R8 removes and renames more than the old one, so AI masks and AI Denoise (LiteRT), saved edits and export settings should be tried on a phone before the next release.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

## v0.1.3 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **Every download the build uses is now checked against a recorded checksum.** LumenCtrl was the only Ctrl app without Gradle dependency verification. `gradle/verification-metadata.xml` now lists the SHA-256 of every library and build plugin (351 components), generated on CI by the `verification-metadata.yml` workflow and committed unchanged, so a build fails if any download differs from what was recorded. Nothing in the app itself changes.

## v0.1.2 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Performance

- **The library opens faster after a restart.** Photos you haven't edited had no stored thumbnail, so the grid decoded every full-size original again each time the app started. LumenCtrl now keeps a small copy (384 px) of each unedited photo in its private cache and shows that. The copies are made the first time a photo appears in the grid, are removed when you delete the photo, and are simply made again if Android empties the cache. Photos with transparency or an Ultra HDR gain map, and videos, are still read from the original so they look exactly as before. Your originals and edits are not touched and nothing in the library folder changes.

### Privacy

- **Shared photos wait for the app lock.** When another app shared photos into LumenCtrl while the app lock was showing, they were imported straight away, behind the lock screen. They are now imported after you unlock. Without the app lock, or when the app is already unlocked, nothing changes.
- **The app lock only accepts strong biometrics.** The lock used to accept any biometric Android offers, including weaker ones such as camera-only face unlock on many phones. It now accepts only what Android classes as strong (Class 3: fingerprint, and face unlock on phones with a secure face sensor), the same as the other Ctrl apps. The phone's screen lock (PIN, pattern or password) still works as before. If your phone's only biometric is a weaker one, the unlock prompt now asks for your screen lock instead.

### Maintenance

- The app name, the share sheet title, the unlock prompt title and the screen-reader labels of the collage and HDR previews moved from the code into the app's text resources. The words are the same. (Most other text in LumenCtrl is still written in the code.)
- Removed a check for Android versions older than 12 in USB camera import; LumenCtrl needs Android 15.

## v0.1.1 (2026-11-13)

A security and privacy update. Editing, import and export work as before.

### Security

- **Safer import from USB cameras.** The file names a camera reports are no longer used to name files on the phone; LumenCtrl picks its own name and keeps only the extension. A faulty or hostile USB device can no longer use a name with "../" in it to write outside the import folder.
- **Camera thumbnails are checked before they're shown.** Thumbnails from a USB camera are measured first and decoded at a small size, so a broken or oversized one can't use up the phone's memory.
- **Shares and "Open with" only bring in what the other app can read.** When another app shares a photo or opens one with LumenCtrl, Android now checks that app was allowed to read it, so no app can make LumenCtrl import files on its behalf.
- **Checked build tools.** The build now checks the Gradle download against its published checksum, so a tampered build tool can't slip into a release.

### Privacy

- **No debug logging in the app.** Release builds now strip debug, verbose and info log messages from the app and the libraries it uses (including the on-device AI runtime), so nothing about your photos can end up in the phone's system log.
- **One permission fewer.** The old "use fingerprint hardware" permission, which only Android 8 and older use, is gone. The app lock's fingerprint unlock works as before through Android's biometric prompt.

## v0.1.0 (2026-11-12)

The first release of LumenCtrl: a private, offline photo and video editor.

### New

- **Non-destructive editing.** Originals are never changed; every edit is a small settings file next to the photo, so you can undo, compare, reset or go back to any saved version.
- **Light, Curve, Color, Mixer, Grading, Effects, Detail, Optics and Blur** tools, with a live histogram, on-device Auto tone and a white-balance eyedropper.
- **12 presets** with an amount slider, plus copy and paste of edits between photos.
- **Masks:** linear, radial, luminance range and color range, each with 10 local sliders.
- **Offline AI masks:** Subject, Background, People, Face skin, Body skin, Hair, Clothes and Sky, worked out on the phone.
- **Offline AI Denoise:** Quality or Fast, run once per photo, then blended in with an Amount slider.
- **Heal and clone** spots, **crop** with aspect locks, rotate, flip, auto-straighten and perspective.
- **HDR:** edit in HDR, view it on HDR screens, export Ultra HDR JPEGs, and merge 2 to 7 bracketed shots into one HDR photo.
- **Video editing:** the same looks on videos, plus trim, mute and speed, and reels made from several clips.
- **Library:** search, filters, ratings, pick and reject flags, albums, slideshow and collage.
- **Import** from the Photo Picker, the camera, share and "Open with", or straight from a camera over USB.
- **Export** to JPEG, PNG or WebP with size and quality, a metadata policy (location removed by default), an optional watermark and an optional edit record.
- **Privacy:** no internet permission, app lock, Hide in screenshots and Hide in recent apps.

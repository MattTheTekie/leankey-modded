# LeanKey Modded
A fork of LeanKey Compact that implements English language FUTO keyboard dictionary suggestions, voice input support, alongside normal, small, enlarged keyboard sizes.

Here is the original README

A small, Gboard-inspired keyboard for Android TV and Google TV. It's a fork of [LeanKeyboard](https://github.com/yuliskov/LeanKeyboard) by Yurii L.

![LeanKey Compact with the Keychron theme](img/compact/hero.png)

## How this started

I have a Chromecast with Google TV hooked up to a projector, and I control it with one of those cheap G10 air remotes you can find everywhere online. It worked fine for everything except typing. On the stock keyboard, the OK button just didn't register: you move to a letter, press OK, and nothing happens. Searching for a movie in Stremio was basically impossible.

It turns out the remote sends Enter instead of the normal select button, and the stock keyboard doesn't treat that as pressing a key. I looked at remapping apps, but they wanted the Play Store and a bunch of pairing steps, and I didn't feel like going down that road.

Then I found LeanKeyboard. It handles Enter properly, so my remote worked right away. Problem solved... except I didn't love the look. It's wide, takes up a big part of the screen and has a lot of buttons I never use. I liked the clean little Gboard panel a lot more.

So I forked it and made it look and behave like Gboard, while keeping the part that made my remote work.

![Gboard next to LeanKey Compact](img/compact/compare.png)

## What's different from LeanKeyboard

- A compact panel at the bottom of the screen instead of a full-width keyboard
- Suggestions show up as chips, like Gboard. Apps that send their own suggestions (Stremio does) show those too
- A simple 4-row layout for letters, and one for numbers and symbols
- Arrow keys move to the key that's actually closest, with no weird jumps between rows
- The Search/Done key sits in the grid and shows a magnifier in search fields
- When you reopen a field that already has text, the cursor goes to the end
- Six muted themes: Slate, Keychron, Nord, Crimson, Plum and Forest

## Themes

![All six themes](img/compact/themes.png)

You can change the theme in the app under **Change Theme**.

## Install

1. Download the single signed APK from [Releases](../../releases).
2. Install it with adb (or any other sideloading method):
   ```
   adb install LeanKeyCompact_v6.1.35_compact_d.apk
   ```
3. Open **LeanKey Compact** on your TV and choose **Activate Keyboard**, or do it with adb:
   ```
   adb shell ime enable io.github.jisro.leankeycompact/com.liskovsoft.leankeyboard.ime.LeanbackImeService
   adb shell ime set io.github.jisro.leankeycompact/com.liskovsoft.leankeyboard.ime.LeanbackImeService
   ```

It installs next to the regular LeanKeyboard, so you can keep both.

## Good to know

- I'm a product designer, not an engineer. I designed how it should look and behave, and built it together with [Claude Code](https://claude.com/claude-code), which wrote most of the code. It works well on my setup, but I can't promise the code is up to the standards of a seasoned Android developer. Issues and pull requests are very welcome.
- Only the English (US) layout has the new look so far. Other languages still use the original LeanKeyboard layouts.
- Voice input is hidden.
- I've only tested it on a Chromecast with Google TV HD (Android 14), mostly in Stremio. It should work on other Android TV boxes, but I haven't tried any.

## Building

```
./gradlew assembleCompactDebug
```

## Credits

All the real work is from [LeanKeyboard](https://github.com/yuliskov/LeanKeyboard) by Yurii L. The original README is in [README_LeanKeyboard.md](README_LeanKeyboard.md). MIT licensed, see [LICENSE](LICENSE).

This project isn't affiliated with Google or Keychron. Gboard is a trademark of Google LLC.


## Offline English suggestions

The Compact release workflow downloads the official FUTO US English combined wordlist from the FUTO Android Keyboard repository and packages it in the APK. LeanKey reads the compressed wordlist locally to provide prefix suggestions and close-spelling correction candidates; after installation, word lookup works without a network connection. The dictionary data is fetched at build time and is not committed to this repository. FUTO's Source First License applies to the upstream material; see `LICENSE-FUTO.md` and the upstream project before redistributing builds, especially for commercial use.


### APK signing and updates

The release workflow publishes exactly one APK, built with a persistent project signing key so updates from later releases retain the same Android signing certificate. The workflow carries that key forward as a GitHub Actions artifact (no GitHub Secrets are required). **Anyone with access to this public repository can extract the key and sign an app pretending to be this project.** Do not use this signing identity for sensitive/private distribution. The first install using this new signing identity may require uninstalling an older build signed with the previous temporary key; after that, subsequent releases can install as updates. The signing artifact is retained for 90 days, so a successful release must occur within that window to preserve the key. Repository readers may be able to access workflow artifacts, so this is not a private signing identity.

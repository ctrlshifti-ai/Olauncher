# Olauncher (custom fork)

This is a custom fork of [Olauncher](https://github.com/tanujnotes/Olauncher), the minimal, ad-free Android launcher. It keeps everything from the original app and adds the changes below.

## Changes in this fork

### No auto-open in search

The original launcher opens an app on its own as soon as your search narrows down to a single result. This fork turns that off by default: typing only filters the app list, and nothing opens until you tap an app (or press Enter on the keyboard to open the top result).

Want the original behaviour back? Turn on **Settings → Configuration → Auto open apps on match** (Off by default).

<img src="docs/fork/no-auto-open-search.jpg" alt="Searching for Chrome shows the matching app without opening it" width="250"> <img src="docs/fork/auto-open-setting.jpg" alt="Auto open apps on match option in the new Configuration settings section" width="250">

### Secondary clock

A second clock for another timezone sits next to the main clock on the home screen.

- Tap the secondary clock (or the city name under it) to choose its timezone from a list of cities.
- Turn it on or off in **Settings → Home screen → Secondary clock**.
- With both clocks showing, each is centered in its own half of the screen. With only the main clock, it follows the **App alignment** setting.

<img src="docs/fork/secondary-clock-home.jpg" alt="Home screen with the main clock and a secondary Toronto clock side by side" width="250"> <img src="docs/fork/secondary-clock-settings.jpg" alt="Secondary clock On/Off option in the Home screen settings" width="250">

## License

[GNU GPLv3](https://www.gnu.org/licenses/gpl-3.0.en.html), the same as the original. See [LICENSE](LICENSE).

The original Olauncher was created by [@tanujnotes](https://github.com/tanujnotes).

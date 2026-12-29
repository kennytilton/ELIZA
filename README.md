# ELIZA

An app in progress, based on Joseph Weizenbaum's original ELIZA. His 1965 source is in
[`ELIZA/`](ELIZA/README.md), with its own licenses. The app code is still the
[ManFriday](https://github.com/kennytilton/ManFriday) starter, described below.

# ManFriday

A starter app for Flutter/MX: [Flutter](https://flutter.dev), programmed in
[ClojureDart](https://github.com/Tensegritics/ClojureDart), with state managed by
[Matrix](https://github.com/kennytilton/matrix). Copy it, run it, and replace its
pages with your own.

"ManFriday"? We like framework repos with some beef. We had been thinking AI would make it easy for individuals to roll custom apps for everything from calendars to stocks management, with just the features we need. Think "agent in an app". Making it an app--one that runs on our devices and desktop--gives us more design and feature control.

So ManFriday is really a Flutter/MX starter app on steroids.

Flutter/MX at this release is 99.99% human code. The ManFriday git repo is almost all vibe built by AI.

It has:

- a landing page, an app bar with Back, and navigation;
- **Items**: a list and an editor, saved on the device;
- **Media**: audio tracks and a video player;
- **Chart**: the items' amounts as a line chart;
- **Settings**: saved on the device and, if you want, in Supabase.

It needs no account and no key.

## Run it

1. Install [Flutter](https://docs.flutter.dev/get-started/install) and the
   [Clojure CLI](https://clojure.org/guides/install_clojure). Then check Flutter
   with `flutter doctor`.
2. Get the code and its packages:

   ```bash
   git clone https://github.com/kennytilton/ManFriday.git
   cd ManFriday
   flutter pub get
   ```

3. Run it on a Mac, or on a device id that `flutter devices` lists:

   ```bash
   ./run.sh macos
   ```

`run.sh` keeps running and recompiles when you save a file. In its terminal,
press Return to hot restart. After you add an asset or change `pubspec.yaml`, stop
it and start it again.

To run on an iPhone or iPad, first open `ios/Runner.xcworkspace` in Xcode and choose
your own team under Signing & Capabilities.

**White screen on an iPhone or iPad with Xcode 27.3:** if the terminal says "LLDB is
taking longer than expected to start debugging the app", the likely cause is a
[known debugger problem](https://github.com/flutter/flutter/issues/198588), not your
code. Press `q`, then run a release build, which does not use the debugger:

```bash
flutter run --release -d <device id>
```

It runs the code that `run.sh` last compiled, and it has no hot restart.

## Where things are

| File in `src/manfriday/` | What it does |
|---|---|
| `main.cljd` | Startup, error reporting, and which log categories print |
| `core.cljd` | The root model, the app bar, and which page shows |
| `nav.cljd` | Page titles, `go!` and `back!` |
| `landing.cljd` | The first page |
| `items.cljd`, `items_page.cljd` | The items and their pages |
| `audio.cljd`, `video_player.cljd`, `media_page.cljd` | Audio and video |
| `chart_page.cljd` | The chart |
| `settings.cljd`, `settings_page.cljd` | The settings and their page |
| `supa.cljd`, `remote_setting.cljd` | The optional Supabase connection |
| `alert.cljd`, `util.cljd` | Dialogs, JSON, numbers and dates |

`src/tilton/` holds Matrix (`mx`) and Flutter/MX (`fmx`).

## Matrix in one minute

A model is a set of properties, and a property can be a cell. From `core.cljd`:

```clojure
:trail           (cI nav/initial-trail)       ; an input: code sets it with mset!
:current-page-id (cF (peek (mget me :trail))) ; a formula: Matrix keeps it current
```

`mget` inside a formula both reads a property and subscribes to it. When `go!` sets
`:trail`, `:current-page-id` recomputes, then the app bar and the page that read it.
No code tells them to.

An `fx/` widget takes a map of Flutter options, a map of its own Matrix properties,
and its children. Each may use cells.

## Add a page

1. Write a function of the root, such as `(defn hello-page [root] ...)`, in a new file.
2. Add its title to `page-titles` in `nav.cljd`.
3. Add it to the `case` in `page` in `core.cljd`.
4. Open it with `(nav/go! root :hello)`. To give it a button on the first page, add
   `:hello` to `destinations` in `landing.cljd`.

## Add a setting

1. Add it, with its default, to `setting-defaults` in `settings.cljd`.
2. Add its cell to `make-settings` in the same file.
3. Read it with `(settings/setting root :my-setting)` and change it with
   `(settings/set-setting! root :my-setting value)`. Saving is automatic.

## Use Supabase (optional)

1. Create a project at [supabase.com](https://supabase.com).
2. In its Authentication settings, allow anonymous sign-ins.
3. Run `supabase/migrations/20261226000000_user_setting.sql` in its SQL editor.
4. Copy `supa.env.example` to `supa.env` and fill in the address and the publishable
   key. Git ignores `supa.env`.
5. Start `./run.sh` again. The Settings page says whether it connected.

## Make it yours

- **Name:** `name` in `pubspec.yaml`, the folder and namespaces `manfriday`,
  `deps.edn`, `cljd.edn`, and `lib/main.dart`.
- **App id:** replace `com.example.manfriday` in `ios/`, `macos/` and `android/`.
- **Sample media:** replace the files in `assets/`. The samples were generated for this
  project and are under its license.

## More

- [Flutter/MX](https://github.com/kennytilton/flutter-mx) and its
  [wiki](https://github.com/kennytilton/flutter-mx/wiki)
- `AGENTS.md` here: rules for writing Matrix code, for people and for AI tools

License: [MIT](LICENSE), except [`ELIZA/`](ELIZA/README.md#license)

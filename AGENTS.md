# AGENTS.md

Rules for changing this app, for people and for AI tools. `README.md` says where
things are.

## Cells

- Give a value its definition where its cell is made: `(cI seed)` for an input,
  `(cF formula)` for anything that can be computed. Use `mset!` only for an outside
  event, such as a tap or a finished download.
- One event, one `mset!`. If a handler sets several properties, look for the one fact
  that changed and derive the rest. `nav.cljd` sets only `:trail`.
- Call `mget` in the formula of the widget that needs the value, not in a `let` above
  it. The formula that calls `mget` is the one that reruns, and it rebuilds every
  model it makes.
- An event handler (`dart-cb`) may call `mset!` directly. A `:watch` function or an
  observer runs while a change is spreading, so wrap its `mset!` in `with-cc`.
- Code that Flutter or Dart calls back outside `dart-cb`, such as a stream listener or
  a native widget's `.onPressed`, enters Matrix through `wmx-iso`.
- An async cell, `(cF+ [:async? true] ...)`, reads as nil until its Future completes.
  Handle nil. Make any model after the last `await`, as `settings/load!` does.

## Widgets

- Use the `fx/` wrapper when there is one. A native `m/` widget may be a child of an
  `fx/` widget, but an `fx/` widget must never be inside a native one.
- Do not wrap the children of an `fx/` widget in `cF`. The macro already does.
- Never make a model and then decide whether to use it. Make it where it goes.
- Show and hide with `fx/visibility` and a `:visible` formula. For a list whose rows
  come and go, use `kid-values-kids`, as `items_page.cljd` does.
- Never hide a control because it cannot be used yet. Let the user tap it, and say what
  is missing.
- Free native resources, such as players, in `:on-quiesce`.
- Keep values that change many times a second, such as a video's position, out of cells.

## ClojureDart

- A macro can expand to a Dart alias, such as `w/Builder`, so the calling namespace must
  require that alias even if its own code never uses it.
- Type-hint Dart objects before calling their members.
- End a void callback in `nil`, never in a Future.
- Dart runs nothing when a file is imported. Start things from `main.cljd`.

## Data

- Saved items are never changed in place. Append a new fact, as `items.cljd` does.
- Never commit `supa.env`, and never build the app with a Supabase secret key.

## Logging

- `(dp :label value ...)` always prints. `(dpm nil :category :label value ...)` prints
  when `log-categories` in `main.cljd` includes the category. `(dpx ...)` never prints.
- `dpm` and `dpx` do not even evaluate their values when they do not print, so never put
  a call that does work inside one.

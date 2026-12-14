# Review checklist

- Does a feature import a data module (`core:data`, `core:database`, `core:datastore`, `core:network`), or does
  `core:domain` import Android, Room or DataStore types?
- Does one feature import another feature's `impl` instead of its `api`, or open another screen without `navigateToX()`?
- Is each screen MVVM-lite or MVI, not both, and would MVVM-lite have been enough?
- Is every layer (use case, mapper, separate model) justified by a concrete need, not by habit?
- Is UI state one immutable value with explicit exclusive states?
- Do data sources go through `ErrorHandler` and return `Either<DataSourceError, T>`, with no other `catch` anywhere?
- Is every new string in the module's `strings.xml` and every spacing from `Spacing`?
- Does new ViewModel or use case logic have a unit test with fakes?
- Did the change alter structure, a command or a convention? If so, are `docs/` updated or an ADR written?
- Did the change stay inside the files the task needed, and is every file under 400 lines?

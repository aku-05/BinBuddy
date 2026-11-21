# BinBuddy – source code (Group 4, INFO-5126)

Written in the same style as the class examples
(MVVMAndLiveData, expense-tracker MVVM + Room, NewYorkTimes MVVM, ThreadsCoroutines, ML Kit demo).

## Where things are (MVVM)

| Layer | Folder | What's inside |
|---|---|---|
| Model | `model/` | Room (ScanItem, ScanDao, ScanDatabase), ScanRepository, BinRules (our sorting rules), ImpactStats, GuideItem, AppInfo |
| ViewModel | `viewmodel/` | One ViewModel per screen, `MutableLiveData` / `LiveData`, `viewModelScope` coroutines |
| View | `view/` | 7 Activities (ViewBinding + `android:onClick`), HistoryAdapter, Helpers |

## Who owns what (for the Word document)

| Person | Files |
|---|---|
| Pedro | ScanActivity, ScanViewModel, ScanOutput, activity_scan (portrait + land) |
| Kamolchanok | ResultActivity, ResultViewModel, BinRules, BinCategory, BinGuideActivity, BinGuideViewModel, GuideItem, activity_result (portrait + land), activity_bin_guide, item_step, item_guide |
| Javier | ScanItem, ScanDao, ScanDatabase, ScanRepository, HistoryActivity, HistoryViewModel, HistoryAdapter, activity_history, item_scan |
| Akyikat | MainActivity, MainViewModel, ImpactActivity, ImpactViewModel, ImpactStats, AboutActivity, AboutViewModel, AppInfo, Helpers, activity_main, activity_impact, activity_about, view_bottom_nav, theme/colors/strings |

## Where the requirements are used

- MVVM: every Activity gets its ViewModel with `ViewModelProvider(this)[X::class.java]` and only observes LiveData.
- ViewBinding: every Activity, the RecyclerView ViewHolder, and the step/guide/team rows.
- Coroutines: `viewModelScope.launch` + `withContext(Dispatchers.IO / Default)` in ScanViewModel
  (save photo, shrink photo, ML Kit `.await()`), ResultViewModel (rules + Room insert),
  HistoryViewModel (Room delete); Room DAO uses `suspend` functions.
- AI/ML: ML Kit Image Labeling in ScanViewModel; BinRules turns labels into a bin + steps.
- About activity: AboutActivity (team list comes from AppInfo through AboutViewModel).
- Portrait + landscape: every screen scrolls; Scan and Result have special `layout-land` versions.

## Testing tip

Logcat → search `ML Kit label:` to see what ML Kit returned for a photo.
If an item gives the wrong bin, add that label word to the right rule in `model/BinRules.kt`.

Icons: Material Icons by Google (Apache License 2.0) – cite in the Word document.

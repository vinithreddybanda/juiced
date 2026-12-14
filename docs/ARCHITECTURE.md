# Juiced Application Architecture

## Goals

Refactor the Android application code into small, testable units while preserving all existing playback, search, browse, library, navigation, theme, liquid-glass, and mini-player behaviour.

This is an incremental refactor. Each step must compile before the next step is merged. The refactor must not rewrite or duplicate the existing SimpMusic Core domain and data layers.

## Existing foundation

The repository already includes these modules through the `core` Git submodule:

- `:domain`: domain models, repository contracts, player abstractions, and use-case-facing APIs.
- `:data`: repository implementations, persistence, parsers, data sources, and Koin modules.
- `:common`: shared configuration and platform identity.
- `:media3`: Android Media3 playback integration.

The Android `:app` module owns the Juiced product UI and Android application integration. Keep those responsibilities separate from Core.

## Target application layers

```text
app/src/main/java/com/vinithreddybanda/juiced/
  app/
    JuicedApplication.kt
    JuicedApp.kt
    AppStartup.kt
  di/
    AppModule.kt
    AppGraph.kt
  platform/
    activity/
      MainActivity.kt
    playback/
      PlaybackServiceController.kt
  navigation/
    AppDestination.kt
    AppNavigationState.kt
    AppNavigator.kt
  feature/
    home/
      HomeScreen.kt
      HomeViewModel.kt
      HomeUiState.kt
      HomeAction.kt
      components/
    browse/
      BrowseScreen.kt
      BrowseViewModel.kt
      BrowseUiState.kt
      BrowseAction.kt
      components/
    search/
      SearchScreen.kt
      SearchViewModel.kt
      SearchUiState.kt
      SearchAction.kt
    library/
      LibraryScreen.kt
      LibraryViewModel.kt
      LibraryUiState.kt
      LibraryAction.kt
    player/
      NowPlayingScreen.kt
      PlayerViewModel.kt
      PlayerUiState.kt
      PlayerAction.kt
      components/
    appearance/
      AppearanceScreen.kt
      AppearanceViewModel.kt
      AppearanceUiState.kt
  ui/
    components/
      dock/
      glass/
      buttons/
      artwork/
      typography/
    theme/
      JuicedTheme.kt
      JuicedColors.kt
      JuicedTypography.kt
  design/
    motion/
      MotionTokens.kt
    shape/
      ShapeTokens.kt
    color/
      ColorTokens.kt
  backdrop/
    # Existing Backdrop implementation remains isolated here.
  liquid/
    # Existing reusable liquid interaction primitives remain isolated here.
```

The tree is a target, not a mandate to create empty files or artificial abstractions. Add a package only when real code belongs there.

## Dependency direction

- UI screens depend on their feature ViewModels and UI models.
- ViewModels depend on domain repository contracts, player interfaces, and use cases.
- Domain remains independent of Android, Compose, Koin, and data implementations.
- Data implements domain contracts.
- Android platform code adapts Android lifecycle and service APIs to application/domain interfaces.
- Dependency injection is the composition root. Concrete implementations are wired there, not looked up from UI code.
- Dependencies point inward. Domain must never import app, UI, Android framework, or data implementation packages.

## Responsibility rules

- A Screen renders state and forwards user actions. It does not perform repository orchestration.
- A ViewModel owns feature state and coordinates feature operations. It does not render Compose UI.
- A UiState is immutable and represents the complete renderable state for its screen.
- Actions/events represent user intent. Avoid generic string-based event buses.
- Repositories abstract data access. UI must not call DAOs, HTTP clients, or data sources.
- Reusable visual components do not own navigation or feature business rules.
- Navigation owns destination transitions and back-stack behaviour.
- Playback lifecycle and Android service binding belong to the platform/application boundary, not a composable.
- Theme, motion, shape, and glass tokens are centralized. Components consume tokens instead of duplicating magic values.

## SOLID and related principles

- Single Responsibility: one reason to change per class/file/component.
- Open/Closed: extend through focused interfaces and composition, not condition-heavy god classes.
- Liskov Substitution: implementations must honour the contracts they replace.
- Interface Segregation: prefer small capability-specific contracts over broad service interfaces.
- Dependency Inversion: feature logic depends on domain abstractions, not concrete data or Android classes.
- KISS: choose the smallest design that solves the actual problem.
- DRY: share stable behaviour, but do not create abstractions for coincidental similarity.
- YAGNI: do not add speculative frameworks, layers, or factories.
- Composition over inheritance: compose UI and services from focused parts.
- Immutability: expose immutable UI state and pass explicit actions.
- Structured concurrency: scope work to ViewModels/lifecycle and cancel it predictably.
- Testability: business decisions should be testable without Android UI or network access.

## Design-pattern policy

Use patterns only where they solve a real requirement:

- Dependency Injection: Koin composition root for application-scoped and feature dependencies.
- Repository: already present in Core; keep contracts in domain and implementations in data.
- Observer: Kotlin Flow/StateFlow for reactive state.
- Strategy: only for genuinely interchangeable algorithms or providers.
- Adapter: isolate Android services and third-party APIs behind stable contracts.
- Factory: only when object creation has real branching or lifecycle complexity.
- State: sealed destinations/actions and immutable UI state where useful.
- Singleton: use application scope through DI for genuinely shared services. Avoid Kotlin global objects and service locators. A DI singleton is a lifecycle scope, not a reason to make every class global.
- Facade: only when a complex subsystem needs a narrow public entry point.

Do not add Abstract Factory, Builder, Decorator, or other patterns merely to demonstrate pattern knowledge.

## Migration sequence

1. Baseline and inventory: map all screens, state, side effects, dependencies, and existing Core contracts.
2. Composition root: remove direct global Koin lookups from UI and inject required dependencies at app boundaries.
3. Navigation and app shell: isolate destinations, back handling, splash, and tab state.
4. Feature extraction: split Home, Browse, Search, Library, and Player into independent feature packages.
5. ViewModels and UI state: move orchestration out of composables without changing user-visible behaviour.
6. Shared UI system: extract dock, glass surfaces, controls, typography, theme tokens, and motion tokens.
7. Platform boundary: isolate playback service startup/binding and Android-only integrations.
8. Tests and cleanup: add unit tests for state transitions and feature logic, remove dead code/imports, and document dependency rules.

## Non-negotiable migration safeguards

- Preserve current UI, iconography, gestures, typography, playback semantics, queue behaviour, and existing feature functionality unless a separate change is explicitly requested.
- Do not replace the Core submodule or change its pinned commit as part of this app-layer refactor.
- Do not introduce a second repository/use-case layer that duplicates Core.
- Do not change database schemas, media service contracts, API behaviour, or persistence formats during UI extraction.
- Keep commits small and reversible.
- Run the repository's Android debug build and relevant tests after each meaningful migration step. Report build status honestly; a missing CI run is not a passing build.

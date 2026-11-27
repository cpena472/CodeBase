# Implementation Plan - Kotlin Playground / Interactive Console

Add an interactive Kotlin Playground feature to CodeBase, allowing students to experiment with code snippets, execute them, and view simulated console outputs right inside the app.

## User Review Required

> [!IMPORTANT]
> We will add a new **Playground** tab to the student bottom navigation bar, between "Aprender" and "Logros". This makes the playground easily accessible from anywhere in the student mode.

## Open Questions

- None. The feature will include pre-loaded Kotlin templates (Hello World, Variables, Functions, Loops) as well as a text editor for custom experiments and a simulated output terminal.

## Proposed Changes

### Navigation & Routes

#### [MODIFY] [Routes.kt](file:///C:/Users/crist/AndroidStudioProjects/CodeBase3/app/src/main/java/me/nicolasbernal/codebase/navigation/Routes.kt)
- Add `const val PLAYGROUND = "playground"`
- Include `PLAYGROUND` in `studentTabRoutes`.

#### [MODIFY] [AppNavGraph.kt](file:///C:/Users/crist/AndroidStudioProjects/CodeBase3/app/src/main/java/me/nicolasbernal/codebase/navigation/AppNavGraph.kt)
- Add Playground tab (`BottomTab(Routes.PLAYGROUND, "Playground", Icons.Default.Terminal)`) to `studentTabs`.
- Register `composable(Routes.PLAYGROUND) { PlaygroundScreen() }` in the NavHost.

### UI Screens

#### [NEW] [PlaygroundScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/CodeBase3/app/src/main/java/me/nicolasbernal/codebase/ui/screens/student/PlaygroundScreen.kt)
- Create a new screen featuring:
  - Header with title ("Kotlin Playground ⚡") and subtitle.
  - Quick example snippet chips/buttons ("Hola Mundo", "Variables", "Funciones", "Bucle For").
  - Code input editor (`OutlinedTextField` with monospace font, syntax highlighting style layout).
  - "Ejecutar Código" (Run) button with sound effect / loading state.
  - Output terminal card showing simulation results and `println` console output.

## Verification Plan

### Automated Tests
- Build the app using Gradle (`app:assembleDebug`) to ensure no compilation errors.

### Manual Verification
- Ask the user to deploy the app, navigate to the new "Playground" tab, select or type Kotlin snippets, click "Ejecutar", and verify the simulated console output.

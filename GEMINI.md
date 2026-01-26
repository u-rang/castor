# Castor Project Context

## 1. Project Overview
**Name:** Castor
**Type:** IntelliJ Platform Plugin
**Description:** A plugin to integrate Gemini CLI directly into the IntelliJ IDE terminal, reducing context switching. It treats the IDE as the primary workspace for AI interaction.

## 2. Tech Stack & Environment
- **Language:** Kotlin
- **Build System:** Gradle (Kotlin DSL - `build.gradle.kts`)
- **JDK Version:** Java 21 (Target JVM 21)
- **IntelliJ Platform Version:** 2025.2.4 (`sinceBuild = "252.25557"`)
- **Linting/Formatting:** `ktlint` (version 5.0.1)

## 3. Architecture & Core Components

### Entry Points
- **Action:** `com.urang.castor.OpenCastorAction`
  - *Role:* Main entry point invoked from the Toolbar or Tools menu.
  - *Function:* Launches the Gemini CLI process within an IntelliJ Terminal tab.

### Configuration
- **Settings:** `com.urang.castor.settings.CastorConfigurable`
  - *Location:* Settings > Tools > Castor: Gemini CLI
  - *Role:* Manages user preferences (likely CLI path, default prompt, etc.).

### Resources & I18n
- **Bundle:** `com.urang.castor.CastorBundle`
- **Properties:** `src/main/resources/messages/castor-message.properties`
  - Supports multiple languages (en, de, es, fr, it, ja, ko, pt, ru, zh_CN).

### Dependencies (Plugins)
- `org.jetbrains.plugins.terminal`: For embedding the shell.
- `org.intellij.plugins.markdown`: For rendering or handling markdown content if needed.

## 4. Directory Structure Map
- `src/main/kotlin/com/urang/castor/`
  - `OpenCastorAction.kt`: Main logic for opening the terminal.
  - `CastorBundle.kt`: I18n helper.
  - `settings/`: Configuration UI and state management.
  - `ui/`: Custom UI components (if any).
  - `service/`: Business logic (likely for process handling).
  - `common/`: Shared utilities.
- `src/main/resources/META-INF/plugin.xml`: Plugin manifest (Actions, Extensions).

## 5. Development Guidelines
- **Style:** Adhere to `ktlint` standards.
- **Testing:** Uses `org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform`.
- **UI:** Follow IntelliJ Platform UI Guidelines. Use `CastorBundle` for all user-visible strings.

## 6. Testing Patterns

### Fixture Pattern
- **File**: `{ClassName}Fixture.kt`
- **Method**: `create()` factory pattern.

### Code Pattern Example
```kotlin
class PlaceServiceSpec : BehaviorSpec({
  isolationMode = IsolationMode.InstancePerLeaf // REQUIRED

  Given("a valid place request") {
    val command = PlaceFixture.create() // Use Fixture
    whenever(service.validate(any())).thenReturn(true) // STRICT: 'whenever'

    When("processing the request") {
      val result = placeService.process(command)
      Then("it should return success") {
        result.shouldNotBeNull()
      }
    }
  }
})
```

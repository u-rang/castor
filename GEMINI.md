<?xml version="1.0" encoding="UTF-8"?>
<castor_project_standards version="1.2.1" last_updated="2026-03-31">

  <tech_stack>
    <core_languages>
      <language name="Kotlin" version="2.3.10" target="JVM 21"/>
      <language name="Java" version="21"/>
    </core_languages>
    <platform>
      <intellij_version>2025.3.2</intellij_version>
      <since_build>253</since_build>
    </platform>
    <build_system>
      <system name="Gradle" version="9.x"/>
      <plugins>
        <plugin id="org.jetbrains.intellij.platform" version="2.11.0"/>
        <plugin id="org.jmailen.kotlinter" version="5.4.2"/>
        <plugin id="org.jetbrains.kotlinx.kover" version="0.9.7"/>
      </plugins>
    </build_system>
  </tech_stack>

  <development_mandates severity="FATAL">
    <engineering_standards>
      <mandate id="LINT-BEFORE-PUSH">
        All code MUST be formatted using './gradlew formatKotlin' (Kotlinter) BEFORE committing or pushing.
      </mandate>
      <mandate id="UI-THREAD-SAFETY">
        All UI updates (StatusBar, Widgets, etc.) MUST be executed on the Event Dispatch Thread (EDT) via SwingUtilities.invokeLater.
      </mandate>
      <mandate id="SAFE-PATH-HANDLING">
        Always account for null project.basePath. Use project-specific subdirectories under ~/.gemini/tmp for session data to avoid path collisions or permission errors.
      </mandate>
    </engineering_standards>

    <test_integrity_policy>
      <mandate id="KOTEST-ISOLATION">
        Use 'IsolationMode.InstancePerRoot' as configured in 'ProjectConfig' to optimize test performance (InstancePerRoot avoids redundant leaf re-execution while maintaining scenario-level isolation). Do NOT override this in individual Specs unless absolutely necessary.
      </mandate>
      <mandate id="MOCKK-STABILITY">
        Avoid reflection-based private method mocking. Use 'relaxed = true' in MockK to prevent JVM inline transformation errors (UnsupportedOperationException) in Kotlin 2.x.
      </mandate>
      <mandate id="PARSER-FIDELITY">
        CastorSessionParser must accurately sanitize terminal text containing complex prefixes (e.g., "🤖 Model:", "Mdl:") and emojis (🤖, 💎, 📦).
      </mandate>
      <mandate id="I18N-SYNC">
        When modifying 'castor-message.properties', ALL localized bundles (de, es, fr, it, ja, ko, pt, ru, zh_CN) MUST be updated simultaneously.
      </mandate>
    </test_integrity_policy>

    <verification_steps>
      <step order="1">Run './gradlew formatKotlin' to ensure idiomatic code style.</step>
      <step order="2">Run './gradlew clean test' and ensure 100% pass rate.</step>
      <step order="3">Execute './gradlew verifyPlugin' to validate SDK compatibility and signing.</step>
      <step order="4">Verify test coverage remains above 95% using Kover reports.</step>
    </verification_steps>
  </development_mandates>

  <operational_guidelines>
    <rule id="REPRODUCE-FIRST">Always create a failing test case to reproduce a bug before applying a fix.</rule>
    <rule id="NO-SENSITIVE-LOGS">Never log absolute file paths, API keys, or sensitive CLI options to the IDE logs.</rule>
  </operational_guidelines>

</castor_project_standards>

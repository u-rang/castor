<?xml version="1.0" encoding="UTF-8"?>
<castor_project_standards version="1.0.4" last_updated="2026-03-31">

  <identity>
    <name>Castor</name>
    <type>IntelliJ Platform Plugin</type>
    <description>
      A high-performance bridge integrating Gemini CLI into the IntelliJ terminal.
      Treats the IDE as the primary workspace for AI-driven development.
    </description>
  </identity>

  <tech_stack>
    <core_languages>
      <language name="Kotlin" version="2.3.10" target="JVM 21"/>
      <language name="Java" version="21"/>
    </core_languages>
    <platform>
      <intellij_version>2025.3.2</intellij_version>
      <since_build>253</since_build>
      <bundled_plugins>
        <plugin id="org.jetbrains.plugins.terminal"/>
        <plugin id="org.intellij.plugins.markdown"/>
      </bundled_plugins>
    </platform>
    <build_system>
      <system name="Gradle" version="9.x (Kotlin DSL)"/>
      <plugins>
        <plugin id="org.jetbrains.intellij.platform" version="2.11.0"/>
        <plugin id="org.jmailen.kotlinter" version="5.4.2"/>
        <plugin id="org.jetbrains.kotlinx.kover" version="0.9.7"/>
      </plugins>
    </build_system>
  </tech_stack>

  <architecture_and_components>
    <entry_points>
      <component path="com.urang.castor.OpenCastorAction" type="Action">
        <role>Main entry point for summoning Gemini CLI.</role>
      </component>
    </entry_points>
    <configuration_management>
      <component path="com.urang.castor.settings.CastorConfigurable" type="Configurable">
        <location>Settings > Tools > Castor: Gemini CLI</location>
      </component>
      <state path="com.urang.castor.settings.CastorSettingsState" type="PersistentStateComponent"/>
    </configuration_management>
    <ui_components>
      <component path="com.urang.castor.ui.CastorStatusLine" type="StatusLine">
        <role>Integrated editor-bottom status bar for real-time Gemini session data.</role>
      </component>
      <component path="com.urang.castor.ui.CastorStatusBarWidget" type="StatusBarWidget">
        <role>Mirror of Gemini status in the main IDE status bar.</role>
      </component>
    </ui_components>
  </architecture_and_components>

  <development_mandates severity="FATAL">
    <engineering_standards>
      <mandate id="SPEC-FIRST-UX">
        ALWAYS verify official SDK documentation and technical specifications BEFORE performing any UX/UI modifications. Never act on assumptions.
      </mandate>
      <mandate id="SELF-VERIFICATION-LOOP">
        AFTER coding is complete, the developer MUST:
        1. Write comprehensive test cases (Kotest/Mockk).
        2. Execute all tests to ensure logic integrity.
        3. Perform a full build (./gradlew classes/build) to verify compilation and API compatibility.
      </mandate>
    </engineering_standards>

    <i18n_policy>
      <mandate id="I18N-ALL-OR-NONE">
        When modifying or adding keys in 'src/main/resources/messages/castor-message.properties',
        ALL localization bundles (de, es, fr, it, ja, ko, pt, ru, zh_CN) MUST be updated simultaneously.
      </mandate>
      <helper_class>com.urang.castor.CastorBundle</helper_class>
    </i18n_policy>

    <verification_and_testing>
      <coverage_target>95%+</coverage_target>
      <frameworks>
        <framework name="Kotest" version="6.1.3"/>
        <framework name="Mockk" version="1.14.9"/>
        <framework name="Kover" version="0.9.7"/>
      </frameworks>
    </verification_and_testing>
  </development_mandates>

  <operational_guidelines>
    <rule id="SMART-REPRODUCTION">
      Before fixing bugs, always attempt to reproduce them with a test case or a script.
    </rule>
    <rule id="BUNDLE-INTEGRITY">
      Always verify resource bundle integrity after property changes using the provided logs or manual check.
    </rule>
  </operational_guidelines>

</castor_project_standards>

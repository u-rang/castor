# ♊ Castor: The Gemini Twin for IDE

```text
   ______           __
  / ____/___ ______/ /_____  _____
 / /   / __ `/ ___/ __/ __ \/ ___/
/ /___/ /_/ (__  ) /_/ /_/ / /
\____/\__,_/____/\__/\____/_/
```

[![Build](https://img.shields.io/badge/Build-Passing-success?style=for-the-badge&logo=github)](https://github.com/u-rang/castor/actions)
[![Platform](https://img.shields.io/badge/Platform-IntelliJ-blue?style=for-the-badge&logo=intellij-idea)](https://plugins.jetbrains.com/plugin/29917-castor-the-gemini-twin-for-ide)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)
[![Geek Certified](https://img.shields.io/badge/Geek-Certified-7289da?style=for-the-badge)](https://github.com/u-rang)

> **"Because Alt-Tabbing is for Quitters."**

---

## ⚡ The Manifesto

**Your code lives in the IDE. Why on earth should your AI live in a browser?**

Every time you `Alt-Tab` to Chrome to ask Gemini a question, a stack frame in your brain gets garbage collected. More importantly, your **mental stack trace** gets flushed.

**Castor** brings the cerebral cortex of Gemini right into your IntelliJ terminal. It is not just a plugin; it is a hardware upgrade for your **Rubber Duck**, powered by a hyper-intelligent LLM core.

Stop context switching. Stay in the **Flow State**. Let Castor handle the heavy lifting.

---

## 🚀 Why You Need This (Geek Certified)

| Feature | Description |
| :--- | :--- |
| **🧠 Zero Context Switching** | Launches Gemini in a dedicated terminal tab. **Keep your mental RAM focused on the code.** |
| **📄 Prompt Injection** | Edit `GEMINI.md` in your project root. It's like whispering secrets to your AI before the battle. **Garbage in, garbage out? Not on our watch.** |
| **🎨 Aesthetics First** | Native support for **Catppuccin** themes. Because if your terminal doesn't match your editor theme, can you really call it "software engineering"? |
| **🌍 Polyglot Core** | Speaks your language. Python, Java, Kotlin, English, or Klingon. If it compiles, Castor understands it. |

---

## 🧪 Prerequisites (The Mana Potion)

It's dangerous to code alone! Take this.
**Castor** is the Wizard, but **Gemini CLI** is the source of power.

> ⚠️ **System Requirement:**
> You must have `gemini-cli` installed and accessible in your system `$PATH`.

```bash
# Verify your mana levels
$ gemini --version
```

*(If the terminal says "command not found", you are out of mana.)*

---

## ⚔️ Equip & Summon (Installation)

### Option A: The Artificer's Way (From Source)

For those who trust no binary they didn't compile themselves.

1. **Clone the Grimoire:**
   ```bash
   git clone [https://github.com/u-rang/castor.git](https://github.com/u-rang/castor)
   cd castor
   ```

2. **Forge the Artifact:**
   ```bash
   ./gradlew buildPlugin
   ```

3. **Equip the Loot:**
   - Locate the payload at `build/distributions/Castor-*.zip`.
   - Install via **Settings > Plugins > ⚙️ > Install Plugin from Disk...**

### Option B: The Easy Way (Marketplace)

1. Open IntelliJ IDEA.
2. Go to **Settings > Plugins > Marketplace**.
3. Search for **"Castor"** or [**Download from JetBrains Marketplace**](https://plugins.jetbrains.com/plugin/29917-castor-the-gemini-twin-for-ide).

---

## 🔮 The Summoning Ritual (Usage)

1. **Invoke the Spirit:**
   Click the **Castor Icon** in the status bar or navigate to:
   `Tools` > `Summon Gemini CLI`

2. **Fine-Tune the Spell:**
   Go to `Settings` > `Tools` > `Castor: Gemini CLI`.
   - Set your CLI path.
   - Choose your shell flavor (zsh, bash, fish).
   - Apply the **Catppuccin** theme for maximum visual harmony.

3. **Inject Context (The Lore):**
   Create a `GEMINI.md` file in your project root.

   ```markdown
   # GEMINI.md
   You are a Senior Kotlin Engineer obsessed with Clean Architecture.
   Refactor my messy code. Be ruthless.
   ```
   *Castor will feed this to the beast automatically.*

---

## 💻 Tech Stack (Under the Hood)

This project is forged in the fires of **Kotlin 2.x** and assembled with **Gradle 9.x**.

- **Core:** Kotlin 2.3.10 (Targeting JVM 21)
- **Platform:** IntelliJ SDK 2025.3.3
- **Testing:** JUnit 5, Kotest 6.x & MockK
- **Linter:** Kotlinter (Because style matters)

### Developer Commands

```bash
./gradlew runIde       # Spin up a sandboxed IntelliJ instance (Inception Style)
./gradlew test         # Run the gauntlet (Green bars = Dopamine)
./gradlew formatKotlin # Make it pretty (Kotlinter)
./gradlew verifyPlugin # Validate SDK compatibility
```

---

## 🤝 Contributing

**Join the Resistance.**
Pull requests are welcome. Please ensure your mana is full and you've run `./gradlew formatKotlin` and `./gradlew test` before submitting.

---

<div align="center">

*Built with ❤️ and too much coffee by [u-rang](https://github.com/u-rang)*

</div>

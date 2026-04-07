# Code Junko - Project Plan

## 📋 Overview

**Code Junko** is a mobile code editor app for Android that provides a lightweight VS Code-like experience for writing, editing, and running code in multiple programming languages.

### Key Features
- Multi-language code editor with syntax highlighting
- File management system (create, save, open, delete)
- Code execution (Python locally, API-based for others)
- Theme customization with color pickers
- Console output panel

---

## 🏗️ Project Structure

```
CodeJunko/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/codejunko/editor/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── MainActivity.kt           # File manager & main navigation
│   │   │   │   │   ├── EditorActivity.kt         # Code editor screen
│   │   │   │   │   ├── SettingsActivity.kt       # Settings & theme customization
│   │   │   │   │   └── viewmodel/
│   │   │   │   │       ├── MainViewModel.kt      # File operations ViewModel
│   │   │   │   │       ├── EditorViewModel.kt    # Editor state ViewModel
│   │   │   │   │       └── SettingsViewModel.kt  # Settings persistence ViewModel
│   │   │   │   ├── data/
│   │   │   │   │   ├── repository/
│   │   │   │   │   │   ├── FileRepository.kt     # File CRUD operations
│   │   │   │   │   │   └── SettingsRepository.kt # Settings storage
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── CodeFile.kt           # File data model
│   │   │   │   │   │   ├── Language.kt           # Language enum & config
│   │   │   │   │   │   └── EditorTheme.kt        # Theme configuration
│   │   │   │   │   └── local/
│   │   │   │   │       └── FileStorage.kt        # Internal storage handler
│   │   │   │   ├── domain/
│   │   │   │   │   └── usecase/
│   │   │   │   │       ├── ExecuteCodeUseCase.kt # Code execution logic
│   │   │   │   │       └── HighlightSyntaxUseCase.kt # Syntax highlighting
│   │   │   │   └── util/
│   │   │   │       ├── SyntaxHighlighter.kt      # Regex-based highlighting
│   │   │   │       ├── CodeExecutor.kt           # Execution engine
│   │   │   │       ├── LanguageDetector.kt       # File extension → language
│   │   │   │       └── ThemeManager.kt           # Theme application
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_main.xml         # File explorer layout
│   │   │   │   │   ├── activity_editor.xml       # Editor with console
│   │   │   │   │   ├── activity_settings.xml     # Settings UI
│   │   │   │   │   ├── item_file.xml             # File list item
│   │   │   │   │   ├── dialog_new_file.xml       # New file dialog
│   │   │   │   │   └── console_output.xml        # Console panel
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml                # Color definitions
│   │   │   │   │   ├── strings.xml               # String resources
│   │   │   │   │   ├── themes.xml                # App themes
│   │   │   │   │   └── attrs.xml                 # Custom attributes
│   │   │   │   ├── drawable/
│   │   │   │   │   ├── ic_file.xml               # File icon
│   │   │   │   │   ├── ic_folder.xml             # Folder icon
│   │   │   │   │   ├── ic_play.xml               # Run button icon
│   │   │   │   │   ├── ic_settings.xml           # Settings icon
│   │   │   │   │   ├── ic_add.xml                # Add icon
│   │   │   │   │   └── bg_console.xml            # Console background
│   │   │   │   ├── menu/
│   │   │   │   │   ├── menu_main.xml             # Main menu
│   │   │   │   │   ├── menu_editor.xml           # Editor menu
│   │   │   │   │   └── menu_file_context.xml     # File context menu
│   │   │   │   └── xml/
│   │   │   │       └── file_paths.xml            # File provider paths
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## 🔄 MVVM Flow

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│     View        │────▶│    ViewModel    │────▶│    Repository   │
│  (Activities)   │◀────│   (State/UI)    │◀────│   (Data Ops)    │
└─────────────────┘     └─────────────────┘     └─────────────────┘
        │                       │                       │
        ▼                       ▼                       ▼
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   LiveData      │     │    Use Cases    │     │    Storage      │
│   (Observables) │     │  (Business Log) │     │  (Files/Prefs)  │
└─────────────────┘     └─────────────────┘     └─────────────────┘
```

### Data Flow Description

1. **View Layer (Activities)**
   - Observes LiveData from ViewModel
   - Handles user interactions
   - Updates UI based on state changes

2. **ViewModel Layer**
   - Holds UI-related data
   - Processes user actions
   - Exposes LiveData for UI observation
   - Coordinates with Repository

3. **Repository Layer**
   - Abstracts data sources
   - Handles file operations
   - Manages settings persistence

4. **Use Case Layer (Domain)**
   - Contains business logic
   - Syntax highlighting algorithms
   - Code execution logic

5. **Data Layer**
   - File storage (internal storage)
   - SharedPreferences/DataStore for settings

---

## 📝 File List

### Kotlin Source Files

| File | Purpose |
|------|---------|
| `MainActivity.kt` | File explorer, file list, navigation |
| `EditorActivity.kt` | Code editor with highlighting & console |
| `SettingsActivity.kt` | Theme & preference settings |
| `MainViewModel.kt` | File list state, file operations |
| `EditorViewModel.kt` | Editor state, syntax highlighting |
| `SettingsViewModel.kt` | Theme settings, persistence |
| `FileRepository.kt` | File CRUD operations |
| `SettingsRepository.kt` | Settings read/write |
| `CodeFile.kt` | File data model |
| `Language.kt` | Language configuration enum |
| `EditorTheme.kt` | Theme data class |
| `FileStorage.kt` | Internal storage handler |
| `ExecuteCodeUseCase.kt` | Code execution logic |
| `HighlightSyntaxUseCase.kt` | Syntax highlighting logic |
| `SyntaxHighlighter.kt` | Regex-based highlighting |
| `CodeExecutor.kt` | Execution engine wrapper |
| `LanguageDetector.kt` | Extension to language mapping |
| `ThemeManager.kt` | Theme application utility |

### XML Layout Files

| File | Purpose |
|------|---------|
| `activity_main.xml` | Main screen with file list |
| `activity_editor.xml` | Editor with line numbers & console |
| `activity_settings.xml` | Settings screen |
| `item_file.xml` | File list item layout |
| `dialog_new_file.xml` | New file creation dialog |
| `console_output.xml` | Console output panel |

### Resource Files

| File | Purpose |
|------|---------|
| `colors.xml` | Color definitions |
| `strings.xml` | String resources |
| `themes.xml` | App theme definitions |
| `attrs.xml` | Custom XML attributes |
| `ic_file.xml` | File icon vector |
| `ic_folder.xml` | Folder icon vector |
| `ic_play.xml` | Run/play icon vector |
| `ic_settings.xml` | Settings icon vector |
| `ic_add.xml` | Add/plus icon vector |
| `menu_main.xml` | Main activity menu |
| `menu_editor.xml` | Editor activity menu |
| `menu_file_context.xml` | Context menu for files |

---

## 🎨 Editor Architecture

### Custom Code Editor Component

```
┌─────────────────────────────────────────────────────┐
│                    CodeEditorView                    │
├─────────────────────────────────────────────────────┤
│  LineNumbersView  │     CodeTextArea                 │
│                   │                                  │
│  1                │  fun main() {                    │
│  2                │      println("Hello")            │
│  3                │  }                               │
│  4                │                                  │
│  5                │  // Cursor position tracking     │
├───────────────────┴──────────────────────────────────┤
│                    ConsoleOutput                     │
│  > Output: Hello                                     │
│  > Process finished with exit code 0                 │
└─────────────────────────────────────────────────────┘
```

### Editor Components

1. **LineNumbersView**
   - Custom View drawing line numbers
   - Syncs scroll with editor
   - Highlights current line

2. **CodeTextArea**
   - Custom EditText with syntax highlighting
   - TextWatcher for real-time highlighting
   - Auto-indentation on new lines
   - Tab handling for indentation

3. **SyntaxHighlighter**
   - Regex-based pattern matching
   - Language-specific token patterns
   - SpannableString for color application
   - Debounced for performance

4. **ConsoleOutput**
   - Read-only TextView for output
   - Scrollable with auto-scroll to bottom
   - Color-coded output (stdout vs stderr)

---

## 🌐 Supported Languages Strategy

### Language Support Matrix

| Language | Extension | Syntax Highlighting | Execution |
|----------|-----------|---------------------|-----------|
| Java | `.java` | ✅ Full | ⚠️ Limited (compile check) |
| Kotlin | `.kt` | ✅ Full | ⚠️ Limited (compile check) |
| Python | `.py` | ✅ Full | ✅ Full (embedded) |
| JavaScript | `.js` | ✅ Full | ❌ API only |
| HTML | `.html` | ✅ Full | ❌ Preview only |
| CSS | `.css` | ✅ Full | ❌ N/A |
| C++ | `.cpp` | ✅ Full | ❌ API only |

### Execution Strategy

1. **Python** - Primary supported language
   - Use Chaquopy or similar for embedded Python
   - Execute code locally with full output capture

2. **Java/Kotlin** - Basic support
   - Syntax validation
   - Optional compilation check (if JDK available)

3. **JavaScript/HTML/CSS** - Preview mode
   - HTML preview in WebView
   - JS execution in WebView context

4. **Other Languages** - API fallback
   - Optional integration with Judge0 or similar
   - Cloud-based execution

### Syntax Highlighting Patterns

Each language has regex patterns for:
- **Keywords**: `if`, `else`, `for`, `while`, `fun`, `class`, etc.
- **Strings**: Double/single quoted strings
- **Comments**: Single-line (`//`, `#`) and multi-line (`/* */`)
- **Numbers**: Integer and floating-point literals
- **Annotations**: `@Override`, `@Deprecated`, etc.

---

## 📱 Screen Designs

### MainActivity (File Explorer)
```
┌─────────────────────────────────────┐
│ Code Junko              [Settings]  │
├─────────────────────────────────────┤
│ 📁 Internal Storage                 │
│                                     │
│ 📄 main.java                        │
│ 📄 script.py                        │
│ 📄 app.kt                           │
│ 📄 index.html                       │
│ 📄 styles.css                       │
│                                     │
│            [+] New File             │
└─────────────────────────────────────┘
```

### EditorActivity
```
┌─────────────────────────────────────┐
│ [<] main.py           [▶Run][⋮]     │
├─────────────────────────────────────┤
│ 1 │ def hello():                    │
│ 2 │     print("World")              │
│ 3 │                                 │
│ 4 │ hello()                         │
│ 5 │ _                               │
├─────────────────────────────────────┤
│ > Output:                           │
│ > World                             │
│ > Exit code: 0                      │
└─────────────────────────────────────┘
```

### SettingsActivity
```
┌─────────────────────────────────────┐
│ Settings                            │
├─────────────────────────────────────┤
│ Theme                               │
│   Background: [Color Picker]        │
│   Text: [Color Picker]              │
│                                     │
│ Editor                              │
│   Font Size: [16] +/-              │
│   Tab Size: [4] +/-                │
│   Current Line Highlight: [Toggle]  │
│                                     │
│ Syntax Colors                       │
│   Keywords: [Color Picker]          │
│   Strings: [Color Picker]           │
│   Comments: [Color Picker]          │
│                                     │
│           [Save] [Reset]            │
└─────────────────────────────────────┘
```

---

## 🚀 Implementation Order

1. **Phase 1**: Project setup & file management
2. **Phase 2**: Custom editor with line numbers
3. **Phase 3**: Syntax highlighting engine
4. **Phase 4**: Python execution
5. **Phase 5**: Theme system & settings
6. **Phase 6**: Polish & optional features

---

## 📦 Dependencies

```kotlin
// Build configuration
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    kotlin("kapt")
}

dependencies {
    // AndroidX Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.activity:activity-ktx:1.8.2")
    
    // DataStore for preferences
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // RecyclerView for file list
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Optional: Python execution
    // implementation("com.chaquo.python:gradle-plugin:14.0.2")
}
```

---

## ✅ Success Criteria

- [ ] File creation, saving, and deletion works reliably
- [ ] Syntax highlighting applies correctly for all supported languages
- [ ] Line numbers sync with editor scroll
- [ ] Python code executes and displays output
- [ ] Theme customization persists across app restarts
- [ ] Editor handles large files (1000+ lines) smoothly
- [ ] Auto-indentation works on new lines
- [ ] Console output is clear and readable
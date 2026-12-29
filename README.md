# Bus Santiago

Bus Santiago is an Android application that provides **real-time city bus arrival times** for Santiago de Compostela.  
It is a personal side-project, published on Google Play, built with **Clean Architecture**, **modularization**, and modern Android development practices.

<p>
<kbd>
<img src="./art/ApplicationVideo.gif" width="280" alt="Bus Santiago"/>
</kbd>
</p>

## 🚌 Finding a bus

- Search for a stop by name or number, or choose a stop from a line's list or map.
- Tap a map marker to preview the stop and open its arrival times. Pull down to refresh and check when the estimates were last updated.
- Save frequent stops as favorites. Swipe a favorite to remove it and tap **Deshacer** to undo.
- Add a home-screen widget to check arrivals for a saved stop.

After a successful download, the app can use locally stored lines, route details and stops when the network is unavailable. Arrival estimates still need a connection. The last update time tells you when the app fetched the estimates.

## 📐 Architecture Overview

The project is structured into **four modules**, each with a clear responsibility boundary.
It follows **MVVM**, Android Architecture Components, **coroutines**, and dependency injection with **Koin**.

<p>
<kbd>  
<img src="./art/app_architecture.png" width="540" alt="App Architecture"/>  
</kbd>
</p>

&nbsp;

### 🧱 Modules

#### **core**
Module responsible for **domain logic** and **data access**.  
It exposes only the models and interfaces located under `org.galio.bussantiago.core`.

Repositories, API clients and storage implementations stay internal. Room stores lines, line details and the stop search index. Favorites use a separate SQLite database.

---

#### **shared**
A set of **shared presentation utilities**, **extensions**, and **resources** used by both the `app` and the `widget` modules.  
Its goal is to avoid duplication and keep UI logic consistent.

---

#### **widget**
Contains all logic and layouts required for the **Android home-screen widget**, isolated from the main app to keep boundaries clean.

---

#### **app**
This module contains the **presentation layer**.  
It follows a **Fragment ↔ ViewModel** structure and uses:

- `LiveData` for lifecycle-aware state observation
- `UseCaseExecutor` to execute domain use cases inside a coroutine scope
- Android Navigation Component (single-activity setup)
- XML layouts with View Binding alongside Jetpack Compose screens for line information and service alerts

The `ViewModel` exposes UI state and handles business operations, while Fragments remain **thin observers**.

&nbsp;

## 🧩 Dependency & Version Management (Version Catalog)

The project uses **Gradle Version Catalog** with the file `gradle/libs.versions.toml`.

It centralizes:

- Library versions
- Plugin versions
- Dependency bundles
- Aliases for common imports

This improves maintainability and ensures consistent dependency upgrades across all modules.

&nbsp;

## 🧪 Tech Stack

- **Kotlin**
- Android Architecture Components (ViewModel, LiveData, Navigation)
- **Room** and **SQLite** for local persistence
- **Coroutines**
- **Koin** for dependency injection
- Clean modular architecture
- Widgets API
- Version Catalog with TOML
- Material Components and Jetpack Compose

&nbsp;

## 🎯 Project Goals

- Provide reliable real-time bus information for Santiago de Compostela
- Maintain a clean, scalable structure suitable for long-term personal development
- Serve as an open-source reference project for architectural clarity and modularization in a real production app

&nbsp;

## 🔧 Building the Project

Use JDK 21 and Android SDK 36. The app runs on Android 8.0 (API 26) and later.

From a fresh clone, copy the Maps configuration before syncing Gradle. The template values are enough to build locally. To display map tiles, follow the [Maps setup instructions](CONTRIBUTING.md#google-maps-configuration).

```bash
cp apikey.properties.template apikey.properties
./gradlew :app:assembleDevDebug
```

In Android Studio, select the `app` module and a debug build variant.

| Variant | Source of bus data |
| --- | --- |
| `devDebug` | Bundled [sample responses](core/src/dev/assets/mock) for UI development |
| `prodDebug` | The configured network API and local caches |

Both variants use the same application ID. Clear app storage on a test device when switching variants if you want a fresh cache. This also removes saved favorites.

&nbsp;

## 🤝 Contributing

Contributions are welcome!  
See the [contribution guide](CONTRIBUTING.md) for the following topics.

- Opening issues
- Coding style
- Module boundaries
- PR process

&nbsp;

## 📄 License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)**.  
See the [license](LICENSE) for full details.

&nbsp;

## 📎 Links

- **Google Play:** [Bus Santiago][bus-santiago]
- Architecture Components: [Documentation][architecture]
- Koin: [Documentation][koin]

[bus-santiago]: https://play.google.com/store/apps/details?id=org.galio.bussantiago&hl=es
[architecture]: https://developer.android.com/topic/libraries/architecture
[koin]: https://insert-koin.io/



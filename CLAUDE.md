# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Progr3ss is a habit planner/tracker university project consisting of:
- **Backend**: NestJS + PostgreSQL + Redis, deployed via Docker Compose (port 8080)
- **Android app**: Kotlin, single-Activity Navigation Component architecture

The backend (`src/`) is a fixed contract — do not modify it when working on Android tasks.

## Build commands

### Backend
```bash
# Start all services (backend + Postgres + Redis)
docker compose up -d --build

# View logs
docker compose logs -f backend

# Run tests
npm test
npm run test:e2e

# Lint / format
npm run lint
npm run format
```

### Android
All Android commands run from the `android/` directory:
```bash
# Debug build (Windows)
.\gradlew.bat assembleDebug

# Run a single connected test
.\gradlew.bat connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.progr3ss.habittracker.ExampleTest
```

Always run `.\gradlew.bat assembleDebug` and confirm it succeeds before reporting a task complete.

## Environment setup

Copy `.env.example` → `.env` before first run. Required variables:
```
PG_HOST=db  PG_PORT=5432  PG_USERNAME=user  PG_PASSWORD=password  PG_DATABASE=dbname
AT_SECRET=...  RT_SECRET=...  JWT_SECRET=...
REDIS_HOST=redis  REDIS_PORT=6379
```
Firebase and mail (Mailjet) integrations are optional — services run in no-op mode when their env vars are absent.

## Android architecture

**Package**: `com.progr3ss.habittracker`  
**Base URL**: picked at runtime in `RetrofitClient.kt`: `http://10.0.2.2:8080/` (emulator) or `http://localhost:8080/` (USB phone, needs `adb reverse tcp:8080 tcp:8080`; `start-dev.cmd` does this)

### Strict layer order
```
Fragment → ViewModel → Repository → ApiService (Retrofit)
```
- Fragments never call Retrofit directly.
- One `AndroidViewModel` per screen, instantiated with `by viewModels()`. No `ViewModelProvider.Factory`.
- Repositories take `Context` and hold `private val api = RetrofitClient.getInstance(context)`.

### Key files
| Path | Role |
|---|---|
| `data/local/SessionManager.kt` | SharedPreferences token storage (access + refresh) |
| `data/remote/RetrofitClient.kt` | Singleton Retrofit with `AuthInterceptor` + `LocalDateTimeAdapter` |
| `data/remote/AuthInterceptor.kt` | Automatically adds `Bearer` header to all requests |
| `data/model/AuthModels.kt` | Auth DTOs |
| `data/model/HabitAndScheduleModels.kt` | Habit, Schedule, Progress, Participant DTOs |
| `utils/LocalDateTimeAdapter.kt` | Gson adapter for `LocalDateTime` |
| `res/navigation/nav_graph.xml` | Navigation graph — all fragments and actions declared here |

### State pattern (LiveData only — no Flow/StateFlow)
```kotlin
private val _x = MutableLiveData<T>()
val x: LiveData<T> = _x
```
- One-shot operations use `LiveData<Result<T>>`, consumed with `result.onSuccess { }.onFailure { }`.
- Every screen exposes `isLoading: LiveData<Boolean>`; most also expose `errorMessage: LiveData<String?>` with a `clearError()`.
- Network calls: `viewModelScope.launch { try { ... } catch (e: Exception) { ... } }`. Never `GlobalScope`.

### Fragment boilerplate
```kotlin
private var _binding: FragmentXBinding? = null
private val binding get() = _binding!!
// inflate in onCreateView, null in onDestroyView
```
`onViewCreated` calls: `setupRecyclerView()` / `setupListeners()` / `setupObservers()` then the initial fetch.

Errors: `Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()` — no Snackbars.  
Navigation: `findNavController().navigate(R.id.action_...)` / `findNavController().popBackStack()`.

### Model conventions
- Plain `data class` with `@SerializedName("...")` on **every** property (even when name matches).
- Response DTOs: nullable properties with defaults (`val notes: String? = null`).
- `Long` for server IDs, `Int` for durations, `LocalDateTime` for timestamps parsed via `LocalDateTimeAdapter`.
- Dates sent to the server: ISO-8601 UTC strings (`2025-11-22T15:30:00.000Z`); date-only as `YYYY-MM-DD`.
- `204` responses declared as `Response<Unit>`.

### Layout conventions
- `TextInputLayout`/`TextInputEditText` for text, `Spinner`+`ArrayAdapter` for choices, `ProgressBar` for loading, `MaterialButton` for actions.
- ID prefixes: `tv`, `et`, `til`, `btn`, `rv`, `iv`, `pb`, `spinner`.
- File names: `fragment_<screen>.xml`, `item_<thing>.xml`.
- RecyclerViews: `ListAdapter` + nested `DiffCallback : DiffUtil.ItemCallback<T>()` + inner `ViewHolder` with `bind(item)`.
- **All user-facing strings in `res/values/strings.xml`** — no hardcoded strings in Kotlin or XML.

### Dependencies already present — do not add new ones
Retrofit + OkHttp + Gson, AndroidX Navigation (Safe Args), Lifecycle/ViewModel/LiveData, Coroutines, Material Components, ConstraintLayout. No Hilt, Dagger, Compose, Moshi, Coil/Glide, Room, or Flow.

## API contract summary

All authenticated endpoints receive `Bearer` token automatically via `AuthInterceptor`.

| Method + path | Purpose |
|---|---|
| `POST auth/local/signin` | Login |
| `POST auth/local/signup` | Register (multipart) |
| `POST auth/local/refresh` | Refresh tokens |
| `POST auth/local/logout` | Logout |
| `GET/PATCH profile` | User profile |
| `POST profile/upload-profile-image` | Multipart image upload |
| `GET habit/categories` | Habit categories |
| `GET habit`, `GET habit/user/{userId}` | List habits |
| `POST habit` | Create habit |
| `GET schedule/day?date=YYYY-MM-DD` | Day's schedules |
| `GET/PATCH/DELETE schedule/{id}` | Schedule CRUD |
| `POST schedule/custom` | One-off schedule |
| `POST schedule/recurring` | Recurring schedule |
| `POST schedule/recurring/weekdays` | Weekday-based recurring |
| `POST progress` | Log progress |

**Critical enums:**
- `repeatPattern`: `"none"` \| `"daily"` \| `"weekdays"` \| `"weekends"` (not `"weekly"` or `"monthly"`)
- `status`: `"Planned"` \| `"Completed"` \| `"Skipped"`

## Backend module structure

`src/` follows standard NestJS feature-module layout:
`auth/`, `habit/`, `schedule/`, `progress/`, `profile/`, `user/`, `firebase/`, `notification/`, `schedule-cron/`

Each module contains `controller`, `service`, `module`, `entities/`, and `dto/` subdirectories.

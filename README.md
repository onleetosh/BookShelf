# Project Overview & Objectives

For Project 2, you will architect and engineer BookShelf, a production-grade Android application integrating remote cloud networking, asynchronous JSON parsing, image disk caching, and offline-first local database persistence within a robust MVVM and Repository architecture.

By completing this project, you will demonstrate mastery of:

- Remote Networking (Retrofit 2): Configuring a type-safe HTTP client with suspend interface endpoints and Kotlinx Serialization to query public book catalogs.
- Asynchronous Image Caching (Coil): Downloading, caching, and rendering remote book cover images seamlessly in Jetpack Compose using AsyncImage.
- Local Data Persistence (Room Database): Implementing SQLite schemas with @Entity, @Dao, @Database, and the Single Source of Truth Repository pattern.
- Reactive Streams (Coroutines & Flow): Streaming real-time database updates to the UI via Kotlin Flow and managing asynchronous network states with a sealed UI state machine.
- ViewModel Unit Testing: Writing automated JUnit 4 unit tests verifying ViewModel state transitions using coroutine test dispatchers and mock repositories.
  

# BookShelf Functional Specifications (2 Screens / Navigation Tabs)

Screen 1: Book Search Screen (Cloud Network Integration)

- Search Controls: Contains an OutlinedTextField search query input and an execute Search icon button.
- Network State Machine Rendering:
  -- Idle: Displays an initial prompt inviting the user to search for titles or authors.
  -- Loading: Displays a centered CircularProgressIndicator while the network request is executing.
  -- Success: Renders search results in a LazyColumn. Each card displays:
    - Book Cover thumbnail loaded via Coil's AsyncImage with placeholder and error fallbacks.
    - Book Title and Author name.
    - An "Add to Library" action button that changes to an indicator (e.g. "Saved in Library") once persisted.
  -- Error: Displays an informative error banner with a "Retry" button if the device is offline or the endpoint fails.

Screen 2: My Library Screen (Offline-First Local Watchlist)

- Reactive Local Feed: Renders all books persisted in the local Room Database in a LazyColumn.
- Real-Time Stream Updates: Emits updates reactively using Room asynchronous Flow streams (saving or deleting a book reflects instantly on screen without manual page refreshes).
- Interactive Item Controls: Each saved book card displays:
  -- Book Cover, Title, and Author.
  -- Read Status Toggle: A checkbox or switch toggling between "Reading" and "Completed", updating the database row asynchronously.
  -- Delete Button: A trash icon removing the book entry from the Room database.
- Empty State: Displays placeholder guidance when no books are saved in the library.


# Technical & Architectural Constraints

1. Repository Architecture: Implement a standalone BookRepository mediating between the Room DAO and Retrofit API. ViewModels must NEVER interact with database DAOs or network clients directly.

2. Manual Dependency Injection: Instantiate your database, Retrofit client, and repository at the Application level or via a custom ViewModelProvider.Factory. Do NOT use Dagger-Hilt for Project 2 (manual constructor injection must be demonstrated).

3. Asynchronous Flows & Coroutines: Database mutations must use suspend functions on Dispatchers.IO. Database query streams must be returned as Flow<List<BookEntity>> and converted to StateFlow in ViewModels using .stateIn().

4. JSON Serialization: Use Kotlinx Serialization or Moshi to deserialize network responses safely.

5. Unit Testing Suite: You must provide a dedicated unit test class under src/test/ testing your ViewModel with a Fake Repository and StandardTestDispatcher / runTest.

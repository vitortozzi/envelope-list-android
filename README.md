# EnvelopeApp

A modern Android application for budget management using the "Envelope Budgeting" method. Built to demonstrate Clean Architecture and modern Jetpack Compose practices.

## 🚀 Features
- **Balance Tracking**: Manage your total available income.
- **Envelope Budgeting**: Create virtual envelopes for different categories (e.g., Groceries, Rent, Entertainment).
- **Funds Allocation**: Allocate money from your main balance to specific envelopes.
- **Expense Recording**: Subtract expenses directly from the corresponding envelope.
- **Modern UI**: Uses Material 3 Expressive components, including the new expandable Floating Action Button Menu.

## 🏗️ Architecture
The project is structured following **Clean Architecture** and **MVVM** principles to ensure scalability and testability:

- **Presentation Layer**: 
    - **Jetpack Compose** for a declarative UI.
    - **StateFlow** for lifecycle-aware state management.
    - **ViewModel** to handle UI logic and communicate with the domain layer.
- **Domain Layer**:
    - **Entities**: Core data models (e.g., `Envelope`).
    - **Use Cases**: Encapsulates specific business rules (e.g., `AddMoneyToEnvelopeUseCase`).
    - **Repository Interfaces**: Defines the contract for data operations.
- **Data Layer**:
    - **Repository Implementation**: Currently uses an in-memory data source with `MutableStateFlow` to provide reactive updates.

## 🛠️ Tech Stack
- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Design System**: [Material 3](https://m3.material.io/)
- **Asynchronous Flow**: [Kotlin Coroutines & Flow](https://kotlinlang.org/docs/flow.html)
- **Dependency Management**: [Gradle Version Catalog](https://developer.android.com/build/migrate-to-catalogs)

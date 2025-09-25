# Persistencia

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.10-blue.svg)](https://kotlinlang.org/)
[![Gradle](https://img.shields.io/badge/Gradle-9.0.0-green.svg)](https://gradle.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A Kotlin application demonstrating CRUD (Create, Read, Update, Delete) operations using Exposed ORM with SQLite database. This project serves as an example of implementing the Repository pattern for data persistence in Kotlin.

## Features

- **User Management**: Basic CRUD operations for User entities
- **Repository Pattern**: Clean separation of data access logic
- **SQLite Integration**: Lightweight database for demonstration
- **Exposed ORM**: Type-safe SQL DSL for Kotlin
- **Console Output**: Demonstrates all operations with printed results

## Prerequisites

- **Java Development Kit (JDK)**: Version 21 or higher
- **Gradle**: Version 7.0 or higher (or use the included Gradle Wrapper)

## Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/persistencia.git
   cd persistencia
   ```

2. **Build the project**:
   ```bash
   ./gradlew build
   ```

## Usage

Run the application to see CRUD operations in action:

```bash
./gradlew run
```

The application will:
1. Connect to a SQLite database (`data.db`)
2. Create the users table
3. Perform the following operations:
   - Create two users (Alice and Bob)
   - Read all users
   - Read a specific user by ID
   - Update a user's information
   - Delete a user
   - Display remaining users

All operations are logged to the console with clear output.

## Project Structure

```
persistencia/
├── app/
│   ├── build.gradle.kts          # Application build configuration
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/
│   │   │   │   └── org/example/
│   │   │   │       ├── App.kt                    # Main application entry point
│   │   │   │       ├── model/
│   │   │   │       │   └── User.kt               # User data model
│   │   │   │       ├── persistence/
│   │   │   │       │   └── UsersTable.kt         # Database table definition
│   │   │   │       └── repository/
│   │   │   │           ├── UserRepository.kt     # Repository interface
│   │   │   │           └── UserRepositoryImpl.kt # Repository implementation
│   │   │   └── resources/                        # Application resources
│   │   └── test/                                 # Unit tests
│   └── data.db                                   # SQLite database file
├── gradle/
│   └── libs.versions.toml        # Dependency versions
├── gradle.properties             # Gradle configuration
├── gradlew                       # Gradle wrapper script (Unix)
├── gradlew.bat                   # Gradle wrapper script (Windows)
├── settings.gradle.kts           # Project settings
└── README.md                     # This file
```

## Technologies Used

- **Kotlin**: Programming language
- **Exposed**: ORM framework for Kotlin
- **SQLite**: Embedded database
- **Gradle**: Build tool
- **JUnit 5**: Testing framework
- **SLF4J**: Logging facade

## Testing

Run the tests using:

```bash
./gradlew test
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [Exposed](https://github.com/JetBrains/Exposed) - Kotlin SQL framework
- [SQLite](https://www.sqlite.org/) - Self-contained database engine
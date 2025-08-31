# Kotlin Dynamic Repository

- This repository contains the coursework assignments for the **Repository Pattern implementation in Kotlin**, evolving from reflection-based repositories to dynamically generated ones, and finally to lazy query execution.
- Done with two group mates.
- 
## 📂 Structure

- **Assignment 1 – RepositoryReflect (Reflection-based)**
  - Implemented using **Kotlin Reflection API**
  - Provides automatic CRUD operations on domain objects (`getById`, `getAll`, `update`, `deleteById`)
  - Unit tests with PostgreSQL running in Docker
  - Includes **micro-benchmarking** comparing reflection vs ad-hoc repositories

- **Assignment 2 – Dynamic Repository (Bytecode Generation)**
  - Uses the **Class-File API (Java 22)** to dynamically generate repository classes at runtime
  - Avoids reflection for object instantiation, improving performance
  - Maintains compatibility with the original `Repository` interface
  - Extended benchmarks comparing:
    - Baseline (manual JDBC)
    - Reflection
    - Dynamic (bytecode-generated)

- **Assignment 3 – Lazy Query Execution**
  - Adds support for **incrementally built queries** via `findAll()`
  - Introduces the `Queryable<T>` interface supporting:
    - `whereEquals`  
    - `orderBy`  
    - Lazy evaluation using `Sequence`
  - Queries only execute when iterated, reflecting the latest DB state
  - Ensures proper resource management (`PreparedStatement`, `ResultSet` auto-closing)

## 🚀 Technologies

- **Kotlin**
- **Java 22** (Class-File API)
- **PostgreSQL**
- **Docker / Docker Compose** (for test DB setup)
- **Gradle (Kotlin DSL)**
- **JMH** for micro-benchmarking

## 📊 Performance

- Reflection-based repositories are ~3× slower than hand-written JDBC
- Dynamic repositories close the gap, achieving performance closer to the baseline
- Benchmarks cover entities with associations and enums

## 🧪 Tests

- Unit tests for each assignment using real PostgreSQL
- Parameterized tests cover both **reflective** and **dynamic** implementations
- Custom domain model with:
  - At least 2 associations
  - At least 2 enums

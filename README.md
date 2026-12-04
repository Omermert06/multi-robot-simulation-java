# Multi-Robot Simulation (Java OOP)

An object-oriented multi-robot cargo delivery simulation built in Java (**"Gezegen Postacıları" / Planetary Couriers**). Multiple robots with distinct mechanical chassis execute a shared sequence of commands across a 2D terrain grid to reach delivery ramps while managing energy and terrain-specific constraints.

## Architecture & Design Highlights

This project focuses on clean, extensible Object-Oriented Programming (OOP) design rather than hard-coded procedural logic:

- **Composition over Inheritance (`Robot` – `Govde`):** A single `Robot` class manages state (position, direction, energy, status) and delegates mechanical capabilities to an abstract `Govde` (chassis) reference.
- **Capability-Based Polymorphism:** Terrain rules query capabilities (`ucabilirmi()`, `kayabilirmi()`, `atlayabilirmi()`, `yuzebilirmi()`) instead of using `instanceof` or type-code `switch` statements.
- **Command Design Pattern:** Movement and rotation are encapsulated as objects (`IleriKomutu`, `SagaKomutu`, `SolaKomutu`) extending an abstract `Komut` base class.
- **Encapsulation & Centralized Constants:** All robot state transitions occur through controlled methods, and all energy costs are defined in a single `Sabitler` class.
- **Strict Input Validation:** Map and command parsers (`HaritaOkuyucu`, `KomutOkuyucu`) use standard Java I/O (`BufferedReader`, `FileReader`) and throw a custom `DosyaFormatiException` with the exact file name and line number on malformed input.
- **Open/Closed Extensibility:** A custom `YuzenGovde` (`YUZEN`) chassis and `DerinSu` (`D`) terrain were added without modifying any existing chassis or terrain classes.

## Chassis & Terrain Types

### Robot Chassis (`Govde`)
| Chassis | Code | Special Capability |
| :--- | :---: | :--- |
| **PaletliGovde** | `PALETLI` | Standard movement (no special capability) |
| **KizakliGovde** | `KIZAKLI` | Slides across consecutive ice tiles (`I`) in a single move |
| **HavaliGovde** | `HAVALI` | Flies over methane lakes (`~`) and deep water (`D`); blown off course by dust storms (`T`) |
| **SicrayanGovde** | `SICRAYAN` | Jumps over cratered rocks (`K`) when the landing tile is valid |
| **YuzenGovde** *(Custom)* | `YUZEN` | Swims across deep water (`D`) |

### Terrain Grid (`Zemin`)
| Symbol | Terrain | Description |
| :---: | :--- | :--- |
| `.` | `DuzZemin` | Flat ground (1 energy) |
| `T` | `TozFirtinasi` | Dust storm (2 energy; interrupts flying robots) |
| `K` | `KraterliKaya` | Cratered rock (jumpable by `SICRAYAN`) |
| `~` | `MetanGolu` | Methane lake (passable only by flying robots) |
| `I` | `BuzKabugu` | Ice crust (`KIZAKLI` slides until ice ends) |
| `D` | `DerinSu` *(Custom)* | Deep water (passable by `YUZEN` and `HAVALI`) |
| `X` | `Engel` | Impassable obstacle |
| `H` | `TeslimRampa` | Delivery ramp (completes delivery and removes robot from grid) |

## Project Structure

```text
multi-robot-simulation-java/
├── src/
│   └── main/java/com/mycompany/prolab_project/
│       └── PROLAB_PROJECT.java
├── pom.xml
├── harita.txt
├── komutlar.txt
└── <project-report>.pdf
```

## How to Build & Run

The program takes the map file and command file paths as command-line arguments and writes the simulation results to standard output.

### Using Maven
```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.mycompany.prolab_project.PROLAB_PROJECT" -Dexec.args="harita.txt komutlar.txt"
```

### Using `javac` / `java`
```bash
javac -d target/classes src/main/java/com/mycompany/prolab_project/PROLAB_PROJECT.java
java -cp target/classes com.mycompany.prolab_project.PROLAB_PROJECT harita.txt komutlar.txt
```

## Reference Test Results

Tested on the $12 \times 8$ reference map with 20 initial energy per robot:

| Command Sequence | Delivered (`TESLIM`) | Remaining Energy (`KALAN_ENERJI`) |
| :--- | :---: | :---: |
| `ILERI 11` | 2 | 43 |
| `ILERI 6`, `SAG`, `ILERI 2`, `SOL`, `ILERI 11` | 3 | 33 |
| `SOL`, `ILERI 1`, `SAG`, `ILERI 11` | 4 | 26 |

### Sample Output (`ILERI 11`)
```text
ROBOT 1 KIZAKLI KONUM 11 0 YON E ENERJI 6 DURUM TESLIM
ROBOT 2 PALETLI KONUM 6 2 YON E ENERJI 9 DURUM AKTIF
ROBOT 3 HAVALI KONUM 11 4 YON E ENERJI 9 DURUM TESLIM
ROBOT 4 SICRAYAN KONUM 1 6 YON E ENERJI 19 DURUM AKTIF
TESLIM 2
KALAN_ENERJI 43
```

## Documentation

A 4-page **IEEE-format project report** (including the UML class diagram, design rationale, and experimental results) is included in this repository.

## Author

**Ömer Mert Göksu** — Department of Computer Engineering, Kocaeli University
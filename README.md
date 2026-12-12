# Urban Wildlife Rescue Coordination System

Java application for coordinating wildlife rescue incidents (Object Oriented Development coursework).

## Structure
- `src/wildliferescue/model` - entity classes, enums, interface
- `src/wildliferescue/service` - managers and helpers (added later)
- `src/wildliferescue/exception` - custom exceptions
- `data/` - CSV files
- `docs/` - UML diagrams

## Build and run
```
mkdir out
javac -d out $(find src -name "*.java")
java -cp out wildliferescue.Main
```
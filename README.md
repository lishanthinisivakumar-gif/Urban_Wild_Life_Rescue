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
## Tests
```
mkdir -p out-test
javac -d out-test -cp junit-platform-console-standalone.jar $(find src test -name "*.java")
java -jar junit-platform-console-standalone.jar -cp out-test --scan-classpath

```
Manual test cases: `docs/TESTING.md`.
````

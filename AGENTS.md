# AGENTS.md

## Build/Test Commands
- **Build all**: `mvn clean compile`
- **Run unit tests**: `mvn test` 
- **Run integration tests**: `mvn verify`
- **Run all tests**: `mvn clean test verify`
- **Run single test**: `mvn test -Dtest=ClassName#methodName`

## Code Style Guidelines
- **Package structure**: Domain-driven design with `domain`, `rest`, `service`, `store` layers
- **Imports**: Group by type (java.*, org.*, com.*, io.*), no wildcard imports
- **Naming**: CamelCase for classes, camelCase for methods/variables, UPPER_SNAKE_CASE for constants
- **Annotations**: Use Lombok (@Getter, @Setter, @Builder, @AllArgsConstructor) for boilerplate
- **Error handling**: Custom exceptions in `exception` packages, use RuntimeException for validation
- **Testing**: JUnit 5 with MockMvc, use Spy/Stub pattern for test doubles, arrange-act-assert structure
- **Dependencies**: Constructor injection only, no field injection
- **DTOs**: Separate request/response DTOs in `dto` packages, use Builder pattern
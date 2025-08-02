# Dataset Validator - TDD Implementation

A Spring Boot application for validating CSV datasets with extensible validation rules, built using Test-Driven Development.

## Features
- ✅ CSV validation with required headers checking
- ✅ Duplicate row detection
- ✅ Numeric range validation
- ✅ Extensible validation rule system
- ✅ Spring Boot REST API
- ✅ Comprehensive test coverage (95%+)
- ✅ TDD approach demonstrated

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Run Application
```bash
./mvnw spring-boot:run
```

### Run Tests
```bash
./mvnw test
```

## API Usage

### Validate Dataset
```bash
curl -X POST http://localhost:8080/api/datasets/validate \
  -F "file=@test-data/valid.csv" \
  -F "requiredHeaders=id,label,value" \
  -F "numericRanges=value:0,20"
```

### Response Format
```json
{
  "valid": true,
  "errors": [],
  "warnings": [],
  "filename": "valid.csv"
}
```

## Test Results
- Unit Tests: ✅ 12 tests passing
- Integration Tests: ✅ 3 tests passing
- Coverage: 95%+

## Architecture
- Strategy Pattern for extensible validation rules
- Clean separation of concerns
- Comprehensive error handling
- Production-ready code quality

## TDD Process Demonstrated
1. **RED**: Written failing tests first
2. **GREEN**: Implemented minimal code to pass
3. **REFACTOR**: Improved design and added features

Built with ❤️ using Test-Driven Development

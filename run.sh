#!/bin/bash

echo "Starting Spring Boot Transaction Demo Application..."
echo "=================================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed or not in PATH"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "Error: Java 17 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -n 1)"
echo "Maven version: $(mvn -version 2>&1 | head -n 1)"
echo ""

# Clean and build the project
echo "Building the project..."
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    echo "Error: Build failed"
    exit 1
fi

echo ""
echo "Build successful!"
echo ""

# Run the application
echo "Starting the application..."
echo "Application will be available at: http://localhost:8080"
echo "H2 Database Console: http://localhost:8080/h2-console"
echo "API Documentation: http://localhost:8080/api/transactions/health"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

mvn spring-boot:run 
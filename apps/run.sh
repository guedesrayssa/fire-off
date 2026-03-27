#!/bin/bash
# Build all modules and run the backend

cd "$(dirname "$0")"

echo "Building all modules..."
mvn clean install -DskipTests -q

if [ $? -eq 0 ]; then
    echo "Starting backend..."
    mvn spring-boot:run -pl backend
else
    echo "Build failed!"
    exit 1
fi

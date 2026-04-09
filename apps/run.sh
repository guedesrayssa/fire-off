#!/bin/bash
# Build all modules and run the backend

cd "$(dirname "$0")"

echo "Building all modules..."
mvn clean install -DskipTests -q

if [ $? -eq 0 ]; then
    echo "Starting backend..."
    mvn -f backend/pom.xml spring-boot:run -Dmaven.test.skip=true
else
    echo "Build failed!"
    exit 1
fi

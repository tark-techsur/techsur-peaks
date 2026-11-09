
#!/usr/bin/env bash
set -e

# Navigate to the directory containing this script
cd "$(dirname "$0")"

# Check for local environment configuration
if [ ! -f .env ]; then
    echo "Error: .env file not found."
    exit 1
fi

# Load environment variables from .env
set -a
source .env
set +a

# Start Spring Boot
echo "Starting TechSur Tracks backend..."
./mvnw spring-boot:run

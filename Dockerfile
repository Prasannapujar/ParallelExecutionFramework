# Use OpenJDK 11 as base image
FROM openjdk:11-jre-slim

# Set working directory
WORKDIR /app

# Install Maven
RUN apt-get update && \
    apt-get install -y maven curl && \
    rm -rf /var/lib/apt/lists/*

# Copy project files
COPY pom.xml .
COPY src ./src

# Download dependencies
RUN mvn dependency:resolve

# Set environment variables
ENV BROWSER=chrome
ENV EXECUTION_TYPE=grid
ENV SELENIUM_HUB_URL=http://selenium-hub:4444/wd/hub

# Create reports directory
RUN mkdir -p /app/target/cucumber-reports

# Default command to run tests
CMD ["mvn", "test", "-Dexecution.type=grid", "-Dselenium.hub.url=http://selenium-hub:4444/wd/hub"]
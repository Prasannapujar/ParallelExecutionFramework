#!/bin/bash

# Test Automation Framework Execution Scripts

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_banner() {
    echo -e "${BLUE}"
    echo "=================================="
    echo "   Test Automation Framework"
    echo "=================================="
    echo -e "${NC}"
}

# Function to run local tests
run_local_tests() {
    echo -e "${GREEN}Running tests locally...${NC}"
    mvn clean test -Dexecution.type=local -Dbrowser=chrome
}

# Function to run tests on Grid
run_grid_tests() {
    echo -e "${GREEN}Running tests on Selenium Grid...${NC}"

    # Check if Docker is running
    if ! docker info >/dev/null 2>&1; then
        echo -e "${RED}Docker is not running. Please start Docker first.${NC}"
        exit 1
    fi

    # Start Selenium Grid
    echo -e "${YELLOW}Starting Selenium Grid...${NC}"
    docker-compose up -d

    # Wait for Grid to be ready
    echo -e "${YELLOW}Waiting for Selenium Grid to be ready...${NC}"
    sleep 30

    # Check Grid status
    if curl -f http://localhost:4444/wd/hub/status >/dev/null 2>&1; then
        echo -e "${GREEN}Selenium Grid is ready!${NC}"

        # Run tests
        mvn clean test -Dexecution.type=grid -Dselenium.hub.url=http://localhost:4444/wd/hub

        # Generate reports
        mvn cucumber-reporting:generate

        echo -e "${GREEN}Tests completed! Check reports in target/cucumber-reports/${NC}"
    else
        echo -e "${RED}Selenium Grid failed to start!${NC}"
        exit 1
    fi
}

# Function to run smoke tests only
run_smoke_tests() {
    echo -e "${GREEN}Running smoke tests...${NC}"
    mvn clean test -Dcucumber.filter.tags="@Smoke" -Dexecution.type=local
}

# Function to run regression tests only
run_regression_tests() {
    echo -e "${GREEN}Running regression tests...${NC}"
    mvn clean test -Dcucumber.filter.tags="@Regression" -Dexecution.type=local
}

# Function to run API tests only
run_api_tests() {
    echo -e "${GREEN}Running API tests...${NC}"
    mvn clean test -Dcucumber.filter.tags="@API"
}

# Function to run UI tests only
run_ui_tests() {
    echo -e "${GREEN}Running UI tests...${NC}"
    mvn clean test -Dcucumber.filter.tags="@UI" -Dexecution.type=local
}

# Function to stop Grid
stop_grid() {
    echo -e "${YELLOW}Stopping Selenium Grid...${NC}"
    docker-compose down
    echo -e "${GREEN}Selenium Grid stopped!${NC}"
}

# Function to clean up
cleanup() {
    echo -e "${YELLOW}Cleaning up...${NC}"
    mvn clean
    docker-compose down
    echo -e "${GREEN}Cleanup completed!${NC}"
}

# Function to generate reports
generate_reports() {
    echo -e "${GREEN}Generating Cucumber reports...${NC}"
    mvn cucumber-reporting:generate
    echo -e "${GREEN}Reports generated in target/cucumber-reports/${NC}"
}

# Function to run parallel tests
run_parallel_tests() {
    echo -e "${GREEN}Running tests in parallel...${NC}"
    mvn clean test -Dparallel=methods -DthreadCount=3
}

# Main menu
show_menu() {
    echo -e "${BLUE}Select an option:${NC}"
    echo "1. Run Local Tests"
    echo "2. Run Grid Tests"
    echo "3. Run Smoke Tests"
    echo "4. Run Regression Tests"
    echo "5. Run API Tests Only"
    echo "6. Run UI Tests Only"
    echo "7. Run Parallel Tests"
    echo "8. Generate Reports"
    echo "9. Stop Grid"
    echo "10. Cleanup"
    echo "11. Exit"
    echo
}

# Main execution
main() {
    print_banner

    if [ $# -eq 0 ]; then
        # Interactive mode
        while true; do
            show_menu
            read -p "Enter your choice (1-11): " choice

            case $choice in
                1)
                    run_local_tests
                    ;;
                2)
                    run_grid_tests
                    ;;
                3)
                    run_smoke_tests
                    ;;
                4)
                    run_regression_tests
                    ;;
                5)
                    run_api_tests
                    ;;
                6)
                    run_ui_tests
                    ;;
                7)
                    run_parallel_tests
                    ;;
                8)
                    generate_reports
                    ;;
                9)
                    stop_grid
                    ;;
                10)
                    cleanup
                    ;;
                11)
                    echo -e "${GREEN}Goodbye!${NC}"
                    exit 0
                    ;;
                *)
                    echo -e "${RED}Invalid option. Please try again.${NC}"
                    ;;
            esac
            echo
            read -p "Press Enter to continue..."
            clear
            print_banner
        done
    else
        # Command line mode
        case $1 in
            "local")
                run_local_tests
                ;;
            "grid")
                run_grid_tests
                ;;
            "smoke")
                run_smoke_tests
                ;;
            "regression")
                run_regression_tests
                ;;
            "api")
                run_api_tests
                ;;
            "ui")
                run_ui_tests
                ;;
            "parallel")
                run_parallel_tests
                ;;
            "reports")
                generate_reports
                ;;
            "stop")
                stop_grid
                ;;
            "clean")
                cleanup
                ;;
            *)
                echo -e "${RED}Usage: $0 [local|grid|smoke|regression|api|ui|parallel|reports|stop|clean]${NC}"
                echo -e "${YELLOW}Or run without parameters for interactive mode${NC}"
                exit 1
                ;;
        esac
    fi
}

# Run main function
main "$@"
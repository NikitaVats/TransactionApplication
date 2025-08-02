#!/bin/bash

# Spring Boot Transaction Demo API Test Script
# This script demonstrates how to use the transaction demo API

BASE_URL="http://localhost:8080/api/transactions"

echo "Spring Boot Transaction Demo API Test"
echo "===================================="
echo ""

# Function to make API calls and display results
make_request() {
    local method=$1
    local endpoint=$2
    local data=$3
    
    echo "Making $method request to: $BASE_URL$endpoint"
    if [ ! -z "$data" ]; then
        echo "Data: $data"
    fi
    echo "Response:"
    
    if [ "$method" = "GET" ]; then
        curl -s "$BASE_URL$endpoint" | jq '.' 2>/dev/null || curl -s "$BASE_URL$endpoint"
    elif [ "$method" = "POST" ]; then
        curl -s -X POST -H "Content-Type: application/json" -d "$data" "$BASE_URL$endpoint" | jq '.' 2>/dev/null || curl -s -X POST -H "Content-Type: application/json" -d "$data" "$BASE_URL$endpoint"
    elif [ "$method" = "PUT" ]; then
        curl -s -X PUT -H "Content-Type: application/json" -d "$data" "$BASE_URL$endpoint" | jq '.' 2>/dev/null || curl -s -X PUT -H "Content-Type: application/json" -d "$data" "$BASE_URL$endpoint"
    fi
    echo ""
    echo "----------------------------------------"
    echo ""
}

# Wait for user input
wait_for_user() {
    echo "Press Enter to continue..."
    read
}

# Check if application is running
echo "Checking if application is running..."
if ! curl -s "$BASE_URL/health" > /dev/null; then
    echo "Error: Application is not running. Please start the application first."
    echo "Run: ./run.sh"
    exit 1
fi

echo "Application is running!"
echo ""

# 1. Setup test data
echo "1. Setting up test data..."
make_request "POST" "/setup" ""
wait_for_user

# 2. Get all accounts
echo "2. Getting all accounts..."
make_request "GET" "/accounts" ""
wait_for_user

# 3. Test different isolation levels
echo "3. Testing transaction isolation levels..."

echo "3.1 Read Uncommitted..."
make_request "GET" "/isolation/read-uncommitted/ACC001" ""
wait_for_user

echo "3.2 Read Committed..."
make_request "GET" "/isolation/read-committed/ACC001" ""
wait_for_user

echo "3.3 Repeatable Read..."
make_request "GET" "/isolation/repeatable-read/ACC001" ""
wait_for_user

echo "3.4 Serializable..."
make_request "GET" "/isolation/serializable/ACC001" ""
wait_for_user

# 4. Test money transfers
echo "4. Testing money transfers..."

echo "4.1 Pessimistic Lock Transfer..."
make_request "POST" "/transfer/pessimistic" '{"fromAccount":"ACC001","toAccount":"ACC002","amount":100.00}'
wait_for_user

echo "4.2 Optimistic Lock Transfer..."
make_request "POST" "/transfer/optimistic" '{"fromAccount":"ACC002","toAccount":"ACC003","amount":50.00}'
wait_for_user

# 5. Test concurrency demos
echo "5. Testing concurrency demos..."

echo "5.1 Starting Dirty Read Demo..."
make_request "POST" "/demo/dirty-read/ACC001" ""
echo "Note: Check application logs for detailed output"
wait_for_user

echo "5.2 Starting Non-repeatable Read Demo..."
make_request "POST" "/demo/non-repeatable-read/ACC001" ""
echo "Note: Check application logs for detailed output"
wait_for_user

echo "5.3 Starting Phantom Read Demo..."
make_request "POST" "/demo/phantom-read" ""
echo "Note: Check application logs for detailed output"
wait_for_user

# 6. Test account management
echo "6. Testing account management..."

echo "6.1 Getting account details..."
make_request "GET" "/accounts/ACC001" ""
wait_for_user

echo "6.2 Updating account balance..."
make_request "PUT" "/accounts/ACC001/balance" '{"balance":2000.00}'
wait_for_user

echo "6.3 Getting updated account details..."
make_request "GET" "/accounts/ACC001" ""
wait_for_user

# 7. Health check
echo "7. Health check..."
make_request "GET" "/health" ""

echo "API demonstration completed!"
echo ""
echo "For more detailed testing, you can:"
echo "1. Open http://localhost:8080 in your browser for the web interface"
echo "2. Access H2 console at http://localhost:8080/h2-console"
echo "3. Check application logs for detailed transaction information"
echo ""
echo "To test concurrent scenarios:"
echo "1. Start multiple terminal sessions"
echo "2. Run this script in parallel"
echo "3. Observe how different isolation levels handle concurrency" 
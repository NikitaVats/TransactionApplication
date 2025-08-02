# Spring Boot Transaction Isolation Levels Demo

This Spring Boot application demonstrates different transaction isolation levels in RDBMS and various concurrency scenarios. It provides a practical way to understand how different isolation levels affect data consistency and concurrency.

## Features

### Transaction Isolation Levels
- **READ UNCOMMITTED**: Lowest isolation level, allows dirty reads
- **READ COMMITTED**: Default isolation level, prevents dirty reads
- **REPEATABLE READ**: Prevents non-repeatable reads
- **SERIALIZABLE**: Highest isolation level, prevents phantom reads

### Concurrency Scenarios
- **Dirty Read Demo**: Demonstrates reading uncommitted data
- **Non-repeatable Read Demo**: Shows how data can change between reads
- **Phantom Read Demo**: Demonstrates new rows appearing in result sets
- **Pessimistic Locking**: Uses database-level locks for concurrency control
- **Optimistic Locking**: Uses version-based concurrency control

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Getting Started

### 1. Build the Application
```bash
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Access H2 Database Console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## API Endpoints

### Setup and Basic Operations

#### Create Test Data
```bash
POST /api/transactions/setup
```
Creates three test accounts with initial balances.

#### Get All Accounts
```bash
GET /api/transactions/accounts
```
Returns all accounts in the system.

#### Get Account by Number
```bash
GET /api/transactions/accounts/{accountNumber}
```
Returns a specific account by account number.

### Transaction Isolation Level Demonstrations

#### Read Uncommitted
```bash
GET /api/transactions/isolation/read-uncommitted/{accountNumber}
```
Demonstrates the lowest isolation level where dirty reads are possible.

#### Read Committed
```bash
GET /api/transactions/isolation/read-committed/{accountNumber}
```
Demonstrates the default isolation level that prevents dirty reads.

#### Repeatable Read
```bash
GET /api/transactions/isolation/repeatable-read/{accountNumber}
```
Demonstrates isolation level that prevents non-repeatable reads.

#### Serializable
```bash
GET /api/transactions/isolation/serializable/{accountNumber}
```
Demonstrates the highest isolation level that prevents phantom reads.

### Concurrency Demonstrations

#### Pessimistic Lock Transfer
```bash
POST /api/transactions/transfer/pessimistic
Content-Type: application/json

{
  "fromAccount": "ACC001",
  "toAccount": "ACC002",
  "amount": 100.00
}
```
Demonstrates money transfer using pessimistic locking.

#### Optimistic Lock Transfer
```bash
POST /api/transactions/transfer/optimistic
Content-Type: application/json

{
  "fromAccount": "ACC001",
  "toAccount": "ACC002",
  "amount": 100.00
}
```
Demonstrates money transfer using optimistic locking.

#### Dirty Read Demo
```bash
POST /api/transactions/demo/dirty-read/{accountNumber}
```
Starts a demo that shows dirty read behavior.

#### Non-repeatable Read Demo
```bash
POST /api/transactions/demo/non-repeatable-read/{accountNumber}
```
Starts a demo that shows non-repeatable read behavior.

#### Phantom Read Demo
```bash
POST /api/transactions/demo/phantom-read
```
Starts a demo that shows phantom read behavior.

### Account Management

#### Update Account Balance
```bash
PUT /api/transactions/accounts/{accountNumber}/balance
Content-Type: application/json

{
  "balance": 1500.00
}
```
Updates the balance of a specific account.

#### Health Check
```bash
GET /api/transactions/health
```
Returns the health status of the application.

## Understanding Transaction Isolation Levels

### 1. READ UNCOMMITTED
- **Description**: Lowest isolation level
- **Characteristics**: 
  - Allows dirty reads
  - No locks are acquired
  - Highest concurrency, lowest consistency
- **Use Cases**: Reporting, analytics where exact consistency isn't critical

### 2. READ COMMITTED
- **Description**: Default isolation level in most databases
- **Characteristics**:
  - Prevents dirty reads
  - Acquires shared locks during reads
  - Releases locks after transaction
- **Use Cases**: Most business applications

### 3. REPEATABLE READ
- **Description**: Prevents non-repeatable reads
- **Characteristics**:
  - Holds locks until transaction ends
  - Prevents other transactions from modifying read data
  - May still allow phantom reads
- **Use Cases**: Financial applications, inventory management

### 4. SERIALIZABLE
- **Description**: Highest isolation level
- **Characteristics**:
  - Prevents all concurrency anomalies
  - Highest consistency, lowest concurrency
  - May cause deadlocks
- **Use Cases**: Critical financial transactions, audit trails

## Concurrency Anomalies

### 1. Dirty Read
- **Definition**: Reading uncommitted data from another transaction
- **Example**: Transaction A reads data modified by Transaction B before B commits
- **Prevention**: READ COMMITTED or higher

### 2. Non-repeatable Read
- **Definition**: Data changes between reads within the same transaction
- **Example**: Transaction A reads a row, Transaction B modifies it, Transaction A reads it again and gets different data
- **Prevention**: REPEATABLE READ or higher

### 3. Phantom Read
- **Definition**: New rows appear in result sets between reads
- **Example**: Transaction A reads a range of rows, Transaction B inserts a new row in that range, Transaction A reads again and sees the new row
- **Prevention**: SERIALIZABLE

## Locking Strategies

### Pessimistic Locking
- **Description**: Assumes conflicts will occur and prevents them proactively
- **Implementation**: Uses database locks (SELECT FOR UPDATE)
- **Advantages**: Prevents conflicts, predictable behavior
- **Disadvantages**: Can cause deadlocks, reduces concurrency

### Optimistic Locking
- **Description**: Assumes conflicts are rare and handles them when they occur
- **Implementation**: Uses version numbers or timestamps
- **Advantages**: Better concurrency, no deadlocks
- **Disadvantages**: May require retry logic, less predictable

## Testing Scenarios

### Scenario 1: Dirty Read Demonstration
1. Start the application
2. Create test data: `POST /api/transactions/setup`
3. Start dirty read demo: `POST /api/transactions/demo/dirty-read/ACC001`
4. In another terminal, update the balance: `PUT /api/transactions/accounts/ACC001/balance`
5. Observe the logs to see the dirty read behavior

### Scenario 2: Concurrent Transfers
1. Start the application
2. Create test data: `POST /api/transactions/setup`
3. Make concurrent transfer requests using different isolation levels
4. Observe how different isolation levels handle concurrent access

### Scenario 3: Locking Comparison
1. Start the application
2. Create test data: `POST /api/transactions/setup`
3. Make concurrent transfer requests using pessimistic vs optimistic locking
4. Observe the differences in behavior and performance

## Monitoring and Logging

The application includes comprehensive logging for transaction operations:
- SQL queries are logged with parameters
- Transaction boundaries are clearly marked
- Isolation levels are logged for each operation
- Lock acquisition and release are tracked

## Configuration

Key configuration options in `application.properties`:
- Database connection settings
- JPA configuration
- Logging levels
- H2 console settings

## Troubleshooting

### Common Issues

1. **Port Already in Use**: Change the port in `application.properties`
2. **Database Connection Issues**: Check H2 console settings
3. **Transaction Timeouts**: Adjust timeout settings in the configuration

### Debug Mode

Enable debug logging by adding to `application.properties`:
```properties
logging.level.com.example.transactiondemo=DEBUG
```

## Contributing

Feel free to contribute to this project by:
- Adding new transaction scenarios
- Improving documentation
- Adding more comprehensive tests
- Enhancing the demo features

## License

This project is open source and available under the MIT License. 
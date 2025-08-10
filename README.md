# Back Account Application


This project uses Docker Compose to set up a multi-container environment consisting of:

1. PostgreSQL database (postgres-db)
2. pgAdmin database admin tool (postgres-admin)
3. Bank Account Spring Boot Application (account-app)

### Features
1. Endpoints
   * Create Account(POST: /api/accounts): Accepts (AccountRequest), customerName and accountAlias
   * Find Account by accountId(GET: /api/accounts/{id})
   * Find Account by customerName(GET: /api/accounts/customer?customerName={accountNumber})
   * Find account by accountId(GET)
2. Get Saving Bank Account
3. Database : PostgreSQL
   * Table: bank_account_db
   * Fields: id, account_number, customer_name, account_alias
4. Validation and Error handling
5. Testing

## Response Account Data Model
* id : Primary key
* accountNumber : Auto-generated UUID string
* customerName
* accountAlias

## Request Account Data Model
* customerName : Mandatory, non-empty
* accountAlias : non-empty, 5-30 characters, Must not contain offensive words

## Run application
1. Docker compose : docker-compose-up --build
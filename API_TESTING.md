# Finance Tracker API Testing Guide

## 🚀 Application URLs

- **Main API**: `http://localhost:8080/api`
- **Swagger UI**: `http://localhost:8080/api/swagger-ui.html`
- **H2 Database Console**: `http://localhost:8080/api/h2-console`
- **API Docs**: `http://localhost:8080/api/v3/api-docs`

## 🔐 Authentication Flow

### 1. Register a New User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john.doe@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### 2. Login and Get JWT Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "johndoe",
    "password": "password123"
  }'
```

Response will include a JWT token:
```json
{
  "success": true,
  "message": "Login successful!",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "type": "Bearer",
    "user": { ... }
  }
}
```

### 3. Use JWT Token for Authenticated Requests
```bash
# Replace YOUR_JWT_TOKEN with the actual token from login
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 📊 Core API Operations

### Categories
```bash
# Get all categories
curl -X GET http://localhost:8080/api/categories \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get expense categories only
curl -X GET http://localhost:8080/api/categories/type/EXPENSE \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Transactions
```bash
# Create a new expense transaction
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 50.00,
    "description": "Lunch at restaurant",
    "transactionDate": "2025-08-14",
    "type": "EXPENSE",
    "categoryId": 8,
    "notes": "Business lunch with client"
  }'

# Get all transactions with pagination
curl -X GET "http://localhost:8080/api/transactions?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Search transactions with filters
curl -X GET "http://localhost:8080/api/transactions/search?type=EXPENSE&startDate=2025-08-01&endDate=2025-08-31" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get transaction summary
curl -X GET http://localhost:8080/api/transactions/summary \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Budgets
```bash
# Create a budget for Food category
curl -X POST http://localhost:8080/api/budgets \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500.00,
    "budgetMonth": "2025-08",
    "categoryId": 8,
    "alertsEnabled": true,
    "alertThreshold": 0.8
  }'

# Get all budgets
curl -X GET http://localhost:8080/api/budgets \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get budget summary
curl -X GET http://localhost:8080/api/budgets/summary \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Analytics
```bash
# Get monthly summary
curl -X GET http://localhost:8080/api/transactions/analytics/monthly \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get category-wise spending analysis
curl -X GET "http://localhost:8080/api/transactions/analytics/categories?type=EXPENSE&startDate=2025-08-01&endDate=2025-08-31" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🗃️ Database Access

### H2 Console
1. Go to: `http://localhost:8080/api/h2-console`
2. Use these settings:
   - **JDBC URL**: `jdbc:h2:mem:financedb`
   - **Username**: `sa`
   - **Password**: `password`
3. Click "Connect"

### Default Categories
The application comes with 21 pre-loaded categories:
- **7 Income Categories**: Salary, Freelance, Investment, Business, Rental, Gift, Other Income
- **14 Expense Categories**: Food & Dining, Transportation, Shopping, Entertainment, Bills & Utilities, Healthcare, Education, Travel, Home & Garden, Personal Care, Fitness, Insurance, Taxes, Other Expenses

## 🎯 Testing Workflow

1. **Start Application**: `mvn spring-boot:run`
2. **Register User**: Create account via `/auth/register`
3. **Login**: Get JWT token via `/auth/login`
4. **Add Transactions**: Create income/expense transactions
5. **Set Budgets**: Create monthly budgets for expense categories
6. **View Analytics**: Check spending patterns and summaries
7. **Test Search**: Use filters to find specific transactions

## 📈 Features Demonstrated

- ✅ JWT Authentication & Authorization
- ✅ User Registration & Login
- ✅ CRUD Operations for Transactions
- ✅ Budget Management with Alerts
- ✅ Advanced Search & Filtering
- ✅ Financial Analytics & Summaries
- ✅ Category-based Organization
- ✅ Data Validation & Error Handling
- ✅ API Documentation (Swagger)
- ✅ Database Integration (H2)

## 🔧 Development Notes

- Default categories are automatically loaded on startup
- All monetary values use BigDecimal for precision
- Transactions are validated against category types
- Budget alerts trigger at configurable thresholds
- Comprehensive error handling with meaningful messages
- Full API documentation available via Swagger UI

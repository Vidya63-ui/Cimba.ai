# API Documentation

This document provides detailed information about all API endpoints available in the Smart Customer Support Chatbot.

## Base URL

```
http://localhost:8080/api
```

## Authentication

Currently, the API does not require authentication. In production, consider implementing API key or JWT-based authentication.

## Chat Endpoints

### 1. Send Query to Chatbot

**Endpoint:** `POST /chat/query`

**Description:** Send a user query and receive an AI-generated response based on relevant FAQs.

**Request Body:**
```json
{
  "userQuery": "How do I reset my password?",
  "userId": "user123",
  "conversationHistory": []
}
```

**Request Parameters:**
- `userQuery` (string, required): The user's question or message
- `userId` (string, optional): Identifier for the user (default: "anonymous")
- `conversationHistory` (array, optional): Previous messages in the conversation

**Response (Success):**
```json
{
  "response": "To reset your password, click on the 'Forgot Password' link on the login page. Enter your email address and follow the instructions sent to your inbox.",
  "retrievedFAQs": [
    "How do I reset my password?",
    "What is your support email?"
  ],
  "conversationId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "success",
  "timestamp": 1702150000000
}
```

**Response (Error):**
```json
{
  "response": "I apologize, but an error occurred while processing your request. Please try again.",
  "retrievedFAQs": null,
  "conversationId": null,
  "status": "error",
  "timestamp": 1702150000000
}
```

**Status Codes:**
- `200 OK`: Request processed successfully
- `500 Internal Server Error`: Server error occurred

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{
    "userQuery": "How do I reset my password?",
    "userId": "user123",
    "conversationHistory": []
  }'
```

### 2. Health Check

**Endpoint:** `GET /chat/health`

**Description:** Verify that the chat service is running.

**Response:**
```
Chatbot service is running
```

**Status Codes:**
- `200 OK`: Service is running

**Example cURL:**
```bash
curl http://localhost:8080/api/chat/health
```

## FAQ Management Endpoints

### 3. Get All FAQs

**Endpoint:** `GET /faqs`

**Description:** Retrieve all FAQ documents from the database.

**Response:**
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "question": "What are your hours of operation?",
    "answer": "We are open Monday to Friday from 9 AM to 6 PM, and Saturday from 10 AM to 4 PM. We are closed on Sundays.",
    "category": "General"
  },
  {
    "id": "507f1f77bcf86cd799439012",
    "question": "How do I reset my password?",
    "answer": "To reset your password, click on the 'Forgot Password' link on the login page...",
    "category": "Account"
  }
]
```

**Status Codes:**
- `200 OK`: FAQs retrieved successfully

**Example cURL:**
```bash
curl http://localhost:8080/api/faqs
```

### 4. Get FAQ by ID

**Endpoint:** `GET /faqs/{id}`

**Description:** Retrieve a specific FAQ by its ID.

**Path Parameters:**
- `id` (string, required): The MongoDB document ID

**Response:**
```json
{
  "id": "507f1f77bcf86cd799439011",
  "question": "What are your hours of operation?",
  "answer": "We are open Monday to Friday from 9 AM to 6 PM, and Saturday from 10 AM to 4 PM. We are closed on Sundays.",
  "category": "General"
}
```

**Status Codes:**
- `200 OK`: FAQ found
- `404 Not Found`: FAQ not found

**Example cURL:**
```bash
curl http://localhost:8080/api/faqs/507f1f77bcf86cd799439011
```

### 5. Create FAQ

**Endpoint:** `POST /faqs`

**Description:** Create a new FAQ document.

**Request Body:**
```json
{
  "question": "What is your return policy?",
  "answer": "We offer a 30-day money-back guarantee on all products. Items must be unused and in original packaging.",
  "category": "Returns"
}
```

**Request Parameters:**
- `question` (string, required): The FAQ question
- `answer` (string, required): The FAQ answer
- `category` (string, required): The category classification

**Response:**
```json
{
  "id": "507f1f77bcf86cd799439013",
  "question": "What is your return policy?",
  "answer": "We offer a 30-day money-back guarantee on all products. Items must be unused and in original packaging.",
  "category": "Returns"
}
```

**Status Codes:**
- `201 Created`: FAQ created successfully
- `400 Bad Request`: Invalid request body

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/faqs \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is your return policy?",
    "answer": "We offer a 30-day money-back guarantee...",
    "category": "Returns"
  }'
```

### 6. Update FAQ

**Endpoint:** `PUT /faqs/{id}`

**Description:** Update an existing FAQ document.

**Path Parameters:**
- `id` (string, required): The FAQ ID

**Request Body:**
```json
{
  "question": "What is your updated return policy?",
  "answer": "We now offer a 60-day money-back guarantee...",
  "category": "Returns"
}
```

**Response:**
```json
{
  "id": "507f1f77bcf86cd799439011",
  "question": "What is your updated return policy?",
  "answer": "We now offer a 60-day money-back guarantee...",
  "category": "Returns"
}
```

**Status Codes:**
- `200 OK`: FAQ updated successfully
- `404 Not Found`: FAQ not found

**Example cURL:**
```bash
curl -X PUT http://localhost:8080/api/faqs/507f1f77bcf86cd799439011 \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is your updated return policy?",
    "answer": "We now offer a 60-day money-back guarantee...",
    "category": "Returns"
  }'
```

### 7. Delete FAQ

**Endpoint:** `DELETE /faqs/{id}`

**Description:** Delete a FAQ document.

**Path Parameters:**
- `id` (string, required): The FAQ ID

**Response:** No content (empty response body)

**Status Codes:**
- `204 No Content`: FAQ deleted successfully
- `404 Not Found`: FAQ not found

**Example cURL:**
```bash
curl -X DELETE http://localhost:8080/api/faqs/507f1f77bcf86cd799439011
```

### 8. Search FAQs

**Endpoint:** `GET /faqs/search`

**Description:** Search FAQs by keyword.

**Query Parameters:**
- `keyword` (string, required): Search term

**Response:**
```json
[
  {
    "id": "507f1f77bcf86cd799439012",
    "question": "How do I reset my password?",
    "answer": "To reset your password, click on the 'Forgot Password' link...",
    "category": "Account"
  }
]
```

**Status Codes:**
- `200 OK`: Search completed

**Example cURL:**
```bash
curl 'http://localhost:8080/api/faqs/search?keyword=password'
```

### 9. Get FAQs by Category

**Endpoint:** `GET /faqs/category/{category}`

**Description:** Retrieve all FAQs in a specific category.

**Path Parameters:**
- `category` (string, required): The category name

**Response:**
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "question": "What are your hours of operation?",
    "answer": "We are open Monday to Friday from 9 AM to 6 PM...",
    "category": "General"
  }
]
```

**Status Codes:**
- `200 OK`: FAQs retrieved successfully

**Example cURL:**
```bash
curl http://localhost:8080/api/faqs/category/General
```

### 10. Initialize Sample FAQs

**Endpoint:** `POST /faqs/init-samples`

**Description:** Create sample FAQ documents for testing (only creates if no FAQs exist).

**Response:**
```
Sample FAQs initialized successfully
```

**Status Codes:**
- `200 OK`: Sample FAQs initialized

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/faqs/init-samples
```

## Error Handling

### Error Response Format

All error responses follow this format:

```json
{
  "timestamp": "2024-01-01T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request parameters",
  "path": "/api/faqs"
}
```

### Common Error Codes

| Code | Message | Solution |
|------|---------|----------|
| 400 | Bad Request | Check request body and parameters |
| 404 | Not Found | Verify the resource ID exists |
| 500 | Internal Server Error | Check server logs |
| 503 | Service Unavailable | Verify MongoDB and LLM service connectivity |

## Rate Limiting

Currently, no rate limiting is implemented. In production, consider adding:
- Per-user rate limits (e.g., 100 requests/minute)
- Per-IP rate limits
- Burst allowances for batch operations

## CORS Configuration

The API accepts requests from:
- `http://localhost:5173` (development frontend)
- `http://localhost:3000` (alternative frontend port)

In production, update `CorsConfig.java` with your domain.

## Performance Considerations

- **Chat Query**: Average response time ~3-5 seconds (depends on LLM API)
- **FAQ Retrieval**: <100ms for small databases
- **FAQ Search**: <200ms for full-text search
- **Maximum Query Length**: No hard limit (recommended: <2000 characters)
- **Maximum FAQs**: Tested with up to 10,000 documents

## Example Workflows

### Workflow 1: Initialize and Query

```bash
# 1. Initialize sample FAQs
curl -X POST http://localhost:8080/api/faqs/init-samples

# 2. Send a query
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{
    "userQuery": "What are your hours?",
    "userId": "user1"
  }'

# 3. View retrieved FAQs
curl http://localhost:8080/api/faqs
```

### Workflow 2: Add Custom FAQ and Query

```bash
# 1. Add a custom FAQ
curl -X POST http://localhost:8080/api/faqs \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Do you offer bulk discounts?",
    "answer": "Yes, we offer 10% off for orders over $1000.",
    "category": "Pricing"
  }'

# 2. Query about it
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"userQuery": "Do you have bulk discounts?"}'
```

### Workflow 3: Search and Update

```bash
# 1. Search for FAQs
curl 'http://localhost:8080/api/faqs/search?keyword=discount'

# 2. Update a specific FAQ (replace {id} with actual ID)
curl -X PUT http://localhost:8080/api/faqs/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Do you offer bulk discounts?",
    "answer": "Yes, we offer 15% off for orders over $1000.",
    "category": "Pricing"
  }'
```

## Postman Collection

You can import this as a Postman collection for easier API testing:

[Link to Postman collection JSON - create this for production]

## API Versioning

Current API version: `v1`

Future versions will use:
- `GET /api/v2/chat/query`
- `GET /api/v2/faqs`

Old versions will be deprecated with 6-month notice.

## Status Page

Monitor API status at: [Add link to status page if available]

---

For more information, see [README.md](./README.md) or [SETUP_GUIDE.md](./SETUP_GUIDE.md)

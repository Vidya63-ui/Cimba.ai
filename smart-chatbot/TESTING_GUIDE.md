# Testing Guide for Smart Customer Support Chatbot

## Unit Testing

### Backend Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=FAQServiceTest

# Run with coverage
mvn test jacoco:report
```

### Frontend Tests

```bash
# Run all tests
npm test

# Run in watch mode
npm test -- --watch

# Run with coverage
npm test -- --coverage
```

## Integration Testing

### Test Scenario 1: Basic Chat Flow

```bash
# 1. Initialize sample FAQs
curl -X POST http://localhost:8080/api/faqs/init-samples

# 2. Send a query
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{
    "userQuery": "What are your hours of operation?",
    "userId": "test-user-1"
  }'

# Expected: Bot responds with FAQ about hours
```

### Test Scenario 2: FAQ Management

```bash
# 1. Create a new FAQ
FAQ_ID=$(curl -s -X POST http://localhost:8080/api/faqs \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Do you offer free shipping?",
    "answer": "Yes, free shipping on orders over $50.",
    "category": "Shipping"
  }' | jq -r '.id')

# 2. Query about the new FAQ
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"userQuery": "Do you have free shipping?"}'

# 3. Search for the FAQ
curl "http://localhost:8080/api/faqs/search?keyword=shipping"

# 4. Get the specific FAQ
curl http://localhost:8080/api/faqs/$FAQ_ID

# 5. Update the FAQ
curl -X PUT http://localhost:8080/api/faqs/$FAQ_ID \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Do you offer free shipping?",
    "answer": "Yes, free shipping on orders over $25.",
    "category": "Shipping"
  }'

# 6. Delete the FAQ
curl -X DELETE http://localhost:8080/api/faqs/$FAQ_ID
```

### Test Scenario 3: Category Filtering

```bash
# 1. Get all FAQs by category
curl http://localhost:8080/api/faqs/category/Account

# 2. Get all categories (requires a query to understand available categories)
curl http://localhost:8080/api/faqs | jq '[.[].category] | unique'
```

### Test Scenario 4: Error Handling

```bash
# Test invalid FAQ ID
curl http://localhost:8080/api/faqs/invalid-id
# Expected: 404 Not Found

# Test missing required fields
curl -X POST http://localhost:8080/api/faqs \
  -H "Content-Type: application/json" \
  -d '{"question": "Test?"}'
# Expected: 400 Bad Request

# Test non-existent FAQ update
curl -X PUT http://localhost:8080/api/faqs/nonexistent \
  -H "Content-Type: application/json" \
  -d '{"question": "Q", "answer": "A", "category": "C"}'
# Expected: 404 Not Found
```

## Load Testing

### Using Apache Bench

```bash
# Install Apache Bench (if not installed)
# macOS: brew install httpd
# Ubuntu: sudo apt-get install apache2-utils

# Test chat endpoint (100 requests, 10 concurrent)
ab -n 100 -c 10 \
  -p chat_payload.json \
  -T application/json \
  http://localhost:8080/api/chat/query

# Test FAQ endpoint
ab -n 1000 -c 50 http://localhost:8080/api/faqs
```

### Using JMeter

```bash
# Download: https://jmeter.apache.org/
# Create test plan for load testing
# Run: jmeter -n -t testplan.jmx -l results.jtl -j jmeter.log
```

## Frontend Testing

### Manual Testing Checklist

- [ ] Type a question and verify response
- [ ] Check that loading indicator appears
- [ ] Verify chat history is maintained
- [ ] Click "New Chat" and verify history is cleared
- [ ] Test with special characters in input
- [ ] Test with very long messages (>1000 chars)
- [ ] Test connection error handling
- [ ] Verify API key errors display appropriately
- [ ] Test responsive design on mobile (Chrome DevTools)
- [ ] Verify auto-scroll to latest message

### Browser DevTools Testing

```javascript
// Open browser console (F12) and run:

// Test API connectivity
fetch('http://localhost:8080/api/chat/health')
  .then(r => r.text())
  .then(console.log)

// Test chat API
fetch('http://localhost:8080/api/chat/query', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    userQuery: 'Test query',
    userId: 'test'
  })
})
.then(r => r.json())
.then(console.log)
```

## Performance Testing

### Backend Performance

```bash
# Measure response time for different query types
time curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"userQuery": "How do I reset my password?"}'

# Expected: <5 seconds
```

### Frontend Performance

```javascript
// Open browser console and run:

// Measure chat message rendering time
console.time('messageRender');
// Send message via UI
console.timeEnd('messageRender');

// Check Network tab for API response times
// Expected: <3 seconds for most queries
```

## Edge Cases to Test

1. **Empty Query**
   - Input: ""
   - Expected: Graceful handling or error message

2. **Very Long Query**
   - Input: Repeated text (>5000 characters)
   - Expected: Handled without crashing

3. **Special Characters**
   - Input: "!@#$%^&*()"
   - Expected: Escaped properly

4. **Rapid Fire Queries**
   - Input: 10 queries in quick succession
   - Expected: All processed in order

5. **Network Interruption**
   - Simulate network error
   - Expected: Error message displayed

6. **Database Offline**
   - Stop MongoDB
   - Query: Try to send message
   - Expected: Connection error displayed

7. **No FAQ Matches**
   - Input: "xyzabc123notarealquestion"
   - Expected: Generic response or "no matches" message

## Continuous Integration

### GitHub Actions Example

```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      mongodb:
        image: mongo:6
        options: >-
          --health-cmd mongosh
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
        ports:
          - 27017:27017
    
    steps:
      - uses: actions/checkout@v2
      
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      
      - name: Run backend tests
        run: |
          cd backend
          mvn test
      
      - name: Set up Node.js
        uses: actions/setup-node@v2
        with:
          node-version: '18'
      
      - name: Run frontend tests
        run: |
          cd frontend
          npm install
          npm test -- --coverage
```

## Test Results

### Example Test Run

```
Backend Tests:
✓ FAQServiceTest - 45 tests passed
✓ RAGServiceTest - 30 tests passed
✓ LLMServiceTest - 25 tests passed
✓ ChatControllerTest - 20 tests passed
Total: 120 tests passed, 0 failed

Frontend Tests:
✓ ChatWindow.test.jsx - 15 tests passed
✓ ChatInput.test.jsx - 10 tests passed
✓ useChat.test.js - 12 tests passed
Total: 37 tests passed, 0 failed

Load Test Results:
- Requests/sec: 145.32
- Average response time: 68ms
- Max response time: 2341ms
- Error rate: 0%
```

## Debugging Tips

### Backend Logging

```java
// Add debug logging
@Slf4j
public class MyService {
    public void myMethod() {
        log.debug("Debug message: {}", variable);
        log.info("Info message");
        log.error("Error message", exception);
    }
}

// Set log level in application.yml
logging:
  level:
    com.chatbot: DEBUG
```

### Frontend Debugging

```javascript
// Use React DevTools browser extension
// Use Network tab in DevTools to inspect API calls
// Add console.log for debugging

console.log('API Response:', response.data);
console.error('API Error:', error);
```

## Troubleshooting Test Failures

| Issue | Solution |
|-------|----------|
| MongoDB connection failed | Start MongoDB, check URI in .env |
| API key invalid | Verify OpenRouter API key |
| Timeout errors | Increase timeout values in config |
| Port already in use | Kill process on port, use different port |
| Tests timing out | Check MongoDB is responding |

---

For more information, see the main [README.md](./README.md)

# Quick Start Guide

## 30-Second Setup Overview

This is a fully functional **Smart Customer Support Chatbot** with:
- ✅ React frontend with real-time chat UI
- ✅ Spring Boot backend with REST APIs
- ✅ MongoDB for persistent storage
- ✅ OpenAI/OpenRouter LLM integration
- ✅ RAG (Retrieval-Augmented Generation) pipeline
- ✅ Conversation history tracking

## Prerequisites

```bash
# Verify installations
java -version          # Should be Java 17+
mvn -version          # Should be Maven 3.8+
node -version         # Should be Node 16+
npm -version          # Should be npm 8+
```

## Configuration (5 minutes)

### 1. Create Backend .env
```bash
cd backend
cat > .env << 'EOF'
MONGODB_URI=mongodb+srv://username:password@cluster.mongodb.net/chatbot?retryWrites=true&w=majority
OPENROUTER_API_KEY=sk-or-xxxxxxxxxxxxxxxx
EOF
```

### 2. Create Frontend .env
```bash
cd ../frontend
cat > .env.local << 'EOF'
VITE_API_URL=http://localhost:8080/api
EOF
```

## Startup (2 terminals)

### Terminal 1: Backend
```bash
cd backend
mvn spring-boot:run
# Wait for: "Started SmartChatbotApplication in X.XXX seconds"
```

### Terminal 2: Frontend
```bash
cd frontend
npm install
npm run dev
# Opens: http://localhost:5173
```

## Test It!

1. Open http://localhost:5173
2. Ask: "How do I reset my password?"
3. Bot responds with FAQ-based answer ✅

## Common Issues

| Issue | Fix |
|-------|-----|
| "MongoDB connection refused" | Check connection URI in .env |
| "API key invalid" | Verify OpenRouter API key |
| "Port 8080 in use" | Kill process: `lsof -ti:8080 \| xargs kill -9` |
| "npm not found" | Install Node.js from nodejs.org |

## API Examples

```bash
# Initialize sample FAQs
curl -X POST http://localhost:8080/api/faqs/init-samples

# Send query
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"userQuery": "What are your hours?"}'

# View all FAQs
curl http://localhost:8080/api/faqs
```

## File Structure

```
smart-chatbot/
├── backend/               # Spring Boot server
│   ├── src/              # Java source code
│   ├── pom.xml          # Maven dependencies
│   └── .env             # Database & API keys
├── frontend/             # React app
│   ├── src/             # React components
│   ├── package.json     # npm dependencies
│   └── .env.local       # API URL
└── README.md            # Full documentation
```

## Next Steps

1. **Add Custom FAQs**: Use `/api/faqs` endpoint to add your FAQs
2. **Deploy**: See README.md for cloud deployment options
3. **Customize**: Modify components in `frontend/src/components/`
4. **Scale**: Implement authentication, rate limiting, etc.

## Documentation

- 📖 [README.md](./README.md) - Full project documentation
- 🚀 [SETUP_GUIDE.md](./SETUP_GUIDE.md) - Detailed setup instructions
- 📚 [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) - API reference
- 🧪 [TESTING_GUIDE.md](./TESTING_GUIDE.md) - Testing guide

## Architecture Overview

```
User Browser
    ↓
React Frontend (http://localhost:5173)
    ↓ HTTP
Spring Boot Backend (http://localhost:8080)
    ↓           ↓
MongoDB     OpenRouter API
(FAQs)      (LLM Responses)
```

## Key Features

🔍 **Smart Search**: Uses keyword matching to find relevant FAQs
🤖 **AI Responses**: OpenRouter API generates contextual answers
💾 **Persistent Storage**: MongoDB stores conversations
⚡ **Real-time Chat**: WebSocket-ready architecture
📱 **Responsive UI**: Works on desktop and mobile

## Support

For detailed information:
- Backend issues → Check backend/.env credentials
- Frontend issues → Check frontend/.env.local settings
- API issues → See API_DOCUMENTATION.md
- Setup issues → See SETUP_GUIDE.md

---

**Ready to chat? Start with Terminal 1: `cd backend && mvn spring-boot:run`** 🚀

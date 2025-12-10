# Setup Guide for Smart Customer Support Chatbot

This guide will walk you through setting up the entire application step by step.

## Prerequisites Checklist

Before you begin, ensure you have:

- [ ] Java 17+ installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] Node.js 16+ and npm installed (`node -v` and `npm -v`)
- [ ] Git installed (`git --version`)
- [ ] A MongoDB Atlas account (free tier)
- [ ] An OpenRouter.ai API key

## Step 1: MongoDB Atlas Setup

### 1.1 Create MongoDB Atlas Account
1. Go to [MongoDB Atlas](https://www.mongodb.com/cloud/atlas)
2. Click "Sign Up for Free"
3. Create an account with your email

### 1.2 Create a Cluster
1. Click "Create a Deployment"
2. Select "M0 FREE" tier
3. Select your preferred cloud provider and region
4. Click "Create Deployment"
5. Wait 2-3 minutes for cluster creation

### 1.3 Create Database User
1. Go to "Database Access"
2. Click "Add New Database User"
3. Choose "Password" for authentication
4. Enter username (e.g., `chatbot_user`) and password
5. Click "Add User"

### 1.4 Add IP Address
1. Go to "Network Access"
2. Click "Add IP Address"
3. Click "Allow Access from Anywhere" (or add your specific IP)
4. Click "Confirm"

### 1.5 Get Connection URI
1. Click "Connect" on your cluster
2. Select "Drivers"
3. Copy the connection string
4. Replace `<user>` and `<password>` with your credentials
5. Example: `mongodb+srv://chatbot_user:mypassword@cluster0.xxxxx.mongodb.net/chatbot?retryWrites=true&w=majority`

## Step 2: OpenRouter.ai Setup

### 2.1 Create Account
1. Go to [OpenRouter.ai](https://openrouter.ai)
2. Click "Sign Up"
3. Create account using GitHub, Google, or email

### 2.2 Get API Key
1. Go to your Dashboard
2. Click "Keys"
3. Copy your API key
4. Example: `sk-or-xxxxxxxxxxxxxxxxxxxxx`

### 2.3 Fund Your Account (if needed)
1. Go to "Credits"
2. Add credits via credit card
3. Free credits are usually provided initially

## Step 3: Backend Setup

### 3.1 Navigate to Backend Directory
```bash
cd smart-chatbot/backend
```

### 3.2 Create Environment File
Create a file named `.env` in the backend directory:

```bash
cat > .env << 'EOF'
MONGODB_URI=mongodb+srv://chatbot_user:mypassword@cluster0.xxxxx.mongodb.net/chatbot?retryWrites=true&w=majority
OPENROUTER_API_KEY=sk-or-xxxxxxxxxxxxxxxxxxxxx
EOF
```

**On Windows (PowerShell):**
```powershell
@"
MONGODB_URI=mongodb+srv://chatbot_user:mypassword@cluster0.xxxxx.mongodb.net/chatbot?retryWrites=true&w=majority
OPENROUTER_API_KEY=sk-or-xxxxxxxxxxxxxxxxxxxxx
"@ | Out-File -Encoding UTF8 .env
```

### 3.3 Build the Project
```bash
mvn clean install
```

This will download all dependencies and compile the project.

### 3.4 Run the Backend
```bash
mvn spring-boot:run
```

Expected output:
```
Started SmartChatbotApplication in X.XXX seconds
```

### 3.5 Verify Backend
In a new terminal, test the API:
```bash
curl http://localhost:8080/api/chat/health
# Response: "Chatbot service is running"
```

Keep this terminal running and move to Step 4.

## Step 4: Frontend Setup

### 4.1 Open New Terminal and Navigate to Frontend
```bash
cd smart-chatbot/frontend
```

### 4.2 Create Environment File
```bash
cat > .env.local << 'EOF'
VITE_API_URL=http://localhost:8080/api
EOF
```

**On Windows (PowerShell):**
```powershell
@"
VITE_API_URL=http://localhost:8080/api
"@ | Out-File -Encoding UTF8 .env.local
```

### 4.3 Install Dependencies
```bash
npm install
```

This will install all required packages.

### 4.4 Start Development Server
```bash
npm run dev
```

Expected output:
```
VITE v4.x.x  ready in xxx ms

➜  Local:   http://localhost:5173/
```

## Step 5: Access the Application

1. Open your browser
2. Navigate to `http://localhost:5173`
3. You should see the Smart Support Chatbot interface
4. Try asking a question like "How do I reset my password?"

## Step 6: Verify Complete Setup

### Test the Chatbot
1. Type: "What are your hours of operation?"
2. You should receive a response from the pre-loaded FAQ

### Initialize Sample Data (if needed)
```bash
curl -X POST http://localhost:8080/api/faqs/init-samples
```

### View All FAQs
```bash
curl http://localhost:8080/api/faqs
```

## Troubleshooting

### Backend Won't Start

**Error: "Connection refused" or "Unable to connect to MongoDB"**
- Verify your MongoDB URI in the `.env` file
- Check that MongoDB Atlas cluster is active
- Verify your IP is whitelisted in MongoDB Atlas Network Access
- Test connection: `ping cluster0.xxxxx.mongodb.net`

**Error: "API key invalid"**
- Verify your OpenRouter API key in `.env`
- Check that your account has credits
- Visit [OpenRouter.ai](https://openrouter.ai) to confirm API key

**Error: "Port 8080 already in use"**
```bash
# On Windows
netstat -ano | findstr :8080
# Kill process: taskkill /PID <PID> /F

# On Mac/Linux
lsof -ti:8080 | xargs kill -9
```

### Frontend Won't Connect

**Error: "Failed to connect to API"**
- Ensure backend is running: `curl http://localhost:8080/api/chat/health`
- Check VITE_API_URL in `.env.local` is correct
- Clear browser cache: Ctrl+Shift+Delete

**Error: "npm command not found"**
- Install Node.js from [nodejs.org](https://nodejs.org)
- Restart your terminal

### Port Already in Use

**Change frontend port:**
```bash
npm run dev -- --port 5174
```

**Update VITE_API_URL if you change ports**

## Running on Different Machines

### Change Backend Port
In `backend/src/main/resources/application.yml`:
```yaml
server:
  port: 8081  # Change to different port
```

### Change Frontend API URL
If running on different machines, update `.env.local`:
```
VITE_API_URL=http://192.168.1.100:8080/api
```

## Next Steps

1. **Customize FAQs**: Add your company's FAQ documents via the API
2. **Deploy Backend**: Deploy to Heroku, AWS, or similar service
3. **Deploy Frontend**: Deploy to Vercel, Netlify, or AWS
4. **Add Authentication**: Implement user authentication
5. **Analytics**: Set up conversation tracking and analytics

## Useful Commands

### Backend
```bash
# Build without running
mvn clean package

# Run tests
mvn test

# Skip tests during build
mvn clean install -DskipTests
```

### Frontend
```bash
# Build for production
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

## Support

If you encounter issues:

1. Check the logs in your terminal
2. Verify all credentials in `.env` files
3. Ensure all services are running (MongoDB, backend, frontend)
4. Check internet connection and firewall settings
5. Review the README.md for additional information

## Video Walkthrough

[Consider adding a link to a setup video if available]

---

**Happy chatting! 🚀**

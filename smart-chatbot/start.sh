#!/bin/bash

# Smart Chatbot Application Startup Script
# This script starts both the backend and frontend servers

echo "=========================================="
echo "Smart Customer Support Chatbot"
echo "=========================================="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo "❌ Node.js is not installed. Please install Node.js 16 or higher."
    exit 1
fi

echo "✅ Prerequisites check passed"
echo ""

# Start backend
echo "🚀 Starting Backend Server..."
cd backend

# Check if .env file exists
if [ ! -f ".env" ]; then
    echo "❌ .env file not found in backend directory"
    echo "Please create .env with your MongoDB and OpenRouter credentials"
    exit 1
fi

mvn spring-boot:run &
BACKEND_PID=$!
echo "✅ Backend started (PID: $BACKEND_PID)"

# Wait for backend to start
echo "⏳ Waiting for backend to be ready..."
sleep 10

# Start frontend
echo "🚀 Starting Frontend Server..."
cd ../frontend

# Check if .env.local file exists
if [ ! -f ".env.local" ]; then
    echo "⚠️  .env.local not found, using defaults"
fi

npm install > /dev/null 2>&1
npm run dev &
FRONTEND_PID=$!
echo "✅ Frontend started (PID: $FRONTEND_PID)"

echo ""
echo "=========================================="
echo "✅ Application is ready!"
echo "=========================================="
echo ""
echo "Frontend:  http://localhost:5173"
echo "Backend:   http://localhost:8080"
echo "API Docs:  http://localhost:8080/api"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

# Wait for both processes
wait

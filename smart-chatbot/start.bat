@echo off
REM Smart Chatbot Application Startup Script for Windows

echo ==========================================
echo Smart Customer Support Chatbot
echo ==========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java is not installed. Please install Java 17 or higher.
    pause
    exit /b 1
)

REM Check if Node.js is installed
node -v >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Node.js is not installed. Please install Node.js 16 or higher.
    pause
    exit /b 1
)

echo ✅ Prerequisites check passed
echo.

REM Start backend
echo 🚀 Starting Backend Server...
cd backend

REM Check if .env file exists
if not exist ".env" (
    echo ❌ .env file not found in backend directory
    echo Please create .env with your MongoDB and OpenRouter credentials
    pause
    exit /b 1
)

start "Chatbot Backend" cmd /k "mvn spring-boot:run"
echo ✅ Backend started

REM Wait for backend to start
echo ⏳ Waiting for backend to be ready...
timeout /t 10 /nobreak

REM Start frontend
echo 🚀 Starting Frontend Server...
cd ..\frontend

REM Check if .env.local file exists
if not exist ".env.local" (
    echo ⚠️  .env.local not found, using defaults
)

start "Chatbot Frontend" cmd /k "npm install && npm run dev"
echo ✅ Frontend started

echo.
echo ==========================================
echo ✅ Application is starting!
echo ==========================================
echo.
echo Frontend:  http://localhost:5173
echo Backend:   http://localhost:8080
echo API Docs:  http://localhost:8080/api
echo.
echo Close the windows to stop the application
echo.
pause

#!/bin/bash
echo "Starting Enterprise Workflow & Task Automation System..."

# Kill existing processes
lsof -ti:8080 | xargs kill -9 2>/dev/null
lsof -ti:3000 | xargs kill -9 2>/dev/null
sleep 2

# Start backend
echo "Starting backend on port 8080..."
cd "$(dirname "$0")/backend"
mvn spring-boot:run 2>&1 &
BACKEND_PID=$!

# Wait for backend to start
sleep 15

# Start frontend
echo "Starting frontend on port 3000..."
cd "$(dirname "$0")/frontend"
python3 -m http.server 3000 2>&1 &
FRONTEND_PID=$!

echo ""
echo "========================================="
echo "System is running!"
echo "Frontend: http://localhost:3000"
echo "Backend:  http://localhost:8080"
echo "H2 Console: http://localhost:8080/h2-console"
echo "========================================="
echo ""
echo "Press Ctrl+C to stop"

# Wait for ctrl+c
trap "kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit" INT TERM
wait
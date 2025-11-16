#!/bin/bash

echo "=== Space Explorer 3D - Phase 5 Test Script ==="
echo "Testing Player Ship Physics and Controls"
echo ""

# Check if we're in the right directory
if [ ! -f "pom.xml" ]; then
    echo "Error: pom.xml not found. Please run from the project root directory."
    exit 1
fi

echo "Current directory: $(pwd)"
echo ""

# Clean and compile
echo "Step 1: Cleaning and compiling project..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "❌ Compilation failed!"
    exit 1
fi

echo "✅ Compilation successful!"
echo ""

# Test Phase 5
echo "Step 2: Starting Phase 5 - Player Ship Test..."
echo ""
echo "CONTROLS:"
echo "  WASD: Thrust movement"
echo "  Mouse: Rotate view (yaw/pitch)"
echo "  Space: Thrust up"
echo "  C: Thrust down"  
echo "  SHIFT: Boost"
echo "  V: Toggle camera mode"
echo "  R: Reset ship position"
echo "  F1: Print ship info"
echo "  F3: Toggle debug mode"
echo "  F: Apply random impulse"
echo "  ESC: Quit"
echo ""
echo "Press ENTER to start the test..."
read -r

echo "Launching Phase 5 test..."
mvn exec:java -Dexec.mainClass="com.spacegame.TestPhase5PlayerShip"

echo ""
echo "Test completed!"
echo ""
echo "If the test doesn't start, you may need to:"
echo "1. Check that Java is installed (java -version)"
echo "2. Ensure you have a GPU-enabled display"
echo "3. Check the error messages above"
echo ""
echo "For help, see GAME_DEVELOPMENT_TODO.md"
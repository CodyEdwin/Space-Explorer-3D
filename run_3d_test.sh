#!/bin/bash

echo "🚀 Running Phase 3: 3D Scene Test"
echo "==================================="
echo ""

# Check if we're on the right platform
if [[ "$OSTYPE" == "darwin"* ]]; then
    echo "🍎 Detected macOS - All dependencies included in JAR"
elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
    echo "🐧 Detected Linux - All dependencies included in JAR"
elif [[ "$OSTYPE" == "msys" ]] || [[ "$OSTYPE" == "cygwin" ]]; then
    echo "🪟 Detected Windows (Git Bash/Cygwin) - All dependencies included in JAR"
else
    echo "❓ Unknown platform, but trying anyway..."
fi

echo ""
echo "📋 Expected Results:"
echo "- 20 rotating gray cubes (asteroids) in 3D space"
echo "- 2D starfield background"
echo "- Camera positioned at origin looking at scene"
echo "- Smooth 60 FPS performance"
echo ""
echo "🎮 Controls:"
echo "- WASD: Move camera forward/backward/left/right"
echo "- Arrow Keys: Rotate camera (yaw/pitch)"
echo "- Space: Move up"
echo "- Ctrl: Move down"
echo "- Shift: Speed boost"
echo "- ESC: Exit"
echo ""
echo "⏳ Starting 3D scene..."

# Run the test
java -cp target/3d-space-explorer-4.0.0.jar com.spacegame.Test3DScene

echo ""
echo "✅ Test completed!"
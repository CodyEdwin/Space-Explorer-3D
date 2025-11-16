#!/bin/bash

# Quick compilation script for all Java files
# Compile all our incremental graphics code

echo "Compiling all incremental graphics code..."

# Create output directory
mkdir -p compiled_classes

# Compile matrix math first (foundation)
echo "Compiling MatrixMath.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    src/main/java/com/spacegame/math/MatrixMath.java

# Compile camera system
echo "Compiling Camera3D.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    -cp "compiled_classes" \
    src/main/java/com/spacegame/math/Camera3D.java

# Compile 3D graphics
echo "Compiling CubeRenderer3D.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    -cp "compiled_classes" \
    src/main/java/com/spacegame/graphics/CubeRenderer3D.java

# Compile basic graphics
echo "Compiling BasicGraphicsTest.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    src/main/java/com/spacegame/BasicGraphicsTest.java

# Compile 2D starfield
echo "Compiling StarfieldRenderer2D.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    src/main/java/com/spacegame/graphics/StarfieldRenderer2D.java

echo "Compiling StarfieldTest.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    -cp "compiled_classes" \
    src/main/java/com/spacegame/StarfieldTest.java

# Compile 3D test
echo "Compiling Test3DScene.java..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    -cp "compiled_classes" \
    src/main/java/com/spacegame/Test3DScene.java

# Compile launchers
echo "Compiling launchers..."
javac -cp "lib/lwjgl-3.3.4.jar:lib/lwjgl-glfw-3.3.4.jar:lib/lwjgl-opengl-3.3.4.jar" \
    -d compiled_classes \
    -cp "compiled_classes" \
    src/main/java/com/spacegame/BasicTestLauncher.java
    src/main/java/com/spacegame/Test3DLauncher.java

echo "Compilation complete!"
echo "Classes available in: compiled_classes/"
echo ""
echo "Quick test commands:"
echo "java -cp compiled_classes:lib/* com.spacegame.BasicGraphicsTest"
echo "java -cp compiled_classes:lib/* com.spacegame.StarfieldTest"
echo "java -cp compiled_classes:lib/* com.spacegame.Test3DScene"
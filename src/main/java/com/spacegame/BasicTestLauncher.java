package com.spacegame;

public class BasicTestLauncher {
    public static void main(String[] args) {
        System.out.println("=== BASIC GRAPHICS TEST ===");
        System.out.println("This test should display a red triangle on a dark blue background");
        System.out.println("Press ESC to exit");
        System.out.println("");
        
        try {
            new BasicGraphicsTest().run();
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
package DRenderer;
import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;

public class Renderer extends JPanel {

    private Mesh mesh;
    private float theta = 0;
    private Vector3D lightDirection = new Vector3D(0, 0, -1).normalize();
    private boolean wireframeMode = false;
    private boolean backfaceCulling = true;
    private boolean depthSorting = true;
    private boolean paused = false;
    private float rotationSpeed = 0.02f;
    private javax.swing.Timer timer;
    private long lastFrameTime = 0;
    private int frameCount = 0;
    private float fps = 0;

    public Renderer() {
        mesh = new Mesh();
        timer = new javax.swing.Timer(16, e -> {
            if (!paused) {
                theta += rotationSpeed;
            }
            updateFPS();
            repaint();
        });
        timer.start();
        lastFrameTime = System.currentTimeMillis();
    }

    private void updateFPS() {
        frameCount++;
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastFrameTime >= 1000) {
            fps = frameCount * 1000.0f / (currentTime - lastFrameTime);
            frameCount = 0;
            lastFrameTime = currentTime;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        setBackground(Color.BLACK);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Camera position for backface culling
        Vector3D cameraPos = new Vector3D(0, 0, -3);

        Matrix4x4 rotZ = Matrix4x4.makeRotationZ(theta);
        Matrix4x4 rotX = Matrix4x4.makeRotationX(theta * 0.5f);

        // List to store triangles for depth sorting
        List<TriangleData> triangleList = new ArrayList<>();

        for (Triangle tri : mesh.triangles) {
            // Transform triangle
            Vector3D[] transformed = new Vector3D[3];
            for (int i = 0; i < 3; i++) {
                Vector3D rotatedZ = Matrix4x4.multiplyVector(rotZ, tri.points[i]);
                Vector3D rotatedZX = Matrix4x4.multiplyVector(rotX, rotatedZ);
                rotatedZX.z += 3;
                transformed[i] = rotatedZX;
            }

            // Create transformed triangle for normal calculation
            Triangle transformedTri = new Triangle(transformed[0], transformed[1], transformed[2]);

            // Backface culling
            if (backfaceCulling && transformedTri.isBackface(cameraPos)) {
                continue;
            }

            // Calculate lighting
            float brightness = transformedTri.normal.dot(lightDirection);
            transformedTri.setBrightness(brightness);

            // Project to 2D
            Vector3D[] proj = new Vector3D[3];
            float avgZ = 0;
            for (int i = 0; i < 3; i++) {
                float f = 1.0f / transformed[i].z;
                int x = (int) ((transformed[i].x * f + 1) * 0.5f * width);
                int y = (int) ((transformed[i].y * f + 1) * 0.5f * height);
                proj[i] = new Vector3D(x, y, transformed[i].z);
                avgZ += transformed[i].z;
            }
            avgZ /= 3;

            // Store triangle data for sorting
            triangleList.add(new TriangleData(transformedTri, proj, avgZ));
        }

        // Sort triangles by depth (Painter's Algorithm)
        if (depthSorting) {
            triangleList.sort((a, b) -> Float.compare(a.avgZ, b.avgZ));
        }

        // Render sorted triangles
        for (TriangleData triData : triangleList) {
            Triangle transformedTri = triData.triangle;
            Vector3D[] proj = triData.projected;

            if (wireframeMode) {
                // Wireframe rendering
                int colorValue = (int) (transformedTri.brightness * 255);
                g2d.setColor(new Color(colorValue, colorValue, colorValue));
                g2d.drawLine((int)proj[0].x, (int)proj[0].y, (int)proj[1].x, (int)proj[1].y);
                g2d.drawLine((int)proj[1].x, (int)proj[1].y, (int)proj[2].x, (int)proj[2].y);
                g2d.drawLine((int)proj[2].x, (int)proj[2].y, (int)proj[0].x, (int)proj[0].y);
            } else {
                // Flat shading with filled triangles
                int colorValue = (int) (transformedTri.brightness * 255);
                g2d.setColor(new Color(colorValue, colorValue, colorValue));
                
                int[] xPoints = {(int)proj[0].x, (int)proj[1].x, (int)proj[2].x};
                int[] yPoints = {(int)proj[0].y, (int)proj[1].y, (int)proj[2].y};
                g2d.fillPolygon(xPoints, yPoints, 3);
            }
        }

        // Draw FPS counter
        g2d.setColor(Color.GREEN);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString(String.format("FPS: %.1f", fps), 10, 25);
        g2d.drawString(String.format("Triangles: %d", triangleList.size()), 10, 45);
        g2d.drawString(String.format("Wireframe: %s", wireframeMode ? "ON" : "OFF"), 10, 65);
        g2d.drawString(String.format("Backface Culling: %s", backfaceCulling ? "ON" : "OFF"), 10, 85);
        g2d.drawString(String.format("Depth Sorting: %s", depthSorting ? "ON" : "OFF"), 10, 105);
    }

    // Helper class for depth sorting
    private static class TriangleData {
        Triangle triangle;
        Vector3D[] projected;
        float avgZ;

        TriangleData(Triangle triangle, Vector3D[] projected, float avgZ) {
            this.triangle = triangle;
            this.projected = projected;
            this.avgZ = avgZ;
        }
    }

    // Getters and setters for controls
    public void toggleWireframe() {
        wireframeMode = !wireframeMode;
    }

    public void toggleBackfaceCulling() {
        backfaceCulling = !backfaceCulling;
    }

    public void toggleDepthSorting() {
        depthSorting = !depthSorting;
    }

    public void togglePause() {
        paused = !paused;
    }

    public void resetRotation() {
        theta = 0;
    }

    public void setRotationSpeed(float speed) {
        this.rotationSpeed = speed;
    }

    public void setLightDirection(Vector3D direction) {
        this.lightDirection = direction.normalize();
    }

    public void loadMesh(String filename) {
        try {
            this.mesh = OBJLoader.loadOBJ(filename);
        } catch (Exception e) {
            System.err.println("Error loading mesh: " + e.getMessage());
        }
    }
}

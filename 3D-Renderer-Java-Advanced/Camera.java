package DRenderer;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Camera {
    public Vector3D position;
    public float yaw;   // Rotation around Y-axis (left/right)
    public float pitch; // Rotation around X-axis (up/down)
    public float roll;  // Rotation around Z-axis (roll)
    
    // Movement speed
    public float moveSpeed = 0.1f;
    public float mouseSensitivity = 0.002f;
    
    // Mouse tracking
    private int lastMouseX = 0;
    private int lastMouseY = 0;
    private boolean mouseCaptured = false;

    public Camera(Vector3D position) {
        this.position = position;
        this.yaw = 0.0f;
        this.pitch = 0.0f;
        this.roll = 0.0f;
    }

    public Vector3D getForwardVector() {
        float cosPitch = (float) Math.cos(pitch);
        float sinPitch = (float) Math.sin(pitch);
        float cosYaw = (float) Math.cos(yaw);
        float sinYaw = (float) Math.sin(yaw);

        Vector3D forward = new Vector3D();
        forward.x = sinYaw * cosPitch;
        forward.y = sinPitch;
        forward.z = cosYaw * cosPitch;
        return forward.normalize();
    }

    public Vector3D getRightVector() {
        Vector3D forward = getForwardVector();
        Vector3D up = new Vector3D(0, 1, 0);
        return forward.cross(up).normalize();
    }

    public Vector3D getUpVector() {
        Vector3D forward = getForwardVector();
        Vector3D right = getRightVector();
        return right.cross(forward).normalize();
    }

    public Matrix4x4 getViewMatrix() {
        Vector3D forward = getForwardVector();
        Vector3D up = getUpVector();
        Vector3D target = position.add(forward);

        return Matrix4x4.lookAt(position, target, up);
    }

    // FPS-style movement
    public void moveForward(float amount) {
        Vector3D dir = getForwardVector();
        position = position.add(dir.mul(amount * moveSpeed));
    }

    public void moveBackward(float amount) {
        moveForward(-amount);
    }

    public void moveRight(float amount) {
        Vector3D dir = getRightVector();
        position = position.add(dir.mul(amount * moveSpeed));
    }

    public void moveLeft(float amount) {
        moveRight(-amount);
    }

    public void moveUp(float amount) {
        Vector3D dir = getUpVector();
        position = position.add(dir.mul(amount * moveSpeed));
    }

    public void moveDown(float amount) {
        moveUp(-amount);
    }

    // Mouse look
    public void handleMouseMove(int mouseX, int mouseY) {
        if (!mouseCaptured) {
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            mouseCaptured = true;
            return;
        }

        int deltaX = mouseX - lastMouseX;
        int deltaY = mouseY - lastMouseY;

        yaw += deltaX * mouseSensitivity;
        pitch += deltaY * mouseSensitivity;

        // Clamp pitch to prevent gimbal lock
        pitch = Math.max(-(float)Math.PI/2 + 0.1f, Math.min((float)Math.PI/2 - 0.1f, pitch));

        lastMouseX = mouseX;
        lastMouseY = mouseY;
    }

    public void resetMouseCapture() {
        mouseCaptured = false;
    }

    // Legacy methods for compatibility
    public void rotateYaw(float amount) {
        yaw += amount;
    }

    public void rotatePitch(float amount) {
        pitch += amount;
    }

    public void setMoveSpeed(float speed) {
        this.moveSpeed = speed;
    }

    public void setMouseSensitivity(float sensitivity) {
        this.mouseSensitivity = sensitivity;
    }
}

package DRenderer;

public class Triangle {
    public Vector3D[] points = new Vector3D[3];
    public Vector3D normal;
    public float brightness;

    public Triangle(Vector3D v1, Vector3D v2, Vector3D v3) {
        points[0] = v1;
        points[1] = v2;
        points[2] = v3;
        calculateNormal();
    }

    public void calculateNormal() {
        Vector3D v1 = points[1].sub(points[0]);
        Vector3D v2 = points[2].sub(points[0]);
        normal = v1.cross(v2).normalize();
    }

    public boolean isBackface(Vector3D cameraPos) {
        Vector3D toCamera = cameraPos.sub(points[0]).normalize();
        return normal.dot(toCamera) < 0;
    }

    public void setBrightness(float brightness) {
        this.brightness = Math.max(0.1f, Math.min(1.0f, brightness));
    }
}


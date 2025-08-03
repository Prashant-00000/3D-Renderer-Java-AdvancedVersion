package DRenderer;

public class Matrix4x4 {
    public float[][] m;

    public Matrix4x4() {
        m = new float[4][4];
    }

    // Create identity matrix
    public static Matrix4x4 identity() {
        Matrix4x4 result = new Matrix4x4();
        for (int i = 0; i < 4; i++) {
            result.m[i][i] = 1.0f;
        }
        return result;
    }

    // Matrix multiplication
    public Matrix4x4 mul(Matrix4x4 other) {
        Matrix4x4 result = new Matrix4x4();
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                for (int i = 0; i < 4; i++) {
                    result.m[row][col] += this.m[row][i] * other.m[i][col];
                }
            }
        }
        return result;
    }

    // Transform a Vector3D (assumes w = 1)
    public Vector3D transform(Vector3D v) {
        float x = v.x * m[0][0] + v.y * m[0][1] + v.z * m[0][2] + m[0][3];
        float y = v.x * m[1][0] + v.y * m[1][1] + v.z * m[1][2] + m[1][3];
        float z = v.x * m[2][0] + v.y * m[2][1] + v.z * m[2][2] + m[2][3];
        float w = v.x * m[3][0] + v.y * m[3][1] + v.z * m[3][2] + m[3][3];

        // Handle perspective divide if needed
        if (w != 0.0f) {
            x /= w;
            y /= w;
            z /= w;
        }

        return new Vector3D(x, y, z);
    }

    // LookAt view matrix
    public static Matrix4x4 lookAt(Vector3D eye, Vector3D target, Vector3D up) {
        Vector3D zaxis = eye.sub(target).normalize();       // Camera direction
        Vector3D xaxis = up.cross(zaxis).normalize();       // Camera right
        Vector3D yaxis = zaxis.cross(xaxis);                // Camera up

        Matrix4x4 view = new Matrix4x4();

        view.m[0][0] = xaxis.x;
        view.m[0][1] = xaxis.y;
        view.m[0][2] = xaxis.z;
        view.m[0][3] = -xaxis.dot(eye);

        view.m[1][0] = yaxis.x;
        view.m[1][1] = yaxis.y;
        view.m[1][2] = yaxis.z;
        view.m[1][3] = -yaxis.dot(eye);

        view.m[2][0] = zaxis.x;
        view.m[2][1] = zaxis.y;
        view.m[2][2] = zaxis.z;
        view.m[2][3] = -zaxis.dot(eye);

        view.m[3][0] = 0;
        view.m[3][1] = 0;
        view.m[3][2] = 0;
        view.m[3][3] = 1;

        return view;
    }

    // Y-axis rotation matrix
    public static Matrix4x4 rotateY(float angleRad) {
        Matrix4x4 result = identity();
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);

        result.m[0][0] = cos;
        result.m[0][2] = sin;
        result.m[2][0] = -sin;
        result.m[2][2] = cos;

        return result;
    }

    // Translation matrix
    public static Matrix4x4 translation(float x, float y, float z) {
        Matrix4x4 result = identity();
        result.m[0][3] = x;
        result.m[1][3] = y;
        result.m[2][3] = z;
        return result;
    }

    // Scaling matrix
    public static Matrix4x4 scaling(float sx, float sy, float sz) {
        Matrix4x4 result = new Matrix4x4();
        result.m[0][0] = sx;
        result.m[1][1] = sy;
        result.m[2][2] = sz;
        result.m[3][3] = 1.0f;
        return result;
    }

    // Z-axis rotation matrix
    public static Matrix4x4 makeRotationZ(float angleRad) {
        Matrix4x4 result = identity();
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);

        result.m[0][0] = cos;
        result.m[0][1] = -sin;
        result.m[1][0] = sin;
        result.m[1][1] = cos;

        return result;
    }

    // X-axis rotation matrix
    public static Matrix4x4 makeRotationX(float angleRad) {
        Matrix4x4 result = identity();
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);

        result.m[1][1] = cos;
        result.m[1][2] = -sin;
        result.m[2][1] = sin;
        result.m[2][2] = cos;

        return result;
    }

    // Static method to multiply matrix with vector
    public static Vector3D multiplyVector(Matrix4x4 matrix, Vector3D vector) {
        return matrix.transform(vector);
    }

    // Perspective projection matrix
    public static Matrix4x4 perspective(float fov, float aspectRatio, float near, float far) {
        Matrix4x4 result = new Matrix4x4();
        float f = (float) (1.0 / Math.tan(Math.toRadians(fov) / 2.0));
        
        result.m[0][0] = f / aspectRatio;
        result.m[1][1] = f;
        result.m[2][2] = (far + near) / (near - far);
        result.m[2][3] = (2 * far * near) / (near - far);
        result.m[3][2] = -1.0f;
        result.m[3][3] = 0.0f;
        
        return result;
    }
}

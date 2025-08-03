package DRenderer;

import java.io.*;
import java.util.*;

public class OBJLoader {
    
    public static Mesh loadOBJ(String filename) {
        List<Vector3D> vertices = new ArrayList<>();
        List<Vector3D> normals = new ArrayList<>();
        List<Triangle> triangles = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                String[] parts = line.split("\\s+");
                if (parts.length == 0) continue;
                
                switch (parts[0]) {
                    case "v": // Vertex
                        if (parts.length >= 4) {
                            float x = Float.parseFloat(parts[1]);
                            float y = Float.parseFloat(parts[2]);
                            float z = Float.parseFloat(parts[3]);
                            vertices.add(new Vector3D(x, y, z));
                        }
                        break;
                        
                    case "vn": // Normal
                        if (parts.length >= 4) {
                            float x = Float.parseFloat(parts[1]);
                            float y = Float.parseFloat(parts[2]);
                            float z = Float.parseFloat(parts[3]);
                            normals.add(new Vector3D(x, y, z));
                        }
                        break;
                        
                    case "f": // Face
                        if (parts.length >= 4) {
                            // Parse face indices (support for v/vt/vn format)
                            int[] vertexIndices = new int[3];
                            int[] normalIndices = new int[3];
                            
                            for (int i = 0; i < 3; i++) {
                                String[] vertexData = parts[i + 1].split("/");
                                vertexIndices[i] = Integer.parseInt(vertexData[0]) - 1; // OBJ indices are 1-based
                                
                                if (vertexData.length > 2 && !vertexData[2].isEmpty()) {
                                    normalIndices[i] = Integer.parseInt(vertexData[2]) - 1;
                                }
                            }
                            
                            // Create triangle
                            if (vertexIndices[0] < vertices.size() && 
                                vertexIndices[1] < vertices.size() && 
                                vertexIndices[2] < vertices.size()) {
                                
                                Triangle triangle = new Triangle(
                                    vertices.get(vertexIndices[0]),
                                    vertices.get(vertexIndices[1]),
                                    vertices.get(vertexIndices[2])
                                );
                                
                                // Set normal if available
                                if (normalIndices[0] < normals.size() && 
                                    normalIndices[1] < normals.size() && 
                                    normalIndices[2] < normals.size()) {
                                    Vector3D avgNormal = normals.get(normalIndices[0])
                                        .add(normals.get(normalIndices[1]))
                                        .add(normals.get(normalIndices[2]))
                                        .normalize();
                                    triangle.normal = avgNormal;
                                }
                                
                                triangles.add(triangle);
                            }
                        }
                        break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading OBJ file: " + e.getMessage());
            return new Mesh(); // Return default cube
        }
        
        return new Mesh(triangles.toArray(new Triangle[0]));
    }
} 
package DRenderer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("3D Renderer - Enhanced");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null);
        
        // Create renderer
        Renderer renderer = new Renderer();
        
        // Create control panel
        JPanel controlPanel = createControlPanel(renderer);
        
        // Add components
        frame.setLayout(new BorderLayout());
        frame.add(renderer, BorderLayout.CENTER);
        frame.add(controlPanel, BorderLayout.EAST);
        
        // Add keyboard controls
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W:
                        renderer.toggleWireframe();
                        break;
                    case KeyEvent.VK_B:
                        renderer.toggleBackfaceCulling();
                        break;
                    case KeyEvent.VK_D:
                        renderer.toggleDepthSorting();
                        break;
                    case KeyEvent.VK_SPACE:
                        renderer.togglePause();
                        break;
                    case KeyEvent.VK_R:
                        renderer.resetRotation();
                        break;
                }
            }
        });
        
        frame.setFocusable(true);
        frame.setVisible(true);
    }
    
    private static JPanel createControlPanel(Renderer renderer) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Controls"));
        panel.setPreferredSize(new Dimension(200, 600));
        
        // Wireframe toggle
        JButton wireframeBtn = new JButton("Toggle Wireframe (W)");
        wireframeBtn.addActionListener(e -> renderer.toggleWireframe());
        
        // Backface culling toggle
        JButton backfaceBtn = new JButton("Toggle Backface Culling (B)");
        backfaceBtn.addActionListener(e -> renderer.toggleBackfaceCulling());
        
        // Depth sorting toggle
        JButton depthBtn = new JButton("Toggle Depth Sorting (D)");
        depthBtn.addActionListener(e -> renderer.toggleDepthSorting());
        
        // Pause/Resume
        JButton pauseBtn = new JButton("Pause/Resume (SPACE)");
        pauseBtn.addActionListener(e -> renderer.togglePause());
        
        // Reset rotation
        JButton resetBtn = new JButton("Reset Rotation (R)");
        resetBtn.addActionListener(e -> renderer.resetRotation());
        
        // Load OBJ file button
        JButton loadObjBtn = new JButton("Load OBJ File");
        loadObjBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("OBJ Files", "obj"));
            int result = fileChooser.showOpenDialog(loadObjBtn);
            if (result == JFileChooser.APPROVE_OPTION) {
                String filename = fileChooser.getSelectedFile().getAbsolutePath();
                renderer.loadMesh(filename);
            }
        });
        
        // Rotation speed slider
        JLabel speedLabel = new JLabel("Rotation Speed:");
        JSlider speedSlider = new JSlider(0, 100, 20);
        speedSlider.addChangeListener(e -> renderer.setRotationSpeed(speedSlider.getValue() / 1000.0f));
        
        // Light direction controls
        JLabel lightLabel = new JLabel("Light Direction:");
        JSlider lightXSlider = new JSlider(-100, 100, 0);
        JSlider lightYSlider = new JSlider(-100, 100, 0);
        JSlider lightZSlider = new JSlider(-100, 100, -100);
        
        lightXSlider.addChangeListener(e -> {
            Vector3D lightDir = new Vector3D(lightXSlider.getValue() / 100.0f, 
                                           lightYSlider.getValue() / 100.0f, 
                                           lightZSlider.getValue() / 100.0f);
            renderer.setLightDirection(lightDir);
        });
        lightYSlider.addChangeListener(e -> {
            Vector3D lightDir = new Vector3D(lightXSlider.getValue() / 100.0f, 
                                           lightYSlider.getValue() / 100.0f, 
                                           lightZSlider.getValue() / 100.0f);
            renderer.setLightDirection(lightDir);
        });
        lightZSlider.addChangeListener(e -> {
            Vector3D lightDir = new Vector3D(lightXSlider.getValue() / 100.0f, 
                                           lightYSlider.getValue() / 100.0f, 
                                           lightZSlider.getValue() / 100.0f);
            renderer.setLightDirection(lightDir);
        });
        
        // Add components
        panel.add(wireframeBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(backfaceBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(depthBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(pauseBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(resetBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(loadObjBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(speedLabel);
        panel.add(speedSlider);
        panel.add(Box.createVerticalStrut(20));
        panel.add(lightLabel);
        panel.add(new JLabel("X:"));
        panel.add(lightXSlider);
        panel.add(new JLabel("Y:"));
        panel.add(lightYSlider);
        panel.add(new JLabel("Z:"));
        panel.add(lightZSlider);
        
        return panel;
    }
}

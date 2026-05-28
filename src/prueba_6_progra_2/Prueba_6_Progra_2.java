package prueba_6_progra_2;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Prueba_6_Progra_2 extends JFrame {
    
    private JTextField txtRuta;
    private JTextField txtBusqueda;
    private JTextArea areaResultados;
    private JLabel lblEstado;
    
    public  Prueba_6_Progra_2() {
        setTitle("Analizador de Archivos - Recursivo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Panel principal con borde
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Panel superior para entradas
        JPanel panelEntrada = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Etiqueta y campo para ruta
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panelEntrada.add(new JLabel("Directorio raíz:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        txtRuta = new JTextField();
        txtRuta.putClientProperty("JTextField.placeholderText", "Ej: C:\\Users\\Usuario\\Documentos");
        panelEntrada.add(txtRuta, gbc);
        
        // Botón Explorar (adicional pero útil, no obligatorio)
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JButton btnExplorar = new JButton("📁 Explorar");
        panelEntrada.add(btnExplorar, gbc);
        
        // Etiqueta y campo para búsqueda
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelEntrada.add(new JLabel("Texto de búsqueda:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;
        txtBusqueda = new JTextField();
        txtBusqueda.putClientProperty("JTextField.placeholderText", "Ej: informe");
        panelEntrada.add(txtBusqueda, gbc);
        
        // Botón Buscar/Analizar a la derecha
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JButton btnBuscar = new JButton("🔍 Buscar");
        panelEntrada.add(btnBuscar, gbc);
        
        mainPanel.add(panelEntrada, BorderLayout.NORTH);
        
        // Área de resultados
        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultados = new JScrollPane(areaResultados);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Resultados"));
        mainPanel.add(scrollResultados, BorderLayout.CENTER);
        
        // Panel de estado
        lblEstado = new JLabel("Listo. Seleccione un directorio y un texto de búsqueda.");
        lblEstado.setBorder(new EmptyBorder(5, 5, 5, 5));
        mainPanel.add(lblEstado, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Acción del botón Explorar
        btnExplorar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                chooser.setDialogTitle("Seleccionar directorio raíz");
                if (chooser.showOpenDialog( Prueba_6_Progra_2.this) == JFileChooser.APPROVE_OPTION) {
                    File selectedDir = chooser.getSelectedFile();
                    txtRuta.setText(selectedDir.getAbsolutePath());
                }
            }
        });
        
        // Acción del botón Buscar
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarAnalisis();
            }
        });
    }
    
    private void realizarAnalisis() {
        // Limpiar resultados anteriores
        areaResultados.setText("");
        
        // OBTENER Y VALIDAR DATOS
        String rutaRaiz = txtRuta.getText().trim();
        String textoBusqueda = txtBusqueda.getText().trim();
        
        // Validación 1: La ruta no debe estar vacía
        if (rutaRaiz.isEmpty()) {
            mostrarError("Debe ingresar una ruta de directorio.");
            return;
        }
        
        File directorioRaiz = new File(rutaRaiz);
        
        // Validación 2: La ruta debe existir
        if (!directorioRaiz.exists()) {
            mostrarError("ERROR: La ruta '" + rutaRaiz + "' no existe.");
            return;
        }
        
        // Validación 3: Debe ser un directorio, no un archivo
        if (!directorioRaiz.isDirectory()) {
            mostrarError("ERROR: La ruta '" + rutaRaiz + "' no es un directorio válido.");
            return;
        }
        
        // Validación 4: El texto de búsqueda no debe estar vacío
        if (textoBusqueda.isEmpty()) {
            mostrarError("Debe ingresar un texto de búsqueda.");
            return;
        }
        
        // Actualizar estado
        lblEstado.setText("Analizando... Esto puede tomar unos segundos.");
        areaResultados.setText("=== ANALIZANDO DIRECTORIO ===\n");
        areaResultados.append("Ruta: " + directorioRaiz.getAbsolutePath() + "\n");
        areaResultados.append("Buscando: \"" + textoBusqueda + "\"\n");
        areaResultados.append("────────────────────────────────────────────\n\n");
        
        // Ejecutar en otro hilo para no congelar la GUI
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() {
                // Crear mapa para el conteo
                Map<String, Integer> contador = new HashMap<>();

                // INICIO DEL CONTEO RECURSIVO
                long inicio = System.currentTimeMillis();
                publish("🔄 Iniciando recorrido recursivo del directorio...\n");
                publish("📂 Explorando: " + directorioRaiz.getAbsolutePath() + "\n\n");

                // Llamada al método recursivo
                contarExtensionesRecursivo(directorioRaiz, contador);

                long fin = System.currentTimeMillis();
                publish(String.format("⏱️ Tiempo de análisis: %d ms\n\n", (fin - inicio)));

                // Mostrar resultados del conteo
                publish("\n=== RESULTADO DEL CONTADOR ===\n");
                publish(String.format("TXT: %d archivos\n", contador.getOrDefault("txt", 0)));
                publish(String.format("JAVA: %d archivos\n", contador.getOrDefault("java", 0)));
                publish(String.format("PDF: %d archivos\n", contador.getOrDefault("pdf", 0)));
                publish(String.format("OTROS: %d archivos\n", contador.getOrDefault("otros", 0)));

                // Calcular total
                int totalArchivos = contador.values().stream().mapToInt(Integer::intValue).sum();
                publish(String.format("\n📊 TOTAL GENERAL: %d archivos\n", totalArchivos));

                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                for (String chunk : chunks) {
                    areaResultados.append(chunk);
                }
            }

            @Override
            protected void done() {
                lblEstado.setText("✅ Análisis completado correctamente");
                areaResultados.append("\n✅ Fin del análisis recursivo.\n");
            }
        };
        
        worker.execute();
    }
    
    private void mostrarError(String mensaje) {
        lblEstado.setText(mensaje);
        areaResultados.setText("❌ " + mensaje + "\n\nPor favor, corrija los datos e intente nuevamente.");
        JOptionPane.showMessageDialog(this, mensaje, "Error de validación", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        // Usar Look and Feel del sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new  Prueba_6_Progra_2().setVisible(true);
            }
        });
    }
    
    

    private void contarExtensionesRecursivo(File archivo, Map<String, Integer> contador) {
        // Caso base 1: Si es null o no existe, no hacer nada
        if (archivo == null || !archivo.exists()) {
            return;
        }

        // Caso base 2: Si es un archivo, lo procesamos
        if (archivo.isFile()) {
            String nombre = archivo.getName();
            String extension = obtenerExtension(nombre);

            // Incrementar el contador según la extensión
            contador.put(extension, contador.getOrDefault(extension, 0) + 1);
        } 
        // Caso recursivo: Si es un directorio, exploramos su contenido
        else if (archivo.isDirectory()) {
            File[] hijos = archivo.listFiles();

            // Si el directorio está vacío o no se puede leer, salimos
            if (hijos == null) {
                return;
            }

            // Llamada recursiva para cada elemento dentro del directorio
            for (File hijo : hijos) {
                contarExtensionesRecursivo(hijo, contador);
            }
        }
    }


    private String obtenerExtension(String nombreArchivo) {
        int ultimoPunto = nombreArchivo.lastIndexOf('.');

        // Si no tiene punto o el punto está al inicio (archivo oculto .config)
        if (ultimoPunto == -1 || ultimoPunto == 0) {
            return "otros";
        }

        String extension = nombreArchivo.substring(ultimoPunto + 1).toLowerCase();

        // Clasificar según las extensiones requeridas
        switch (extension) {
            case "txt":
                return "txt";
            case "java":
                return "java";
            case "pdf":
                return "pdf";
            default:
                return "otros";
        }
    }
    private void mostrarResumenConteo(Map<String, Integer> contador) {
        areaResultados.append("\n=== RESUMEN DE ARCHIVOS POR EXTENSIÓN ===\n");
        areaResultados.append(String.format("TXT: %d archivos\n", contador.getOrDefault("txt", 0)));
        areaResultados.append(String.format("JAVA: %d archivos\n", contador.getOrDefault("java", 0)));
        areaResultados.append(String.format("PDF: %d archivos\n", contador.getOrDefault("pdf", 0)));
        areaResultados.append(String.format("OTROS: %d archivos\n", contador.getOrDefault("otros", 0)));

        int total = contador.values().stream().mapToInt(Integer::intValue).sum();
        areaResultados.append(String.format("\nTOTAL DE ARCHIVOS: %d\n", total));
    }
    
}
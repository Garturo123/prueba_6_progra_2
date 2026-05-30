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
    
    private JTextField ruta, contiene;
    private JTextArea lista;
    private JLabel Estado;
    
    public  Prueba_6_Progra_2() {
        setTitle("Analizador de Archivos - Recursivo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JPanel panelEntrada = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panelEntrada.add(new JLabel("Directorio raiz:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        ruta = new JTextField();
        ruta.putClientProperty("JTextField.placeholderText", "Ej: C:\\Users\\Usuario\\Documentos");
        panelEntrada.add(ruta, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JButton btnExplorar = new JButton("Explorar");
        panelEntrada.add(btnExplorar, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelEntrada.add(new JLabel("Texto de busqueda:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;
        contiene = new JTextField();
        contiene.putClientProperty("JTextField.placeholderText", "Ej: informe");
        panelEntrada.add(contiene, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JButton btnBuscar = new JButton("Buscar");
        panelEntrada.add(btnBuscar, gbc);
        
        mainPanel.add(panelEntrada, BorderLayout.NORTH);
        
        lista = new JTextArea();
        lista.setEditable(false);
        JScrollPane scrollResultados = new JScrollPane(lista);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Resultados"));
        mainPanel.add(scrollResultados, BorderLayout.CENTER);
        
        Estado = new JLabel("Listo. Seleccione un directorio y un texto de bussqueda.");
        Estado.setBorder(new EmptyBorder(5, 5, 5, 5));
        mainPanel.add(Estado, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        btnExplorar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                chooser.setDialogTitle("Seleccionar directorio raíz");
                if (chooser.showOpenDialog( Prueba_6_Progra_2.this) == JFileChooser.APPROVE_OPTION) {
                    File selectedDir = chooser.getSelectedFile();
                    ruta.setText(selectedDir.getAbsolutePath());
                }
            }
        });
        
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Analisis();
            }
        });
    }
    
    private void Analisis() {
        lista.setText("");
        
        String rutaRaiz = ruta.getText().trim();
        String textoBusqueda = contiene.getText().trim();
        
        if (rutaRaiz.isEmpty()) {
            mostrarError("Debe ingresar una ruta de directorio.");
            return;
        }
        
        File directorioRaiz = new File(rutaRaiz);
        
        if (!directorioRaiz.exists()) {
            mostrarError("ERROR: La ruta '" + rutaRaiz + "' no existe.");
            return;
        }
        
        if (!directorioRaiz.isDirectory()) {
            mostrarError("ERROR: La ruta '" + rutaRaiz + "' no es un directorio valido.");
            return;
        }
        
        if (textoBusqueda.isEmpty()) {
            mostrarError("Debe ingresar un texto de busqueda.");
            return;
        }
        
        Estado.setText("Analizando... Esto puede tomar unos segundos.");
        lista.setText("=== ANALIZANDO DIRECTORIO ===\n");
        lista.append("Ruta: " + directorioRaiz.getAbsolutePath() + "\n");
        lista.append("Buscando: \"" + textoBusqueda + "\"\n");
        lista.append("────────────────────────────────────────────\n\n");
        
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() {
                Map<String, Integer> contador = new HashMap<>();

                long inicio = System.currentTimeMillis();
                publish("Iniciando recorrido recursivo del directorio...\n");
                publish("Explorando: " + directorioRaiz.getAbsolutePath() + "\n\n");

                contarExtensionesRecursivo(directorioRaiz, contador);

                long fin = System.currentTimeMillis();
                publish(String.format("Tiempo de analisis: %d ms\n\n", (fin - inicio)));

                publish("\n=== RESULTADO DEL CONTADOR ===\n");
                publish(String.format("TXT: %d archivos\n", contador.getOrDefault("txt", 0)));
                publish(String.format("JAVA: %d archivos\n", contador.getOrDefault("java", 0)));
                publish(String.format("PDF: %d archivos\n", contador.getOrDefault("pdf", 0)));
                publish(String.format("OTROS: %d archivos\n", contador.getOrDefault("otros", 0)));

                int totalArchivos = contador.values().stream().mapToInt(Integer::intValue).sum();
                publish(String.format("\nTOTAL GENERAL: %d archivos\n", totalArchivos));

                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                for (String chunk : chunks) {
                    lista.append(chunk);
                }
            }

            @Override
            protected void done() {
                Estado.setText("Analisis completado correctamente");
                lista.append("\nFin del analisis recursivo.\n");
            }
        };
        
        worker.execute();
    }
    
    private void mostrarError(String mensaje) {
        Estado.setText(mensaje);
        lista.setText( mensaje + "\n\nPor favor, corrija los datos e intente nuevamente.");
        JOptionPane.showMessageDialog(this, mensaje, "Error de validacion", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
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
        if (archivo == null || !archivo.exists()) {
            return;
        }

        if (archivo.isFile()) {
            String nombre = archivo.getName();
            String extension = getExtension(nombre);

            contador.put(extension, contador.getOrDefault(extension, 0) + 1);
        } 
        else if (archivo.isDirectory()) {
            File[] hijos = archivo.listFiles();

            if (hijos == null) {
                return;
            }

            for (File hijo : hijos) {
                contarExtensionesRecursivo(hijo, contador);
            }
        }
    }


    private String getExtension(String nombreArchivo) {
        int ultimoPunto = nombreArchivo.lastIndexOf('.');

        if (ultimoPunto == -1 || ultimoPunto == 0) {
            return "otros";
        }

        String extension = nombreArchivo.substring(ultimoPunto + 1).toLowerCase();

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
        lista.append("\n=== RESUMEN DE ARCHIVOS POR EXTENSION ===\n");
        lista.append(String.format("TXT: %d archivos\n", contador.getOrDefault("txt", 0)));
        lista.append(String.format("JAVA: %d archivos\n", contador.getOrDefault("java", 0)));
        lista.append(String.format("PDF: %d archivos\n", contador.getOrDefault("pdf", 0)));
        lista.append(String.format("OTROS: %d archivos\n", contador.getOrDefault("otros", 0)));

        int total = contador.values().stream().mapToInt(Integer::intValue).sum();
        lista.append(String.format("\nTOTAL DE ARCHIVOS: %d\n", total));
    }
    
}
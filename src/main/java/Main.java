import org.json.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class Main extends JFrame {

    private JTextArea area;

    public Main() {
        setTitle("Pokédex");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Botones del menu
        JButton btnTodos = new JButton("Ver N pokémon");
        JButton btnUno   = new JButton("Ver pokémon por ID");
        area = new JTextArea();
        area.setEditable(false);

        JPanel panel = new JPanel();
        panel.add(btnTodos);
        panel.add(btnUno);

        add(panel, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
        setVisible(true);

        btnTodos.addActionListener(e -> verTodos());
        btnUno.addActionListener(e -> verUno());
    }

    private String fetch(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String linea;
        while ((linea = reader.readLine()) != null) sb.append(linea);
        reader.close();
        return sb.toString();
    }

    private void verTodos() {
        String input = JOptionPane.showInputDialog(this, "¿Cuántos pokémon quieres ver?");
        if (input == null) return;
        int n = Integer.parseInt(input);
        new Thread(() -> {
            try {
                JSONObject json = new JSONObject(fetch("https://pokeapi.co/api/v2/pokemon?limit=" + n));
                JSONArray lista = json.getJSONArray("results");
                StringBuilder sb = new StringBuilder("Pokémon:\n\n");
                for (int i = 0; i < lista.length(); i++) {
                    sb.append((i+1)).append(". ")
                            .append(lista.getJSONObject(i).getString("name"))
                            .append("\n");
                }
                SwingUtilities.invokeLater(() -> area.setText(sb.toString()));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }).start();
    }

    private void verUno() {
        String input = JOptionPane.showInputDialog(this, "Introduce el ID del pokémon:");
        if (input == null) return;
        new Thread(() -> {
            try {
                JSONObject json = new JSONObject(fetch("https://pokeapi.co/api/v2/pokemon-species/" + input + "/"));
                String nombre = json.getString("name");
                JSONArray habilidades = json.getJSONArray("egg_groups");
                StringBuilder sb = new StringBuilder("Nombre: " + nombre + "\n\nGrupos huevo:\n");
                for (int i = 0; i < habilidades.length(); i++) {
                    sb.append("- ").append(habilidades.getJSONObject(i).getString("name")).append("\n");
                }
                // Abilities desde endpoint pokemon
                JSONObject poke = new JSONObject(fetch("https://pokeapi.co/api/v2/pokemon/" + input + "/"));
                JSONArray abilities = poke.getJSONArray("abilities");
                sb.append("\nAbilities:\n");
                for (int i = 0; i < abilities.length(); i++) {
                    sb.append("- ").append(abilities.getJSONObject(i).getJSONObject("ability").getString("name")).append("\n");
                }
                SwingUtilities.invokeLater(() -> area.setText(sb.toString()));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MovieManagement extends JFrame {

    private static final String URL =
        "jdbc:sqlserver://localhost:1109;"
        + "databaseName=moviedb;"
        + "encrypt=true;"
        + "trustServerCertificate=true;";

    private static final String USER = "sa";


    private static final String PASSWORD = "Adelina!@#$%67890";

    private Connection conn;
    private DefaultTableModel model;
    private JTable table;

    public MovieManagement() {
        setTitle("Movie Management System");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Database connection failed: " + e.getMessage());
            return;
        }

        model = new DefaultTableModel(
            new String[]{"ID", "Title", "Director", "Genre", "Year"}, 0
        );
        table = new JTable(model);

        JButton displayButton = new JButton("Display Movies");
        JButton addButton = new JButton("Add Movie");
        JButton deleteButton = new JButton("Delete Movie");

        JPanel buttons = new JPanel();
        buttons.add(displayButton);
        buttons.add(addButton);
        buttons.add(deleteButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        // Create menu bar
JMenuBar menuBar = new JMenuBar();

JMenu menu = new JMenu("Movies");

JMenuItem displayItem = new JMenuItem("Display Movies");
JMenuItem addItem = new JMenuItem("Add Movie");
JMenuItem deleteItem = new JMenuItem("Delete Movie");
JMenuItem exitItem = new JMenuItem("Exit");
JMenuItem aboutItem = new JMenuItem("About");

// Add options to menu
menu.add(displayItem);
menu.add(addItem);
menu.add(deleteItem);
menu.addSeparator();
menu.add(exitItem);
menu.addSeparator();
menu.add(aboutItem);

menuBar.add(menu);
setJMenuBar(menuBar);

// Menu actions
displayItem.addActionListener(e -> displayMovies());
addItem.addActionListener(e -> addMovie());
deleteItem.addActionListener(e -> deleteMovie());
exitItem.addActionListener(e -> dispose());
aboutItem.addActionListener(e -> {
    JOptionPane.showMessageDialog(
        this,
        "MOVIE MANAGEMENT SYSTEM\n\n"
        + "Student Name: Adelina Asipova\n"
        + "Student ID: 24180117\n"
        + "Project Topic: Movie Management System\n"
        + "Database: Microsoft SQL Server\n"
        + "Programming Language: Java\n",
        "About My Project",
        JOptionPane.INFORMATION_MESSAGE
    );
});

        displayButton.addActionListener(e -> displayMovies());
        addButton.addActionListener(e -> addMovie());
        deleteButton.addActionListener(e -> deleteMovie());

        displayMovies();
        setVisible(true);
    }

    private void displayMovies() {
        model.setRowCount(0);

        String sql = "SELECT * FROM movies";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("director"),
                    rs.getString("genre"),
                    rs.getInt("release_year")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addMovie() {
        JTextField title = new JTextField();
        JTextField director = new JTextField();
        JTextField genre = new JTextField();
        JTextField year = new JTextField();

        Object[] fields = {
            "Movie title:", title,
            "Director:", director,
            "Genre:", genre,
            "Release year:", year
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Add New Movie",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String sql = "INSERT INTO movies "
            + "(title, director, genre, release_year) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title.getText());
            stmt.setString(2, director.getText());
            stmt.setString(3, genre.getText());
            stmt.setInt(4, Integer.parseInt(year.getText()));

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Movie added successfully!");
            displayMovies();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid year!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteMovie() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a movie from the table first.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this, "Delete this movie?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM movies WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Movie deleted successfully!");
            displayMovies();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieManagement());
    }
}


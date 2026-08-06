import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.DriverManager;
import java.sql.*;
import java.sql.*;
class ConnexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/elevage_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "hawa221"; // à remplacer par le mot de passe MySQL local

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

interface Vaccinable {
    boolean estVaccine();
    void vacciner();
}

abstract class Animal implements Vaccinable {
    protected String id;
    protected double poids;
    protected int age;
    protected boolean vaccine = false;

    public Animal(String id, double poids, int age) {
        this.id = id;
        this.poids = poids;
        this.age = age;
    }

    public abstract String crier();
    public abstract double productionJournaliere();

    @Override
    public boolean estVaccine() {
        return vaccine;
    }

    @Override
    public void vacciner() {
        vaccine = true;
    }

    public void afficher() {
        System.out.println("Identifiant:" + id);
        System.out.println("Type de cris:" + crier());
        System.out.println("Production journaliere:" + productionJournaliere());
        if (vaccine) {
            System.out.println("L'animal est vacciné");
        } else {
            System.out.println("L'animal n'est pas vacciné");
        }
    }
}

class Vache extends Animal {
    private double litresParjour;

    public Vache(String id, double poids, int age, double litres) {
        super(id, poids, age);
        this.litresParjour = litres;
    }

    @Override
    public String crier() {
        return "Meuh";
    }

    @Override
    public double productionJournaliere() {
        return litresParjour;
    }
}

class Poule extends Animal {
    private double oeufsParjour;

    public Poule(String id, double poids, int age, int oeufs) {
        super(id, poids, age);
        this.oeufsParjour = oeufs;
    }

    @Override
    public String crier() {
        return "cot cot";
    }

    @Override
    public double productionJournaliere() {
        return oeufsParjour;
    }
}

class Mouton extends Animal {
    private double laineParjour;

    public Mouton(String id, double poids, int age, double laineParjour) {
        super(id, poids, age);
        this.laineParjour = laineParjour;
    }

    @Override
    public String crier() {
        return "Béééé";
    }

    @Override
    public double productionJournaliere() {
        return laineParjour;
    }
}
class AnimalDAO {
    public void ajouter(Animal a) {
        String sql = "INSERT INTO animaux (id, type, poids, age, production, vaccine) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, a.id);
            stmt.setString(2, a.getClass().getSimpleName());
            stmt.setDouble(3, a.poids);
            stmt.setInt(4, a.age);
            stmt.setDouble(5, a.productionJournaliere());
            stmt.setBoolean(6, a.estVaccine());

            stmt.executeUpdate();
        }
        catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de l'animal " + a.id + " : " + e.getMessage());
        }
    }
    public void vacciner(String id) {
        String sql = "UPDATE animaux SET vaccine = TRUE WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vaccination de " + id + " : " + e.getMessage());   }  
    }

    public void vaccinerTous() {
        String sql = "UPDATE animaux SET vaccine = TRUE";
        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vaccination générale : " + e.getMessage());
        }
    }

    public List<Animal> listerTous() {
        List<Animal> resultat = new ArrayList<>();
        String sql = "SELECT * FROM animaux";
        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                resultat.add(construireAnimal(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des animaux : " + e.getMessage());
        }
        return resultat;
    }

    public List<Animal> listerNonVaccines() {
        List<Animal> resultat = new ArrayList<>();
        String sql = "SELECT * FROM animaux WHERE vaccine = FALSE";
        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                resultat.add(construireAnimal(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des non-vaccinés : " + e.getMessage());
        }
        return resultat;
    }
    public double productionTotale() {
        String sql = "SELECT SUM(production) AS total FROM animaux";
        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors du calcul de la production totale : " + e.getMessage());
        }
        return 0.0;
    }

    private Animal construireAnimal(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String type = rs.getString("type");
        double poids = rs.getDouble("poids");
        int age = rs.getInt("age");
        double production = rs.getDouble("production");
        boolean vaccine = rs.getBoolean("vaccine");

        Animal a;
        switch (type) {
            case "Vache":
                a = new Vache(id, poids, age, production);
                break;
            case "Poule":
                a = new Poule(id, poids, age, (int) production);
                break;
            case "Mouton":
                a = new Mouton(id, poids, age, production);
                break;
            default:
                throw new IllegalArgumentException("Type d'animal inconnu en base : " + type);
        }
        if (vaccine) {
            a.vacciner();
        }
        return a;
    }
}
class Elevage {
    private AnimalDAO dao = new AnimalDAO();

    public void ajouter(Animal a) {
        dao.ajouter(a);
    }

    public double productionTotale() {
        return dao.productionTotale();
    }

    public void listerNonVaccines() {
        List<Animal> nonVaccines = dao.listerNonVaccines();
        for (Animal a : nonVaccines) {
            a.afficher();
        }
    }

    public void vaccinerTous() {
        dao.vaccinerTous();
    }

    public void afficherTous() {
        List<Animal> tous = dao.listerTous();
        for (Animal a : tous) {
            a.afficher();
        }
    }
}
class Test1 {
    public static void main(String[] args) {
        Elevage elevage = new Elevage();

        Animal v1 = new Vache("A1", 550.0, 36, 18.5);
        Animal v2 = new Vache("A2", 700.0, 24, 15.5);
        Animal p1 = new Poule("B1", 3.0, 8, 15);
        Animal p2 = new Poule("B2", 2.5, 6, 9);
        Animal m1 = new Mouton("C1", 60.0, 18, 120.0);

        Animal[] animaux = {v1, v2, p1, p2, m1};
        for (Animal a : animaux) {
            elevage.ajouter(a);
        }

        AnimalDAO dao = new AnimalDAO();
        dao.vacciner("A1");
        dao.vacciner("B1");

        System.out.println("=== Tous les animaux (depuis la base) ===");
        elevage.afficherTous();

        System.out.println("\nLa production totale est: " + elevage.productionTotale());

        System.out.println("\nLes non vaccinés sont:");
        elevage.listerNonVaccines();

        elevage.vaccinerTous();

        System.out.println("\nLes non vaccinés apres:");
        elevage.listerNonVaccines();
    }
}

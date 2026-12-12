package ma.emsi.gestion;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EtudiantFichierService {

    private final Path dossierData;
    private final Path fichierCSV;
    private final Path dossierBackup;
    private final Path fichierBackup;

    private boolean erreursImport = false;

    public EtudiantFichierService() throws IOException {

        dossierData = Path.of("data");
        fichierCSV = dossierData.resolve("etudiants.csv");

        dossierBackup = Path.of("backup");
        fichierBackup = dossierBackup.resolve("etudiants_backup.csv");

        Files.createDirectories(dossierData);
        Files.createDirectories(dossierBackup);

        if (Files.exists(fichierCSV)) {
            System.out.println("Fichier CSV existant : " + fichierCSV);
        } else {
            System.out.println("Le fichier CSV sera cree lors du premier export");
        }
    }

    // Vérifier les données de chaque étudiant
    private void validerEtudiant(Etudiant e) {
        if (e == null) {
            throw new IllegalArgumentException("Etudiant null");
        }
        String nom = e.getNom();
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Nom vide");
        }
        if (nom.contains(";") || nom.contains("\"") || nom.contains("\n") || nom.contains("\r")) {
            throw new IllegalArgumentException("Nom contenant un caractere interdit");
        }

        double note = e.getNote();
        if (!Double.isFinite(note) || note < 0 || note > 20) {
            throw new IllegalArgumentException("Note invalide : " + note);
        }
    }
    // Exporter les étudiants dans le fichier CSV
    public void exporter(List<Etudiant> etudiants) throws IOException {
        if (etudiants == null) {
            throw new IllegalArgumentException("Liste des etudiants null");
        }
        Set<Integer> ids = new HashSet<>();

        // Vérifier les données avant l'écriture
        for (Etudiant e : etudiants) {
            validerEtudiant(e);
            if (!ids.add(e.getId())) {
                throw new IllegalArgumentException("ID duplique : " + e.getId());
            }
        }

        // Écriture du fichier CSV
        try (BufferedWriter writer = Files.newBufferedWriter(fichierCSV, StandardCharsets.UTF_8)) {
            writer.write("id;nom;note");
            writer.newLine();
            for (Etudiant e : etudiants) {
                writer.write(e.getId() + ";" + e.getNom() + ";" + Double.toString(e.getNote()));
                writer.newLine();
            }
        }
        System.out.println("Exportation CSV reussie");

        // Creer une copie de sauvegarde
        Files.copy(fichierCSV,fichierBackup,StandardCopyOption.REPLACE_EXISTING);

        // Verifier que les deux fichiers sont identiques
        if (Files.mismatch(fichierCSV, fichierBackup) == -1) {
            System.out.println("Sauvegarde verifiee avec succes");
        } else {
            throw new IOException("Les fichiers ne sont pas identiques");
        }
    }

    // Importer les etudiants depuis le fichier CSV
    public List<Etudiant> importer() throws IOException {
        List<Etudiant> etudiants = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        erreursImport = false;

        // Verifier si le fichier existe
        if (!Files.exists(fichierCSV)) {
            System.out.println("Fichier absent : liste vide");
            return etudiants;
        }

        // Lecture du fichier CSV
        try (BufferedReader reader = Files.newBufferedReader(fichierCSV, StandardCharsets.UTF_8)) {
            String entete = reader.readLine();
            if (entete == null) {
                throw new IOException("Le fichier CSV est vide");
            }
            if (!entete.equals("id;nom;note")) {
                throw new IOException("En tete CSV incorrect");
            }

            String ligne;
            int numeroLigne = 1;
            while ((ligne = reader.readLine()) != null) {
                numeroLigne++;

                // Ignorer les lignes blanches
                if (ligne.isBlank()) {
                    continue;
                }
                try {
                    String[] colonnes = ligne.split(";", -1);
                    if (colonnes.length != 3) {
                        throw new IllegalArgumentException("Nombre de colonnes incorrect");
                    }
                    int id = Integer.parseInt(colonnes[0]);
                    String nom = colonnes[1];
                    double note = Double.parseDouble(colonnes[2]);

                    Etudiant e = new Etudiant(id, nom, note);
                    validerEtudiant(e);

                    // Vérifier les doublons
                    if (ids.contains(id)) {
                        throw new IllegalArgumentException("ID deja present : " + id);
                    }
                    ids.add(id);
                    etudiants.add(e);
                } catch (IllegalArgumentException ex) {
                    erreursImport = true;
                    System.err.println("Erreur ligne " + numeroLigne + " : " + ex.getMessage()
                    );
                }
            }
        }
        System.out.println("Importation terminee : " + etudiants.size() + " étudiant valide");
        return etudiants;
    }
    // Récuperer les etudiants
    public List<Etudiant> lister() throws IOException {
        return importer();
    }
    // Vérifier les erreurs d'importation
    public boolean contientErreursImport() {
        return erreursImport;
    }
}

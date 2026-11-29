package io.github.elverovski.scolaris.repository;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Persiste une liste d'objets dans un fichier JSON.
 *
 * <p>Si le fichier n'existe pas encore, les données d'exemple fournies avec
 * l'application ({@code data/<fichier>} dans les ressources) sont utilisées.</p>
 *
 * @param <T> type des éléments stockés
 */
public class JsonRepository<T> {

    private static final String DOSSIER_EXEMPLES = "/io/github/elverovski/scolaris/data/";
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path fichier;
    private final String ressourceExemple;
    private final JavaType typeListe;

    public JsonRepository(Path dossier, String nomFichier, Class<T> type) {
        this.fichier = dossier.resolve(nomFichier);
        this.ressourceExemple = DOSSIER_EXEMPLES + nomFichier;
        this.typeListe = MAPPER.getTypeFactory().constructCollectionType(List.class, type);
    }

    /** Charge tous les éléments du fichier, ou les données d'exemple au premier lancement. */
    public List<T> chargerTout() {
        try {
            if (Files.exists(fichier)) {
                return MAPPER.readValue(fichier.toFile(), typeListe);
            }
            try (InputStream exemple = JsonRepository.class.getResourceAsStream(ressourceExemple)) {
                return exemple == null ? List.of() : MAPPER.readValue(exemple, typeListe);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire " + fichier, e);
        }
    }

    /** Remplace le contenu du fichier par la liste donnée. */
    public void sauvegarder(List<T> elements) {
        try {
            Files.createDirectories(fichier.getParent());
            MAPPER.writeValue(fichier.toFile(), elements);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'écrire " + fichier, e);
        }
    }
}

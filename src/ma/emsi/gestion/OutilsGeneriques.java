package ma.emsi.gestion;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class OutilsGeneriques {

    // Exercice 2 : rechercher le premier element qui satisfait une condition
    public static <T> Optional<T> trouverPremier(
            List<T> elements,
            Predicate<T> condition) {
        for (T element : elements) {
            if (condition.test(element)) {
                return Optional.of(element);
            }
        }

        return Optional.empty();
    }

    // Exercice 3 : copier les elements d'une liste vers une autre
    public static <T> void copier(
            List<? extends T> source,
            List<? super T> destination) {

        for (T element : source) {
            destination.add(element);
        }
    }
}

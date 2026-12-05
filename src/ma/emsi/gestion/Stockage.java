package ma.emsi.gestion;
import java.util.List;

public interface Stockage<T> {

    void ajouter(T element);
    List<T> lister();
}

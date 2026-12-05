package ma.emsi.gestion;
import java.util.ArrayList;
import java.util.List;

public class StockageMemoire<T> implements Stockage<T> {

    private final List<T> elements = new ArrayList<>();

    @Override
    public void ajouter(T element) {
        elements.add(element);
    }

    @Override
    public List<T> lister() {
        return new ArrayList<>(elements);
    }
}

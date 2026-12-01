package mx.cinemex.modelo.tmdb;

/** Un género tal como lo devuelve TMDB (/genre/movie/list). */
public class GeneroTmdb {

    private int id;
    private String name;

    public GeneroTmdb(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return name;
    }

    // Asi se muestra en el ComboBox del filtro
    @Override
    public String toString() {
        return name;
    }
}

package app.models;

public class Obra {

    private int    id;
    private String titulo;
    private String autor;
    private double precio;
    private int    stock;

    public Obra(int id, String titulo, String autor, double precio, int stock) {
        this.id     = id;
        this.titulo = titulo;
        this.autor  = autor;
        this.precio = precio;
        this.stock  = stock;
    }

    // Getters
    public int    getId()     { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor()  { return autor; }
    public double getPrecio() { return precio; }
    public int    getStock()  { return stock; }

    // Setters (necesarios para actualizar desde Admin)
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setAutor(String autor)   { this.autor  = autor; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setStock(int stock)      { this.stock  = stock; }
}

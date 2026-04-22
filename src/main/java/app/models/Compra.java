package app.models;

public class Compra {

    private int    id;
    private String usuario;
    private String obra;
    private double total;
    private String fecha;

    public Compra(int id, String usuario, String obra, double total, String fecha) {
        this.id      = id;
        this.usuario = usuario;
        this.obra    = obra;
        this.total   = total;
        this.fecha   = fecha;
    }

    public int    getId()      { return id; }
    public String getUsuario() { return usuario; }
    public String getObra()    { return obra; }
    public double getTotal()   { return total; }
    public String getFecha()   { return fecha; }
}

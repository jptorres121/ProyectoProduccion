package app.models;

public class Usuario {

    private int id;
    private String nombre;
    private String email;
    private boolean habilitado;

    public Usuario(int id, String nombre, String email, boolean habilitado) {
        this.id         = id;
        this.nombre     = nombre;
        this.email      = email;
        this.habilitado = habilitado;
    }

    public int     getId()          { return id; }
    public String  getNombre()      { return nombre; }
    public String  getEmail()       { return email; }
    public boolean isHabilitado()   { return habilitado; }

    public void setNombre(String nombre)          { this.nombre     = nombre; }
    public void setEmail(String email)            { this.email      = email; }
    public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }

    @Override
    public String toString() { return nombre; }
}

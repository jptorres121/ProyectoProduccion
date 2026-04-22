package app.database;

import app.models.Compra;
import app.models.Obra;
import app.models.Usuario;

import java.util.ArrayList;
import java.util.List;

public class BaseDatosSimulada {

    // ── OBRAS ──────────────────────────────────────────────
    public static List<Obra> obras = new ArrayList<>();

    static {
        obras.add(new Obra(1, "Satanás",                    "Mario Mendoza", 45000, 10));
        obras.add(new Obra(2, "Akasha",                     "Mario Mendoza", 38000,  8));
        obras.add(new Obra(3, "Scorpio City",               "Mario Mendoza", 42000,  6));
        obras.add(new Obra(4, "La melancolía de los feos",  "Mario Mendoza", 39000,  7));
        obras.add(new Obra(5, "Relato de un asesino",       "Mario Mendoza", 41000,  5));
    }

    public static List<Obra> getObras() { return obras; }

    // ── USUARIOS ───────────────────────────────────────────
    public static List<Usuario> usuarios = new ArrayList<>();

    static {
        usuarios.add(new Usuario(1, "Carlos Ramírez",    "carlos@email.com",  true));
        usuarios.add(new Usuario(2, "Ana Lucía Torres",  "ana@email.com",     true));
        usuarios.add(new Usuario(3, "Miguel Ángel Peña", "miguel@email.com",  true));
    }

    public static List<Usuario> getUsuarios() { return usuarios; }

    // ── COMPRAS ────────────────────────────────────────────
    public static List<Compra> compras = new ArrayList<>();

    static {
        compras.add(new Compra(1, "Carlos Ramírez",    "Satanás",                   45000, "2026-04-01"));
        compras.add(new Compra(2, "Ana Lucía Torres",  "Akasha",                    38000, "2026-04-03"));
        compras.add(new Compra(3, "Miguel Ángel Peña", "Scorpio City",              42000, "2026-04-05"));
        compras.add(new Compra(4, "Carlos Ramírez",    "La melancolía de los feos", 39000, "2026-04-08"));
        compras.add(new Compra(5, "Ana Lucía Torres",  "Relato de un asesino",      41000, "2026-04-10"));
        compras.add(new Compra(6, "Miguel Ángel Peña", "Satanás",                   45000, "2026-04-12"));
        compras.add(new Compra(7, "Ana Lucía Torres",  "Scorpio City",              42000, "2026-04-15"));
    }

    public static List<Compra> getCompras() { return compras; }
}

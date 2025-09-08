package dominio;

import java.util.Objects;
import tads.*;

public class Sala implements Comparable<Sala> {

    private String nombre;
    private int capacidad;
    private ListaN<Evento> eventos;

    public Sala(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.eventos = new ListaN<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public ListaN<Evento> getEventos() {
        return eventos;
    }

    @Override
    public String toString() {
        return nombre + "-" + capacidad;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Sala other = (Sala) obj;
        if (this.capacidad != other.capacidad) {
            return false;
        }
        return Objects.equals(this.nombre, other.nombre);
    }

    @Override
    public int compareTo(Sala o) {
        return this.getNombre().compareTo(o.getNombre());
    }

}

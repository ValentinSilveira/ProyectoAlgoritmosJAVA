package dominio;

import java.util.Objects;
import tads.*;

public class Cliente implements Comparable<Cliente> {

    private String nombre;
    private String cedula;

    public Cliente(String nombre, String cedula) {

        this.nombre = nombre;
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    @Override
    public String toString() {
        return cedula + "-" + nombre;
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
        final Cliente other = (Cliente) obj;
        if (!Objects.equals(this.nombre, other.nombre)) {
            return false;
        }
        return Objects.equals(this.cedula, other.cedula);
    }

    @Override
    public int compareTo(Cliente o) {
        return this.getCedula().compareTo(o.getCedula());
    }

}

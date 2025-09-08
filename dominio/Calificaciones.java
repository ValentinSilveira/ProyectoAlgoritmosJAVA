
package dominio;
import java.util.Objects;
import tads.*;
/**
 *
 * @author Equipo
 */
public class Calificaciones implements Comparable<Calificaciones>{
    
    private Cliente cliente;
    private int puntaje;
    private String comentario;

    public Calificaciones(Cliente cliente, int puntaje, String comentario) {
        this.cliente = cliente;
        this.puntaje = puntaje;
        this.comentario = comentario;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public String getComentario() {
        return comentario;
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
        final Calificaciones other = (Calificaciones) obj;
        if (this.puntaje != other.puntaje) {
            return false;
        }
        return Objects.equals(this.cliente, other.cliente);
    }

    
    @Override
    public String toString() {
        return "Calificaciones{" + "cliente=" + cliente + ", puntaje=" + puntaje + ", comentario=" + comentario + '}';
    }
    
    @Override
    public int compareTo(Calificaciones o) {
        return this.getCliente().compareTo(o.getCliente());
    }
    
}

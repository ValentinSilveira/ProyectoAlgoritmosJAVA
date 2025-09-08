package dominio;

import java.time.LocalDate;
import java.util.Objects;
import tads.ListaN;
import tads.Cola;

public class Evento implements Comparable<Evento> {

    private String codigo;
    private String descripcion;
    private int aforoNecesario;
    private LocalDate fecha;
    private Sala salaAsignada;
    private ListaN<Entrada> entradasVendidas;
    private Cola<Cliente> colaespera;
    private ListaN<Calificaciones> calificaciones;

    public Evento(String codigo, String descripcion, int aforoNecesario, LocalDate fecha) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.aforoNecesario = aforoNecesario;
        this.entradasVendidas = new ListaN<>();
        this.colaespera = new Cola<>();
        this.fecha = fecha;
        this.calificaciones = new ListaN<>();
    }

    public boolean comprarEntrada(Cliente cliente) {
        if (entradasVendidas.largo() < aforoNecesario) {
            entradasVendidas.agregar(new Entrada(cliente));
            return true;
        } else {
            colaespera.encolar(cliente);
            return false;
        }
    }

    public boolean devolverEntrada(String cedula) {
        for (int i = 0; i < entradasVendidas.largo(); i++) {
            if (entradasVendidas.obtenerPorIndice(i).getCliente().getCedula().equals(cedula)) {
                entradasVendidas.eliminarPorIndice(i);
                if (!colaespera.esVacia()) {
                    Cliente nuevo = colaespera.desencolar();
                    entradasVendidas.agregar(new Entrada(nuevo));
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    public void agregarCalificacion(Cliente cliente, int puntaje, String comentario) {
        Calificaciones nuevaCalificacion = new Calificaciones(cliente, puntaje, comentario);
        calificaciones.agregar(nuevaCalificacion);
    }

    public boolean yaCalifico(String cedula) {
        for (int i = 0; i < calificaciones.largo(); i++) {
            Calificaciones c = calificaciones.obtenerPorIndice(i);
            if (c.getCliente().getCedula().equals(cedula)) {
                return true;
            }
        }
        return false;
    }

    public ListaN<Calificaciones> getCalificaciones() {
        return calificaciones;
    }

    public ListaN<Entrada> getEntradasVendidas() {
        return entradasVendidas;
    }

    public void setEntradasVendidas(ListaN<Entrada> entradasVendidas) {
        this.entradasVendidas = entradasVendidas;
    }

    public Cola<Cliente> getColaespera() {
        return colaespera;
    }

    public void setColaespera(Cola<Cliente> colaespera) {
        this.colaespera = colaespera;
    }

    public void setSalaAsignada(Sala sala) {
        this.salaAsignada = sala;
    }

    public Sala getSalaAsignada() {
        return salaAsignada;
    }

    public int getAforo() {
        return aforoNecesario;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getAforoNecesario() {
        return aforoNecesario;
    }

    public void setAforoNecesario(int aforoNecesario) {
        this.aforoNecesario = aforoNecesario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void agregarAColaEspera(Cliente cliente) {
        if (!colaesperaContiene(cliente)) {
            colaespera.encolar(cliente);
        }
    }

    public boolean colaesperaContiene(Cliente cliente) {
        Cola<Cliente> colaTemp = new Cola<>();
        boolean encontrado = false;

        while (!colaespera.esVacia()) {
            Cliente actual = colaespera.desencolar();
            if (actual.equals(cliente)) {
                encontrado = true;
            }
            colaTemp.encolar(actual);
        }

        while (!colaTemp.esVacia()) {
            colaespera.encolar(colaTemp.desencolar());
        }

        return encontrado;
    }

    @Override
    public String toString() {
        String sala = (salaAsignada != null) ? salaAsignada.getNombre() : "Sin sala asignada";
        return codigo + "-" + descripcion + "-" + aforoNecesario + "-"
                + fecha.getDayOfMonth() + "-" + fecha.getMonthValue() + "-" + fecha.getYear() + "-" + sala;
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
        final Evento other = (Evento) obj;
        if (this.aforoNecesario != other.aforoNecesario) {
            return false;
        }
        if (!Objects.equals(this.codigo, other.codigo)) {
            return false;
        }
        if (!Objects.equals(this.descripcion, other.descripcion)) {
            return false;
        }
        return Objects.equals(this.fecha, other.fecha);
    }

    @Override
    public int compareTo(Evento o) {
        return this.getCodigo().compareTo(o.getCodigo());
    }

}

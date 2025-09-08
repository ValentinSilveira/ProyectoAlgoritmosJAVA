package dominio;

import java.util.Objects;

public class Entrada implements Comparable<Entrada> {
    private Cliente cliente;
    private String codigoEvento;
        
    public Entrada(Cliente cliente, String codigoEvento) {
        this.cliente = cliente;
        this.codigoEvento = codigoEvento;
    }
    
    public Entrada(Cliente cliente) {
        this.cliente = cliente;
        this.codigoEvento = "";
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }    
    
    public String getCodigoEvento() {
        return codigoEvento;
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
        final Entrada other = (Entrada) obj;
        if (!Objects.equals(this.codigoEvento, other.codigoEvento)) {
            return false;
        }
        return Objects.equals(this.cliente, other.cliente);
    }

    @Override
    public String toString() {
        return "Entrada{" + "cliente=" + cliente + ", codigoEvento=" + codigoEvento + '}';
    }

    
    
    @Override
    public int compareTo(Entrada o) {
        return this.getCliente().compareTo(o.getCliente());
    }
}

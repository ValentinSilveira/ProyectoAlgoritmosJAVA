package tads;

public class Cola<T> {
    private Nodo<T> frente;
    private Nodo<T> fin;

    public Cola() {
        this.frente = null;
        this.fin = null;
    }

    public void encolar(T valor) {
        Nodo<T> nuevo = new Nodo<>(valor);
        if (fin != null) {
            fin.setSig(nuevo);
        }
        fin = nuevo;
        if (frente == null) {
            frente = nuevo;
        }
    }

    public T desencolar() {
        if (esVacia()) return null;
        T valor = frente.getDato();
        frente = frente.getSig();
        if (frente == null) fin = null;
        return valor;
    }

    public boolean esVacia() {
        return frente == null;
    }

    public void mostrar() {
        Nodo<T> actual = frente;
        while (actual != null) {
            System.out.println(actual.getDato());
            actual = actual.getSig();
        }
    }
}

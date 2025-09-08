package tads;

import dominio.Cliente;
import dominio.Evento;
import java.util.function.Predicate;

public class ListaN<T extends Comparable<T>> implements IListaSimple<T> {

    private Nodo<T> inicio;
    private int cantidadElementos = 0;

    @Override
    public void agregar(T elemento) {
        // Pre: El elemento no pued ser nulo.
        // Post: El elemento se agrega ordenado en la lista. 

        if (esVacia() || elemento.compareTo(inicio.getDato()) < 0) {
            inicio = new Nodo<>(elemento, inicio);
        } else {
            Nodo<T> aux = inicio;
            while (aux.getSig() != null && aux.getSig().getDato().compareTo(elemento) < 0) {
                aux = aux.getSig();
            }
            Nodo<T> nuevo = new Nodo<>(elemento, aux.getSig());
            aux.setSig(nuevo);
        }
        this.cantidadElementos++;
    }

    public void agregarAlInicio(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento, inicio);
        inicio = nuevo;
        cantidadElementos++;
    }

    @Override
    public void eliminar(T elemento) {

        if (inicio == null) {
            return; // lista vacia, nada para eliminar, retornamos.
        }

        if (inicio.getDato().equals(elemento)) {
            inicio = inicio.getSig();
            cantidadElementos--;
            return;
        }

        Nodo<T> auxiliar = inicio;
        while (auxiliar.getSig() != null) {
            if (auxiliar.getSig().getDato().equals(elemento)) {
                auxiliar.setSig(auxiliar.getSig().getSig());
                cantidadElementos--;
                return;
            }
            auxiliar = auxiliar.getSig();
        }
    }

    public T eliminarUltimo() {
        if (inicio == null) {
            return null;
        }
        if (inicio.getSig() == null) {
            T dato = inicio.getDato();
            inicio = null;
            cantidadElementos--;
            return dato;
        }
        Nodo<T> actual = inicio;
        Nodo<T> anterior = null;
        while (actual.getSig() != null) {
            anterior = actual;
            actual = actual.getSig();
        }
        if (anterior != null) {
            anterior.setSig(null);
        }
        cantidadElementos--;
        return actual.getDato();
    }

    @Override
    public T obtener(T elemento) {
        Nodo<T> auxiliar = inicio;
        while (auxiliar != null) {
            if (auxiliar.getDato().equals(elemento)) {
                return auxiliar.getDato();
            }
            auxiliar = auxiliar.getSig();
        }
        return null;
    }

    public T buscarPor(Predicate<T> criterio) {
        Nodo<T> aux = inicio;
        while (aux != null) {
            if (criterio.test(aux.getDato())) {
                return aux.getDato();
            }
            aux = aux.getSig();
        }
        return null;
    }


    @Override
    public boolean existe(T elemento) {
        Nodo<T> auxiliar = inicio;
        while (auxiliar != null) {
            if (auxiliar.getDato().equals(elemento)) {
                return true;
            }
            auxiliar = auxiliar.getSig();
        }
        return false;
    }

    @Override
    public int largo() {
        return cantidadElementos;
    }

    @Override
    public boolean esVacia() {
        return this.cantidadElementos == 0;
    }

    @Override
    public T obtenerPorIndice(int indice) {

        Nodo<T> auxiliar = inicio;
        int cont = 0;
        while (cont < indice) {
            cont++;
            auxiliar = auxiliar.getSig();
        }
        return auxiliar.getDato();
    }

    public T eliminarPorIndice(int indice) {
        if (indice < 0 || indice >= cantidadElementos) {
            return null; // Índice fuera de rango
        }

        Nodo<T> actual = inicio;
        T dato;

        if (indice == 0) {
            dato = inicio.getDato();
            inicio = inicio.getSig();
            cantidadElementos--;
            return dato;
        }

        Nodo<T> anterior = null;
        int contador = 0;

        while (contador < indice) {
            anterior = actual;
            actual = actual.getSig();
            contador++;
        }

        dato = actual.getDato();
        anterior.setSig(actual.getSig());
        cantidadElementos--;

        return dato;
    }

    @Override
    public void agregarInicio(T dato) {
        inicio = new Nodo<>(dato, inicio);
        this.cantidadElementos++;
    }

    @Override
    public void vaciar() {
        this.inicio = null;
        this.cantidadElementos = 0;
    }
}

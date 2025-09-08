package tads;


public interface IListaSimple<T> {

    void agregar(T dato);

    void eliminar(T dato);

    T obtener(T dato);

    T obtenerPorIndice(int indice);

    boolean existe(T dato);

    int largo();

    boolean esVacia();

    @Override
    public String toString();
    
    void agregarInicio(T dato);
    
    void vaciar();

}

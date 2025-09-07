package sistemaAutogestion;

import dominio.Cliente;
import dominio.Entrada;
import dominio.Sala;
import dominio.Evento;
import dominio.Calificaciones;
import tads.IListaSimple;
import tads.ListaN;

import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import tads.Cola;

public class Sistema implements IObligatorio {

    private ListaN<Cliente> clientes;
    private ListaN<Sala> salas;
    private ListaN<Evento> eventos;
    private ListaN<Entrada> comprasRealizadas;

    public Sistema() {
        clientes = new ListaN();
        salas = new ListaN();
        eventos = new ListaN();
        comprasRealizadas = new ListaN<>();
    }

    @Override
    public Retorno crearSistemaDeGestion() {
        clientes = new ListaN();
        salas = new ListaN();
        eventos = new ListaN();
        comprasRealizadas = new ListaN<>();
        return Retorno.ok();
    }

    @Override
    public Retorno registrarSala(String nombre, int capacidad) {

        Sala nuevaSala = new Sala(nombre, capacidad);
        if (nombre == null || nombre.isEmpty()) {
            return Retorno.error1();
        }
        if (capacidad <= 0) {
            return Retorno.error2();
        }
        for (int i = 0; i < salas.largo(); i++) {
            Sala existente = salas.obtenerPorIndice(i);
            if (existente.getNombre().equals(nombre)) {
                return Retorno.error1(); // Ya existe una sala con ese nombre
            }
        }
        salas.agregarAlInicio(nuevaSala);
        return Retorno.ok();
    }

    @Override
    public Retorno eliminarSala(String nombre) {
        Sala salaParaEliminar = buscarPorNombre(nombre);

        if (salaParaEliminar != null) {
            salas.eliminar(salaParaEliminar);
            return Retorno.ok("Sala eliminada: " + salaParaEliminar.toString());
        } else {
            return Retorno.error1();
        }
    }

    private Sala buscarPorNombre(String nombre) {
        for (int i = 0; i < salas.largo(); i++) {
            Sala sala = salas.obtenerPorIndice(i);
            if (sala.getNombre().equals(nombre)) {
                return sala; // Devuelve sala si se encuentra
            }
        }
        return null; // Devuelve null si no encuentra la sala
    }

    @Override
    public Retorno registrarEvento(String codigo, String descripcion, int aforoNecesario, LocalDate fecha) {
        // 1. Validar que no exista el codigo
        for (int i = 0; i < eventos.largo(); i++) {
            Evento existente = eventos.obtenerPorIndice(i);
            if (existente.getCodigo().equals(codigo)) {
                return Retorno.error1();
            }
        }
        // 2. valida que aforo no sea < 0
        if (aforoNecesario <= 0) {
            return Retorno.error2();
        }
        // 3. valida haya sala disponible para esa fecha
        Sala salaDisponible = null;
        for (int i = 0; i < salas.largo(); i++) {
            Sala sala = salas.obtenerPorIndice(i);
            if (sala.getCapacidad() >= aforoNecesario && estaSalaLibreEnFecha(sala, fecha)) {
                salaDisponible = sala;
                break;
            }
        }
        if (salaDisponible == null) {
            return Retorno.error3(); // No hay sala con capacidad suficiente
        }
        Evento nuevoEvento = new Evento(codigo, descripcion, aforoNecesario, fecha);
        nuevoEvento.setSalaAsignada(salaDisponible);
        eventos.agregar(nuevoEvento);
        salaDisponible.getEventos().agregar(nuevoEvento);

        return Retorno.ok("Evento registrado en la sala: " + salaDisponible.getNombre());
    }

    private boolean estaSalaLibreEnFecha(Sala sala, LocalDate fecha) {
        for (int i = 0; i < sala.getEventos().largo(); i++) {
            Evento ev = sala.getEventos().obtenerPorIndice(i);
            if (ev.getFecha().equals(fecha)) {
                return false; // Sala ya está ocupada en esa fecha
            }
        }
        return true; // Sala libre
    }

    @Override
    public Retorno registrarCliente(String cedula, String nombre) {
        Cliente nuevoCliente = new Cliente(nombre, cedula);
        if (nombre == "" || cedula == "" || nombre == null || cedula == null) {
            return Retorno.error3(); // verifica que nombre y cedula no este vacio ni sea null
        }
        if (!nuevoCliente.getCedula().matches("\\d{8}")) {
            return Retorno.error1(); // verifica que el largo sea de 8
        }
        if (clientes.existe(nuevoCliente)) {
            return Retorno.error2(); // verifica que no este ya registrado
        }
        clientes.agregar(nuevoCliente);
        return Retorno.ok();
    }

    @Override
    public Retorno comprarEntrada(String cedula, String codigoEvento) {
        Cliente cliente = buscarClientePorCedula(cedula);
        if (cliente == null) {
            return Retorno.error1(); // Cliente no existe
        }

        Evento evento = buscarEventoPorCodigo(codigoEvento);
        if (evento == null) {
            return Retorno.error2(); // Evento no existe
        }

        boolean vendido = evento.comprarEntrada(cliente);

        if (vendido) {
            Entrada entrada = new Entrada(cliente, codigoEvento);
            comprasRealizadas.agregar(entrada);
            return Retorno.ok("Entrada procesada para el evento " + codigoEvento);
        } else {
            return Retorno.ok("No hay entradas disponibles para el evento " + codigoEvento + ". Cliente agregado a la lista de espera");
        }
    }

    @Override
    public Retorno eliminarEvento(String codigo) {
        Evento evento = buscarEventoPorCodigo(codigo);
        if (evento == null) {
            return Retorno.error1(); // Evento no existe
        }
        if (evento.getEntradasVendidas().largo() > 0) {
            return Retorno.error2();
        }
        eventos.eliminar(evento);
        Sala sala = evento.getSalaAsignada();
        if (sala != null) {
            sala.getEventos().eliminar(evento);
        }
        return Retorno.ok("Evento eliminado correctamente: " + codigo);
    }

    @Override
    public Retorno devolverEntrada(String cedula, String codigoEvento) {
        Evento evento = buscarEventoPorCodigo(codigoEvento);
        if (evento == null) {
            return Retorno.error2(); // Evento no existe
        }
        boolean tieneEntrada = false;
        for (int i = 0; i < evento.getEntradasVendidas().largo(); i++) {
            if (evento.getEntradasVendidas().obtenerPorIndice(i).getCliente().getCedula().equals(cedula)) {
                tieneEntrada = true;
                break;
            }
        }
        if (!tieneEntrada) {
            return Retorno.error1(); // Cliente no existe
        }
        evento.devolverEntrada(cedula);
        return Retorno.ok("Entrada devuelta correctamente.");
    }

    @Override
    public Retorno calificarEvento(String cedula, String codigoEvento, int puntaje, String comentario) {
        Cliente cliente = clientes.buscarPor(c -> c.getCedula().equals(cedula));
        if (cliente == null) {
            return Retorno.error1(); // Cliente no existe
        }

        Evento evento = eventos.buscarPor(e -> e.getCodigo().equals(codigoEvento));
        if (evento == null) {
            return Retorno.error2(); // Evento no existe
        }

        if (puntaje < 1 || puntaje > 10) {
            return Retorno.error3(); // Puntaje inválido
        }

        if (evento.yaCalifico(cedula)) {
            return Retorno.error4(); // Cliente ya calificó
        }

        evento.agregarCalificacion(cliente, puntaje, comentario);
        return Retorno.ok();
    }

    @Override
    public Retorno listarSalas() {
        String valorString = "";
        if (!salas.esVacia()) {
            for (int i = 0; i < salas.largo() - 1; i++) {
                valorString += salas.obtenerPorIndice(i).toString() + "\n";
            }
            valorString += salas.obtenerPorIndice(salas.largo() - 1).toString();
        }
        return Retorno.ok(valorString);
    }

    @Override
    public Retorno listarEventos() {
        String valorString = "";
        if (!eventos.esVacia()) {
            for (int i = 0; i < eventos.largo() - 1; i++) {
                valorString += eventos.obtenerPorIndice(i).toString() + "\n";
            }
            valorString += eventos.obtenerPorIndice(eventos.largo() - 1).toString();
        }
        return Retorno.ok(valorString);
    }

    @Override
    public Retorno listarClientes() {
        String valorString = "";
        if (!clientes.esVacia()) {
            for (int i = 0; i < clientes.largo() - 1; i++) {
                valorString += clientes.obtenerPorIndice(i).toString() + "\n";
            }
            valorString += clientes.obtenerPorIndice(clientes.largo() - 1).toString();
        }
        return Retorno.ok(valorString);
    }

    @Override
    public Retorno esSalaOptima(String[][] vistaSala) {
        Retorno ret = new Retorno(Retorno.Resultado.OK);
        int columnasOptimas = 0;
        int columnas = vistaSala[0].length;
        int filas = vistaSala.length;

        for (int col = 0; col < columnas; col++) {
            String[] columna = new String[filas];

            for (int fila = 0; fila < filas; fila++) {
                columna[fila] = vistaSala[fila][col];
            }
            if (columnaEsOptima(columna)) {
                columnasOptimas++;
            }

        }
        if (columnasOptimas >= 2) {
            ret.valorString = "Es óptimo";
        } else {
            ret.valorString = "No es óptimo";
        }
        return ret;
    }

    private boolean columnaEsOptima(String[] columna) {
        int libres = 0;
        int maxOcupadosConsecutivos = 0;
        int ocupadosConsecutivos = 0;

        for (int i = 0; i < columna.length; i++) {
            String celda = columna[i];

            if (celda.equals("#")) {
                ocupadosConsecutivos = 0;
            } else if (celda.equals("X")) {
                libres++;
                ocupadosConsecutivos = 0;
            } else if (celda.equals("O")) {
                ocupadosConsecutivos++;
                if (ocupadosConsecutivos > maxOcupadosConsecutivos) {
                    maxOcupadosConsecutivos = ocupadosConsecutivos;
                }
            }
        }

        return maxOcupadosConsecutivos > libres;
    }

    @Override
    public Retorno listarClientesDeEvento(String codigo, int n) {
        Evento evento = buscarEventoPorCodigo(codigo);
        if (evento == null) {
            return Retorno.error1();
        }
        if (n <= 0) {
            return Retorno.error2();
        }
        String resultado = "";
        int limite = Math.min(n, evento.getEntradasVendidas().largo());
        for (int i = 0; i < limite; i++) {
            Cliente cliente = evento.getEntradasVendidas().obtenerPorIndice(i).getCliente();
            resultado += cliente.toString();
            if (i < limite - 1) {
                resultado += "\n";
            }
        }
        return Retorno.ok(resultado);
    }

    @Override
    public Retorno listarEsperaEvento() {
        String resultado = "";
        for (int i = 0; i < eventos.largo(); i++) {
            Evento evento = eventos.obtenerPorIndice(i);
            if (!evento.getColaespera().esVacia()) {
                resultado += evento.getCodigo() + ": ";
                Cola<Cliente> colaOriginal = evento.getColaespera();
                Cola<Cliente> auxiliar = new Cola<>();
                String clientesEnEspera = "";
                while (!colaOriginal.esVacia()) {
                    Cliente c = colaOriginal.desencolar();
                    clientesEnEspera += c.toString();
                    auxiliar.encolar(c);
                    if (!colaOriginal.esVacia()) {
                        clientesEnEspera += "\n";
                    }
                }
                while (!auxiliar.esVacia()) {
                    colaOriginal.encolar(auxiliar.desencolar());
                }
                resultado += clientesEnEspera;
                if (i < eventos.largo() - 1) {
                    resultado += "\n";
                }
            }
        }
        if (resultado.isEmpty()) {
            return Retorno.ok("No hay clientes en espera para ningun evento");
        }
        return Retorno.ok(resultado);
    }

    @Override
    public Retorno deshacerUtimasCompras(int n) {
        int deshechas = 0;
        for (int i = 0; i <= comprasRealizadas.largo() && deshechas < n; i++) {
            Entrada entrada = comprasRealizadas.eliminarUltimo();
            if (entrada != null) {
                String cedula = entrada.getCliente().getCedula();
                String codigoEvento = entrada.getCodigoEvento();
                Evento evento = buscarEventoPorCodigo(codigoEvento);
                if (evento != null) {
                    boolean exito = evento.devolverEntrada(cedula);
                    if (exito) {
                        deshechas++;
                    }
                }
            }
        }
        return Retorno.ok();
    }

    @Override
    public Retorno eventoMejorPuntuado() {
        if (eventos.esVacia()) {
            return Retorno.error1(); // No hay eventos registrados
        }

        Evento mejorEvento = null;
        double mejorPromedio = -1;

        for (int i = 0; i < eventos.largo(); i++) {
            Evento evento = eventos.obtenerPorIndice(i);
            ListaN<Calificaciones> calificaciones = evento.getCalificaciones();

            if (calificaciones != null && !calificaciones.esVacia()) {
                int total = 0;
                for (int j = 0; j < calificaciones.largo(); j++) {
                    total += calificaciones.obtenerPorIndice(j).getPuntaje();
                }
                double promedio = (double) total / calificaciones.largo();

                if (promedio > mejorPromedio) {
                    mejorPromedio = promedio;
                    mejorEvento = evento;
                }
            }
        }

        if (mejorEvento == null) {
            return Retorno.error2(); // No hay eventos calificados
        }

        return Retorno.ok(mejorEvento.getDescripcion() + " (Codigo: " + mejorEvento.getCodigo() + "), Promedio: " + mejorPromedio);
    }

    @Override
    public Retorno comprasDeCliente(String cedula) {
        ListaN<Entrada> entradasCliente = new ListaN<>();
        for (int i = 0; i < comprasRealizadas.largo(); i++) {
            Entrada entrada = comprasRealizadas.obtenerPorIndice(i);
            if (entrada.getCliente().getCedula().equals(cedula)) {
                entradasCliente.agregar(entrada);
            }
        }
        if (entradasCliente.esVacia()) {
            return Retorno.error1();
        }
        String resultado = cedula + ":\n";
        for (int i = 0; i < entradasCliente.largo(); i++) {
            Entrada e = entradasCliente.obtenerPorIndice(i);
            resultado += "- Evento: " + e.getCodigoEvento() + "\n";
        }
        return Retorno.ok(resultado);
    }

    @Override
    public Retorno comprasXDia(int mes) {
        if (mes < 1 || mes > 12) {
            return Retorno.error1();
        }
        Map<Integer, Integer> comprasPorDia = new TreeMap<>();
        for (int i = 0; i < comprasRealizadas.largo(); i++) {
            Entrada entrada = comprasRealizadas.obtenerPorIndice(i);
            Evento evento = buscarEventoPorCodigo(entrada.getCodigoEvento());

            if (evento != null && evento.getFecha().getMonthValue() == mes) {
                int dia = evento.getFecha().getDayOfMonth();
                comprasPorDia.put(dia, comprasPorDia.getOrDefault(dia, 0) + 1);
            }
        }
        StringBuilder resultado = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : comprasPorDia.entrySet()) {
            resultado.append("Dia ").append(entry.getKey())
                    .append(": ").append(entry.getValue())
                    .append(" compra(s)\n");
        }
        return Retorno.ok(resultado.toString());
    }

    private Cliente buscarClientePorCedula(String cedula) {
        for (int i = 0; i < clientes.largo(); i++) {
            Cliente cliente = clientes.obtenerPorIndice(i);
            if (cliente.getCedula().equals(cedula)) {
                return cliente;
            }
        }
        return null;
    }

    private Evento buscarEventoPorCodigo(String codigo) {
        for (int i = 0; i < eventos.largo(); i++) {
            Evento evento = eventos.obtenerPorIndice(i);
            if (evento.getCodigo().equals(codigo)) {
                return evento;
            }
        }
        return null;
    }
}

package ec.edu.udla.fleetcare;

import java.time.LocalDate;
import java.util.*;

public class GestorFlota {
    private final TreeMap<String, Vehiculo> vehiculos = new TreeMap<>();
    private final PriorityQueue<Mantenimiento> pendientes = new PriorityQueue<>();
    private final Map<Integer, Mantenimiento> todos = new HashMap<>();
    private final Deque<String> notificaciones = new ArrayDeque<>();
    private final Map<String, List<String>> historial = new HashMap<>();
    private int siguienteId = 1;

    public void registrarVehiculo(String placa, String marca, String modelo, int anio, int km) {
        placa = normalizar(placa);
        if (vehiculos.containsKey(placa)) throw new IllegalArgumentException("Ya existe la placa " + placa);
        Vehiculo nuevo = new Vehiculo(placa, marca, modelo, anio, km);
        vehiculos.put(placa, nuevo);
    }

    public Vehiculo buscarVehiculo(String placa) {
        Vehiculo v = vehiculos.get(normalizar(placa));
        if (v == null) throw new IllegalArgumentException("No existe la placa " + placa);
        return v;
    }

    public List<Vehiculo> listarVehiculos() { return new ArrayList<>(vehiculos.values()); }

    public void actualizarKm(String placa, int km) {
        Vehiculo v = buscarVehiculo(placa);
        v.setKm(km);
    }

    public void darDeBaja(String placa) { buscarVehiculo(placa).setActivo(false); }

    public Mantenimiento programar(String placa, String tipo, LocalDate fecha, double costo) {
        Vehiculo v = buscarVehiculo(placa);
        if (!v.isActivo()) throw new IllegalArgumentException("El vehículo está dado de baja");
        if (tipo == null) throw new IllegalArgumentException("El tipo de mantenimiento es obligatorio");
        tipo = tipo.trim().toUpperCase(Locale.ROOT);
        if (!tipo.equals("PREVENTIVO") && !tipo.equals("CORRECTIVO"))
            throw new IllegalArgumentException("Tipo no válido: use PREVENTIVO o CORRECTIVO");
        if (fecha == null) throw new IllegalArgumentException("La fecha es obligatoria");
        if (!Double.isFinite(costo) || costo < 0)
            throw new IllegalArgumentException("El costo debe ser un número válido y no negativo");
        Mantenimiento m = new Mantenimiento(siguienteId++, v.getPlaca(), tipo, fecha, costo);
        todos.put(m.getId(), m);
        pendientes.add(m);
        return m;
    }

    public Mantenimiento programar(String placa, String tipo, LocalDate fecha) {
        return programar(placa, tipo, fecha, 0.0);
    }

    public List<Mantenimiento> proximos(int k) {
        if (k < 0) throw new IllegalArgumentException("La cantidad solicitada no puede ser negativa");
        List<Mantenimiento> lista = new ArrayList<>(pendientes);
        Collections.sort(lista);
        return new ArrayList<>(lista.subList(0, Math.min(k, lista.size())));
    }

    public int cantidadPendientes() { return pendientes.size(); }

    public void iniciar(int id) {
        Mantenimiento m = buscar(id);
        if (!m.estado.equals("PENDIENTE")) throw new IllegalArgumentException("Solo se inicia un mantenimiento pendiente");
        pendientes.remove(m);
        m.estado = "EN_PROCESO";
        registrar(m.placa, "Mantenimiento #" + id + " iniciado");
    }

    public void completar(int id) {
        Mantenimiento m = buscar(id);
        if (!m.estado.equals("EN_PROCESO")) throw new IllegalArgumentException("Solo se completa un mantenimiento en proceso");
        m.estado = "COMPLETADO";
        registrar(m.placa, "Mantenimiento #" + id + " completado");
    }

    public void cancelar(int id) {
        Mantenimiento m = buscar(id);
        if (m.estado.equals("COMPLETADO") || m.estado.equals("CANCELADO"))
            throw new IllegalArgumentException("No se puede cancelar en estado " + m.estado);
        if (m.estado.equals("PENDIENTE")) pendientes.remove(m);
        m.estado = "CANCELADO";
        registrar(m.placa, "Mantenimiento #" + id + " cancelado");
    }

    public void reprogramar(int id, LocalDate nuevaFecha) {
        if (nuevaFecha == null) throw new IllegalArgumentException("La nueva fecha es obligatoria");
        Mantenimiento m = buscar(id);
        if (!m.estado.equals("PENDIENTE")) throw new IllegalArgumentException("Solo se reprograma un mantenimiento pendiente");
        pendientes.remove(m);
        m.fecha = nuevaFecha;
        pendientes.add(m);
        registrar(m.placa, "Mantenimiento #" + id + " reprogramado para " + nuevaFecha);
    }

    public List<Mantenimiento> procesarCitas(LocalDate hoy) {
        if (hoy == null) throw new IllegalArgumentException("La fecha de proceso es obligatoria");
        List<Mantenimiento> vencidas = new ArrayList<>();
        for (Mantenimiento m : pendientes) if (m.fecha.isBefore(hoy)) vencidas.add(m);
        for (Mantenimiento m : vencidas) {
            pendientes.remove(m);
            m.inasistencias++;
            m.fecha = hoy.plusDays(1);
            pendientes.add(m);
            registrar(m.placa, "Cita no atendida el " + hoy + " (inasistencia " + m.inasistencias + ")");
            notificaciones.addLast("Cita no atendida: #" + m.getId() + " de " + m.placa
                    + " (inasistencias: " + m.inasistencias + ")");
        }
        return vencidas;
    }

    public List<String> historialDe(String placa) {
        Vehiculo v = buscarVehiculo(placa);
        return new ArrayList<>(historial.getOrDefault(v.getPlaca(), Collections.emptyList()));
    }

    public String siguienteNotificacion() { return notificaciones.pollFirst(); }

    private void registrar(String placa, String texto) {
        historial.computeIfAbsent(placa, k -> new ArrayList<>()).add(texto);
    }

    private Mantenimiento buscar(int id) {
        Mantenimiento m = todos.get(id);
        if (m == null) throw new IllegalArgumentException("No existe el mantenimiento #" + id);
        return m;
    }

    private static String normalizar(String placa) {
        if (placa == null) throw new IllegalArgumentException("La placa es obligatoria");
        String p = placa.trim().toUpperCase(Locale.ROOT);
        if (!p.matches("[A-Z]{3}-\\d{4}"))
            throw new IllegalArgumentException("Placa inválida, use el formato ABC-1234");
        return p;
    }
}

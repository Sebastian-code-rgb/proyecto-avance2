package ec.edu.udla.fleetcare;

import java.time.LocalDate;

public class Mantenimiento implements Comparable<Mantenimiento> {
    final int id;
    final String placa;
    final String tipo;
    LocalDate fecha;
    String estado = "PENDIENTE";
    int inasistencias = 0;
    double costo = 0;

    public Mantenimiento(int id, String placa, String tipo, LocalDate fecha, double costo) {
        if (fecha == null) throw new IllegalArgumentException("La fecha es obligatoria");
        if (!Double.isFinite(costo) || costo < 0) throw new IllegalArgumentException("El costo debe ser un número válido y no negativo");
        this.id = id;
        this.placa = placa;
        this.tipo = tipo;
        this.fecha = fecha;
        this.costo = costo;
    }

    public boolean urgente() {
        return tipo.equals("CORRECTIVO") || inasistencias >= 2;
    }

    @Override
    public int compareTo(Mantenimiento otro) {
        if (urgente() != otro.urgente()) return urgente() ? -1 : 1;
        int porFecha = fecha.compareTo(otro.fecha);
        return porFecha != 0 ? porFecha : Integer.compare(id, otro.id);
    }

    public int getId() { return id; }
    public String getPlaca() { return placa; }
    public String getTipo() { return tipo; }
    public LocalDate getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public int getInasistencias() { return inasistencias; }
    public double getCosto() { return costo; }

    @Override
    public String toString() {
        return "#" + id + " " + placa + " " + tipo + " " + fecha + " " + estado
                + (urgente() ? " [URGENTE]" : "") + " (inasist: " + inasistencias + ", costo: " + costo + ")";
    }
}

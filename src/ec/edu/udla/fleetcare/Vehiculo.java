package ec.edu.udla.fleetcare;

public class Vehiculo {
    private final String placa;
    private String marca;
    private String modelo;
    private int anio;
    private int km;
    private boolean activo = true;

    public Vehiculo(String placa, String marca, String modelo, int anio, int km) {
        this.placa = placa;
        setMarca(marca);
        setModelo(modelo);
        if (anio < 1950 || anio > 2100) throw new IllegalArgumentException("Año no válido (1950-2100)");
        if (km < 0) throw new IllegalArgumentException("El kilometraje no puede ser negativo");
        this.anio = anio;
        this.km = km;
    }

    public String getPlaca() { return placa; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getAnio() { return anio; }
    public int getKm() { return km; }
    public boolean isActivo() { return activo; }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) throw new IllegalArgumentException("La marca es obligatoria");
        this.marca = marca.trim();
    }
    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) throw new IllegalArgumentException("El modelo es obligatorio");
        this.modelo = modelo.trim();
    }
    public void setKm(int km) {
        if (km < this.km) throw new IllegalArgumentException("El kilometraje no puede disminuir");
        this.km = km;
    }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return placa + " | " + marca + " " + modelo + " " + anio + " | " + km + " km" + (activo ? "" : " (DE BAJA)");
    }
}

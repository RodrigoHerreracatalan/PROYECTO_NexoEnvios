package cl.duoc.nexoenvios.model;

public class EnvioExpress extends Envio implements Garantia {

    public static final String TIPO = "Express";
    private static final double PRECIO_SANTIAGO = 4500;
    private static final double PRECIO_REGION = 8500;
    private static final double COSTO_POR_KG = 500;
    private static final double RECARGO_GARANTIA = 2500;

    private String franjaHoraria;
    private int nivelPrioridad;
    private boolean tieneGarantia;

    public EnvioExpress(String codigoSeguimiento, Cliente cliente, double pesoKg, String destino, String fechaEnvio,
                        String franjaHoraria, int nivelPrioridad, boolean tieneGarantia) {
        super(codigoSeguimiento,cliente, pesoKg, destino, fechaEnvio);
        setFranjaHoraria(franjaHoraria);
        setNivelPrioridad(nivelPrioridad);
        setTieneGarantia(tieneGarantia);
    }

    public String getFranjaHoraria() {
        return franjaHoraria;
    }

    public void setFranjaHoraria(String franjaHoraria) {
        if (franjaHoraria == null || franjaHoraria.isBlank()) {
            throw new IllegalArgumentException("La franja horaria no puede estar vacía.");
        } else if (!franjaHoraria.trim().equalsIgnoreCase("Mañana (9:00 - 10:30)")
                && !franjaHoraria.trim().equalsIgnoreCase("Tarde (12:00 - 18:00)")) {
            throw new IllegalArgumentException("La franja horaria debe ser Mañana o Tarde.");
        }
        this.franjaHoraria = franjaHoraria.trim();
    }

    public int getPrioridad() {
        return nivelPrioridad;
    }

    public void setNivelPrioridad(int nivelPrioridad) {
        if (nivelPrioridad < 1 || nivelPrioridad > 3) {
            throw new IllegalArgumentException("El nivel de prioridad debe ser 1, 2 o 3.");
        }
        this.nivelPrioridad = nivelPrioridad;
    }

    @Override
    public boolean isTieneGarantia() {
        return tieneGarantia;
    }

    @Override
    public void setTieneGarantia(boolean tieneGarantia) {
        this.tieneGarantia = tieneGarantia;
    }

    @Override
    public String getTipo() {
        return "Express";
    }

    @Override
    public double calcularCostoEnvio() {
        double total;
        if (getDestino().equalsIgnoreCase("Santiago")) {
            total = PRECIO_SANTIAGO;
        } else {
            total = PRECIO_REGION;
        }
        total += getPesoKg() * COSTO_POR_KG;
        if (tieneGarantia) {
            total += RECARGO_GARANTIA;
        }
        return total;
    }

    @Override
    public String resumenEnvio() {
        String textoGarantia;
        if (tieneGarantia) {
            textoGarantia = "Sí";
        } else {
            textoGarantia = "No";
        }

        return "Código: " + getCodigoSeguimiento()
                + " | Tipo: " + getTipo()
                + " | Destino: " + getDestino()
                + " | Peso: " + getPesoKg() + " kg"
                + " | Fecha: " + getFechaEnvio()
                + " | Franja: " + franjaHoraria
                + " | Prioridad: " + nivelPrioridad
                + " | Garantía: " + textoGarantia
                + " | Estado: " + getEstado()
                + " | Costo: $" + calcularCostoEnvio();
    }
}
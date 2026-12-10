package cl.duoc.nexoenvios.model;

public class EnvioEstandar extends Envio {

    public static final String TIPO = "Estándar";
    private static final double PRECIO_SANTIAGO = 2500;
    private static final double PRECIO_REGION = 5000;
    private static final double RECARGO_POR_KG = 300;

    private String tipoEmbalaje;
    private boolean firmaRecepcion;

    public EnvioEstandar(String codigoSeguimiento, Cliente cliente, double pesoKg, String destino, String fechaEnvio,
                         String tipoEmbalaje, boolean firmaRecepcion) {
        super(codigoSeguimiento, cliente,  pesoKg, destino, fechaEnvio);
        setTipoEmbalaje(tipoEmbalaje);
        setFirmaRecepcion(firmaRecepcion);
    }

    public String getTipoEmbalaje() {
        return tipoEmbalaje;
    }

    public void setTipoEmbalaje(String tipoEmbalaje) {
        if (tipoEmbalaje == null || tipoEmbalaje.isBlank()) {
            throw new IllegalArgumentException("El tipo de embalaje no puede estar vacío.");
        } else if (!tipoEmbalaje.trim().equalsIgnoreCase("sobre")
                && !tipoEmbalaje.trim().equalsIgnoreCase("caja pequeña")
                && !tipoEmbalaje.trim().equalsIgnoreCase("caja mediana")) {
            throw new IllegalArgumentException("El embalaje debe ser: sobre, caja pequeña o caja mediana.");
        }
        this.tipoEmbalaje = tipoEmbalaje.trim();
    }

    public boolean isFirmaRecepcion() {
        return firmaRecepcion;
    }

    public void setFirmaRecepcion(boolean firmaRecepcion) {
        this.firmaRecepcion = firmaRecepcion;
    }

    @Override
    public String getTipo() {
        return "Estándar";
    }

    @Override
    public double calcularCostoEnvio() {
        double tarifaBase;
        if (getDestino().equalsIgnoreCase("Santiago")) {
            tarifaBase = PRECIO_SANTIAGO;
        } else {
            tarifaBase = PRECIO_REGION;
        }
        return tarifaBase + (getPesoKg() * RECARGO_POR_KG);
    }

    @Override
    public String resumenEnvio() {
        String firma;
        if (firmaRecepcion) {
            firma = "Sí";
        } else {
            firma = "No";
        }
        return "Código: " + getCodigoSeguimiento()
                + " | Tipo: " + getTipo()
                + " | Destino: " + getDestino()
                + " | Peso: " + getPesoKg() + " kg"
                + " | Fecha: " + getFechaEnvio()
                + " | Embalaje: " + tipoEmbalaje
                + " | Firma: " + firma
                + " | Estado: " + getEstado()
                + " | Costo: $" + calcularCostoEnvio();
    }
}
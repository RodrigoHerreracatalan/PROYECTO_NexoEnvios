package cl.duoc.nexoenvios.model;

public abstract class Envio {

    private String codigoSeguimiento;
    private double pesoKg;
    private String destino;
    private String fechaEnvio;

    protected Envio(String codigoSeguimiento, double pesoKg, String destino, String fechaEnvio) {
        setCodigoSeguimiento(codigoSeguimiento);
        setPesoKg(pesoKg);
        setDestino(destino);
        setFechaEnvio(fechaEnvio);
    }

    public String getCodigoSeguimiento(){return codigoSeguimiento;}
    public void setCodigoSeguimiento(String codigoSeguimiento){
        if (codigoSeguimiento == null || codigoSeguimiento.isBlank()){
            throw new IllegalArgumentException("El codigo no puede estar vacio.....");
        }
        this.codigoSeguimiento = codigoSeguimiento.trim();
    }

    public double getPesoKg(){return pesoKg;}
    public void setPesoKg(double pesoKg){

        if (pesoKg <= 0) {
            throw new IllegalArgumentException("El peso del paquete no puede ser menor o igual a 0 kg");
        }else if (pesoKg > 50){
            throw new IllegalArgumentException("El peso del paquete no puede ser mayor a 50 kg");
        }
        this.pesoKg = pesoKg;
    }

    public String getDestino(){return destino;}
    public void setDestino(String destino) {
        if (destino == null || destino.isBlank()) {
            throw new IllegalArgumentException("El destino no puede estar vacio.");
        } else if (!destino.trim().equalsIgnoreCase("Santiago") && !destino.trim().equalsIgnoreCase("Region")) {
            throw new IllegalArgumentException("El destino debe ser exactamente Santiago o Region.");
        }
        this.destino = destino.trim();
    }

    public String getFechaEnvio(){return fechaEnvio ;}
    public void setFechaEnvio(String fechaEnvio) {
        if (fechaEnvio == null || fechaEnvio.isBlank()) {
            throw new IllegalArgumentException("La fecha de envio no puede estar vacia.");
        } else if (!fechaEnvio.trim().matches("\\d{2}/\\d{2}/\\d{2}")) {
            throw new IllegalArgumentException("La fecha debe tener el formato dd/mm/yy.");
        }
        this.fechaEnvio = fechaEnvio.trim();
    }

    //Registrar Estandar o Express
    public abstract String getTipo();

    //Calcular el costo del envio para los paquetes
    public abstract double calcularCostoEnvio();



}

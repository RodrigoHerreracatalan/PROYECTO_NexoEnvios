package cl.duoc.nexoenvios.model;

public abstract class Envio {

    private String codigoSeguimiento;
    private double pesoKg;
    private String destino;
    private String fechaEnvio;
    private String estadoEnvio;
    private Cliente cliente;

    protected Envio(String codigoSeguimiento,Cliente cliente, double pesoKg, String destino, String fechaEnvio) {
        setCodigoSeguimiento(codigoSeguimiento);
        setCliente(cliente);
        setPesoKg(pesoKg);
        setDestino(destino);
        setFechaEnvio(fechaEnvio);
        this.estadoEnvio = "En bodega";
    }

    public String getCodigoSeguimiento(){return codigoSeguimiento;}
    public void setCodigoSeguimiento(String codigoSeguimiento) {
        if (codigoSeguimiento == null || codigoSeguimiento.isBlank()) {
            throw new IllegalArgumentException("El codigo de seguimiento no puede estar vacio.");
        } else if (!codigoSeguimiento.trim().matches("ENV-\\d{6}")) {
            throw new IllegalArgumentException("El codigo debe tener el formato ENV- seguido de 6 digitos.");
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

    public String getEstado() { return estadoEnvio; }
    public void setEstado(String estadoEnvio) {
        if (estadoEnvio == null || estadoEnvio.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacio.");
        } else if (!estadoEnvio.trim().equalsIgnoreCase("En Bodega")
                && !estadoEnvio.trim().equalsIgnoreCase("En Ruta")
                && !estadoEnvio.trim().equalsIgnoreCase("Entregado")) {
            throw new IllegalArgumentException("El estado debe ser exactamente  En Bodega, En Ruta o Entregado.");
        }
        this.estadoEnvio = estadoEnvio.trim();
    }

    public boolean actualizarEstadoEnvio() {
        if (this.estadoEnvio.equalsIgnoreCase("En Bodega")) {
            this.estadoEnvio = "En Ruta";
            return true;
        } else if (this.estadoEnvio.equalsIgnoreCase("En Ruta")) {
            this.estadoEnvio = "Entregado";
            return true;
        }
        return false; // Si ya esta Entregado, no avanza mas
    }
    public Cliente getCliente(){
        return cliente;
    }
    public void setCliente(Cliente cliente){
        if (cliente == null){
            throw new IllegalArgumentException("El envio debe estar asociado a un cliente");
        }
        this.cliente = cliente;
    }

    //Registrar Estandar o Express
    public abstract String getTipo();

    //Calcular el costo del envio para los paquetes
    public abstract double calcularCostoEnvio();

    // Mostrar el resumen del envio
    public abstract String resumenEnvio();



}

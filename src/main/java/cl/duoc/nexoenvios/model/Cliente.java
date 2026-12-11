package cl.duoc.nexoenvios.model;

public class Cliente {

    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacio");
        }
        String limpio = rut.trim().toUpperCase();
        if (!limpio.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT debe tener formato 12345678-9 (sin puntos y con guion).");
        }
        this.rut = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombre;
    }
}
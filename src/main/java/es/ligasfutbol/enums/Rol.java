package es.ligasfutbol.enums;

public enum Rol {
    ORGANIZADOR("Organizador"),
    ARBITRO("Árbitro"),
    RESPONSABLE("Responsable de equipo");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String autoridad() {
        return "ROLE_" + name();
    }
}

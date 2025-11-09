package modelo;

public class Cliente {
    private int idCliente;
    private String tipoCliente; // "persona" o "empresa"
    private Integer idPersona;
    private Integer idEmpresa;

    public Cliente() {
    }

    public Cliente(String tipoCliente, Integer idPersona, Integer idEmpresa) {
        this.tipoCliente = tipoCliente;
        this.idPersona = idPersona;
        this.idEmpresa = idEmpresa;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public Integer getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(Integer idPersona) {
        this.idPersona = idPersona;
    }

    public Integer getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
    }
}

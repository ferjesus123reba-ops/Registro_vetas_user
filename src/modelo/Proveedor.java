package modelo;

public class Proveedor {
    private int idProveedor;
    private String tipoProveedor;
    private Integer idPersona;  // ← ya correcto
    private Integer idEmpresa;

    public Proveedor() {
    }

    public Proveedor(int idProveedor, String tipoProveedor, Integer idPersona, Integer idEmpresa) {
        this.idProveedor = idProveedor;
        this.tipoProveedor = tipoProveedor;
        this.idPersona = idPersona;
        this.idEmpresa = idEmpresa;
    }

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getTipoProveedor() {
        return tipoProveedor;
    }

    public void setTipoProveedor(String tipoProveedor) {
        this.tipoProveedor = tipoProveedor;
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

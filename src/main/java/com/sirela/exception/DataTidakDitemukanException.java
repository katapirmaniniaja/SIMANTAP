package com.sirela.exception;

/**
 * Dipakai DAO ketika data yang diminta tidak ada di database.
 */
public class DataTidakDitemukanException extends SirelaException {
    private static final long serialVersionUID = 1L;

    private final String namaEntitas;
    private final Object id;

    public DataTidakDitemukanException(String namaEntitas, Object id) {
        super("Data " + namaEntitas + " dengan ID " + id + " tidak ditemukan. "
                + "Mungkin data sudah dihapus.");
        this.namaEntitas = namaEntitas;
        this.id = id;
    }

    public String getNamaEntitas() {
        return namaEntitas;
    }

    public Object getId() {
        return id;
    }
}

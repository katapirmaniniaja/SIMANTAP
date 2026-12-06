package com.sirela.exception;

import java.sql.SQLException;

public class DatabaseException extends SirelaException {
    public DatabaseException(String pesanPengguna, SQLException cause) {
        super(pesanPengguna);
        initCause(cause);
    }
}

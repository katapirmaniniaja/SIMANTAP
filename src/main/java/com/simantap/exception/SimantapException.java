package com.simantap.exception;
import java.io.Serializable;

public abstract class SimantapException extends Exception implements Serializable {
   private final String pesanPengguna;
   private static final long serialVersionUID = 1L;
   protected SimantapException(String pesanPengguna) {
        super(pesanPengguna);
        this.pesanPengguna = pesanPengguna; 
   }
   public final String getPesanPengguna() {
      return pesanPengguna;
   }
}

package org.example.Dao;
//esta persistencia de crea con el fin de crear mensajes de falla de SQL para la interfaz
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje+":" +causa.getMessage(),causa);
    }

}

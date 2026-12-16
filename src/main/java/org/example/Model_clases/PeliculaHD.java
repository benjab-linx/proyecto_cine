package org.example.Model_clases;
// Subclase concreta: hereda de Peliculas y añade resolución con un recargo fijo de $1.000
public class PeliculaHD extends Peliculas{

    private String resolucion;


    // Constructor vacío necesario para que Gson pueda reconstruir el objeto desde el archivo JSON
    public PeliculaHD() {

    }


    // Constructor completo: envía los datos comunes a la superclase (super) y valida la resolución
    public PeliculaHD(int id, String titulo, String genero, int duracion, int precioBase, String resolucion) {
        super(id, titulo, genero, duracion, precioBase);
        this.resolucion = resolucion;
    }

    // Sobrescribe el método abstracto del padre para identificarse como tipo "HD"
    @Override
    public String getTipo(){
        return "HD";
    }
    // Sobrescribe el método abstracto del padre fijando el recargo extra en $1.000
    @Override
    public  int getValorAgregado(){
        return 1000;
    }

    public   String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        // Validación: impide guardar una película HD sin resolución
        if (resolucion != null || resolucion.trim().isEmpty()){
            throw  new IllegalArgumentException("La resolucion HD no puede estar vacia ");
        }
        this.resolucion = resolucion.trim();
    }






}

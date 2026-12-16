package org.example.Model_clases;
//subclase que hereda los atributos de Peliculas y añade si incluye lentes con un cargo fijo de $2000
public class Pelicula3D extends Peliculas {
    private boolean incluyeLentes;

    public Pelicula3D(){

    }

    public Pelicula3D(int id, String titulo, String genero, int duracion, int precioBase, boolean incluyeLentes) {
        super(id, titulo, genero, duracion, precioBase);
        this.incluyeLentes = incluyeLentes;
    }
    //selector de si la pelicula es 3d con el getTipo de la superclase
    @Override
    public String getTipo(){
        return "3D";
    }
    //valor agregado para los lentes
    @Override
    public int getValorAgregado() {
        return incluyeLentes ? 2000 : 0;
    }
    public boolean isIncluyeLentes() {
        return incluyeLentes;
    }
    public void setIncluyeLentes(boolean incluyeLentes) {
        this.incluyeLentes = incluyeLentes;
    }
}

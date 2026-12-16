package org.example.Model_clases;

public abstract class Peliculas implements  Vendible {

    //crearemos los atributos de todas las clases hijas de esta super clase
    private int id;
    private String titulo;
    private String genero;
    private int duracion;
    private int precioBase;

    public Peliculas() {

    }
    //creamos el constructor
    public Peliculas(int id, String titulo, String genero, int duracion, int precioBase) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.duracion = duracion;
        this.precioBase = precioBase;
    }
    //cada clase hija implementa estos tipos
    public abstract String getTipo();
    public abstract int getValorAgregado();

    //metodo de la interfas vendible
    @Override
    public int calcularPrecioFinal() {
        return precioBase + calcularPrecioFinal();
    }
    @Override
    public String mostrarDetalle() {
        return titulo + "(" +getTipo() + ")-$"+calcularPrecioFinal();
    }
    //este get lo ocupa la ventana precio final
    public int  getPrecioFinal(){
        return calcularPrecioFinal();
    }
    //creamos los getter and setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        this.precioBase = precioBase;
    }
    @Override
    public String toString() {
        return "ID: "+ id+ "|Titulo: "+titulo+ "|Genero:" +genero
                +"|Duracion: "+duracion+"min |PrecioBase: $"+precioBase;

    }
}

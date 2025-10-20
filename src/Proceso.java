class Proceso {
    String nombre;
    int llegada;
    int rafaga;
    int prioridad;
    int tiempoRestante; // Para Round Robin
    int inicio = -1;     // Tiempo de inicio del proceso
    int fin = -1;        // Tiempo de fin del proceso

    Proceso(String nombre, int llegada, int rafaga, int prioridad) {
        this.nombre = nombre;
        this.llegada = llegada;
        this.rafaga = rafaga;
        this.prioridad = prioridad;
        this.tiempoRestante = rafaga;
    }
}
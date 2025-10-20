import java.util.*;

public class PlanificacionProcesos {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        List<Proceso> procesos = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            System.out.println("\nIngrese datos del Proceso P" + (i + 1) + ":");
            String nombre = "P" + (i + 1);
            System.out.print("Tiempo de llegada: ");
            int llegada = sc.nextInt();
            System.out.print("Ráfaga de CPU: ");
            int rafaga = sc.nextInt();
            System.out.print("Prioridad: ");
            int prioridad = sc.nextInt();
            procesos.add(new Proceso(nombre, llegada, rafaga, prioridad));
        }

        System.out.println("\n--- FIFO / FCFS ---");
        fifo(new ArrayList<>(procesos));

        System.out.println("\n--- SJF ---");
        sjf(new ArrayList<>(procesos));

        System.out.println("\n--- PRIORIDAD ---");
        prioridad(new ArrayList<>(procesos));

        System.out.println("\n--- ROUND ROBIN (Q = 3) ---");
        roundRobin(new ArrayList<>(procesos), 3);
    }

    static void fifo(List<Proceso> lista) {
        lista.sort(Comparator.comparingInt(p -> p.llegada));
        int tiempo = 0;
        System.out.printf("%-5s %-7s %-7s %-5s\n", "Proc", "Llegada", "Rafaga", "Inicio-Fin");
        for (Proceso p : lista) {
            if (tiempo < p.llegada) tiempo = p.llegada;
            p.inicio = tiempo;
            p.fin = tiempo + p.rafaga;
            tiempo += p.rafaga;
            System.out.printf("%-5s %-7d %-7d %d-%d\n", p.nombre, p.llegada, p.rafaga, p.inicio, p.fin);
        }
    }

    static void sjf(List<Proceso> lista) {
        int tiempo = 0;
        List<Proceso> pendientes = new ArrayList<>(lista);
        List<Proceso> ejecutados = new ArrayList<>();

        System.out.printf("%-5s %-7s %-7s %-5s\n", "Proc", "Llegada", "Rafaga", "Inicio-Fin");

        while (!pendientes.isEmpty()) {
            List<Proceso> disponibles = new ArrayList<>();
            for (Proceso p : pendientes)
                if (p.llegada <= tiempo) disponibles.add(p);

            if (disponibles.isEmpty()) {
                tiempo++; // Avanza si no hay procesos listos
                continue;
            }

            Proceso siguiente = Collections.min(disponibles, Comparator.comparingInt(p -> p.rafaga));
            siguiente.inicio = tiempo;
            siguiente.fin = tiempo + siguiente.rafaga;
            tiempo += siguiente.rafaga;

            System.out.printf("%-5s %-7d %-7d %d-%d\n", siguiente.nombre, siguiente.llegada, siguiente.rafaga, siguiente.inicio, siguiente.fin);

            pendientes.remove(siguiente);
            ejecutados.add(siguiente);
        }
    }

    static void prioridad(List<Proceso> lista) {
        int tiempo = 0;
        List<Proceso> pendientes = new ArrayList<>(lista);

        System.out.printf("%-5s %-7s %-7s %-9s %-5s\n", "Proc", "Llegada", "Rafaga", "Prioridad", "Inicio-Fin");

        while (!pendientes.isEmpty()) {
            List<Proceso> disponibles = new ArrayList<>();
            for (Proceso p : pendientes)
                if (p.llegada <= tiempo) disponibles.add(p);

            if (disponibles.isEmpty()) {
                tiempo++;
                continue;
            }

            Proceso siguiente = Collections.min(disponibles, Comparator.comparingInt(p -> p.prioridad));
            siguiente.inicio = tiempo;
            siguiente.fin = tiempo + siguiente.rafaga;
            tiempo += siguiente.rafaga;

            System.out.printf("%-5s %-7d %-7d %-9d %d-%d\n", siguiente.nombre, siguiente.llegada, siguiente.rafaga, siguiente.prioridad, siguiente.inicio, siguiente.fin);

            pendientes.remove(siguiente);
        }
    }

    static void roundRobin(List<Proceso> lista, int quantum) {
        int tiempo = 0;
        Queue<Proceso> cola = new LinkedList<>();
        List<Proceso> pendientes = new ArrayList<>(lista);

        System.out.printf("%-5s %-7s %-7s %-9s %-5s\n", "Proc", "Llegada", "Rafaga", "Prioridad", "Inicio-Fin");

        while (!pendientes.isEmpty() || !cola.isEmpty()) {
            for (Iterator<Proceso> it = pendientes.iterator(); it.hasNext(); ) {
                Proceso p = it.next();
                if (p.llegada <= tiempo) {
                    cola.add(p);
                    it.remove();
                }
            }

            if (cola.isEmpty()) {
                tiempo++;
                continue;
            }

            Proceso actual = cola.poll();
            if (actual.inicio == -1) actual.inicio = tiempo;
            int ejecucion = Math.min(quantum, actual.tiempoRestante);
            System.out.printf("%-5s %-7d %-7d %-9d %d-%d\n", actual.nombre, actual.llegada, actual.rafaga, actual.prioridad, tiempo, tiempo + ejecucion);

            tiempo += ejecucion;
            actual.tiempoRestante -= ejecucion;

            if (actual.tiempoRestante > 0) cola.add(actual);
            else actual.fin = tiempo;
        }
    }
}

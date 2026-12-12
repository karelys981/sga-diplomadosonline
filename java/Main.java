import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;
import java.util.Stack;


class Persona { 
    private String cedula;  
    private String nombre;
    private String correo;

    public Persona(String cedula, String nombre, String correo) {
        this.cedula = cedula; 
        this.nombre = nombre;
        this.correo = correo;
}
public String getCedula() { 
    return cedula;
}

public String getNombre() {
    return nombre;
}

public String getCorreo() {
    return correo;
}

}
class Alumno extends Persona {
    private String programa;
    private double[] notas;
    private double notaAnteriorBackup = 0.0;
    private int indiceModificadoBackup = -1;

    public Alumno(String cedula, String nombre, String correo, String programa, double[] notas) { 
        super(cedula, nombre, correo);
        this.programa = programa;
        this.notas = notas;
    }

    public String getPrograma() { 
        return programa;
    }

    public double[] getNotas() {
        return notas;
    }

    public double calcularPromedio() {
        if (notas == null || notas.length == 0) {
            return 0.0;
        }

        double suma = 0;
        for (int i = 0; i < notas.length; i++) {
            suma += notas[i];
        }

        return suma / notas.length;
    }

    public void agregarNota(double nuevaNota) {
        if (notas == null || notas.length < 3) {
            notas = new double[]{nuevaNota, 0.0, 0.0};
            indiceModificadoBackup = 0;
            notaAnteriorBackup = 0.0;
            return;
        }

        for (int i = 0; i < 3; i++) {
            if (notas[i] == 0.0) {
                indiceModificadoBackup = i;
                notaAnteriorBackup = 0.0;
                notas[i] = nuevaNota;
                return;
            }
        }

        indiceModificadoBackup = 2;
        notaAnteriorBackup = notas[2];
        notas[2] = nuevaNota;
    }

    public boolean eliminarUltimaNota() {
        if (notas == null || indiceModificadoBackup < 0 || indiceModificadoBackup >= notas.length) {
            return false;
        }

        notas[indiceModificadoBackup] = notaAnteriorBackup;
        indiceModificadoBackup = -1;
        return true;
    }
}

class Profesor extends Persona {
    private String especialidad;
    private String materia;

    public Profesor(String cedula, String nombre, String correo, String especialidad, String materia) {
        super(cedula, nombre, correo);
        this.especialidad = especialidad;
        this.materia = materia;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public String getMateria() {
        return materia;
    }

    
}

class ProgramaAcademico {
    public boolean evaluarAprobacion(double[] notas) {
        return false;
    }

    protected boolean tieneTresNotas(double[] notas) {
        return notas != null && notas.length == 3;
    }

    protected double calcularPromedioBase(double[] notas) {
        if (!tieneTresNotas(notas)) {
            return 0.0;
        }

        double suma = 0;
        for (int i = 0; i < notas.length; i++) {
            suma += notas[i];
        }

        return suma / notas.length;
    }
}

class Curso extends ProgramaAcademico {
    @Override
    public boolean evaluarAprobacion(double[] notas) {
        if (!tieneTresNotas(notas)) {
            return false;
        }
        return calcularPromedioBase(notas) >= 10.0;
    }
}

class Diplomado extends ProgramaAcademico {
    @Override
    public boolean evaluarAprobacion(double[] notas) {
        if (!tieneTresNotas(notas)) {
            return false;
        }
        return calcularPromedioBase(notas) >= 14.0;
    }
}

class Bootcamp extends ProgramaAcademico {
    @Override
    public boolean evaluarAprobacion(double[] notas) {
        if (!tieneTresNotas(notas)) {
            return false;
        }

        for (int i = 0; i < notas.length; i++) {
            if (notas[i] < 14.0) {
                return false;
            }
        }

        return true;
    }
}

class Persistencia {
    private static final String ARCHIVO_ALUMNOS = "alumnos.txt";
    private static final String ARCHIVO_PROFESORES = "profesores.txt";
    private static final String ARCHIVO_CERTIFICADOS = "certificados_pendientes.txt";

    public void guardarProfesor(Profesor profesor) {
        if (profesor == null) {
            return;
        }

        try {
            FileWriter escritor = new FileWriter(ARCHIVO_PROFESORES, true);
            String linea = profesor.getCedula() + ", "
                    + profesor.getNombre() + ", "
                    + profesor.getCorreo() + ", "
                    + profesor.getEspecialidad() + ", "
                    + profesor.getMateria() + "\n";
            escritor.write(linea);
            escritor.close();
        } catch (IOException e) {
            System.out.println("Error al guardar en profesores.txt");
        }
    }

    public void guardarAlumno(Alumno alumno) {
        if (alumno == null) {
            return;
        }

        try {
            FileWriter escritor = new FileWriter(ARCHIVO_ALUMNOS, true);
            double[] notas = alumno.getNotas();
            double n1 = (notas != null && notas.length > 0) ? notas[0] : 0.0;
            double n2 = (notas != null && notas.length > 1) ? notas[1] : 0.0;
            double n3 = (notas != null && notas.length > 2) ? notas[2] : 0.0;

            String linea = alumno.getCedula() + ", "
                    + alumno.getNombre() + ", "
                    + alumno.getCorreo() + ", "
                    + alumno.getPrograma() + ", "
                    + n1 + ", " + n2 + ", " + n3 + "\n";
            escritor.write(linea);
            escritor.close();
        } catch (IOException e) {
            System.out.println("Error al guardar en alumnos.txt");
        }
    }

    public ArrayList<Profesor> leerProfesores() {
        ArrayList<Profesor> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_PROFESORES);

        if (!archivo.exists()) {
            return lista;
        }

        try {
            Scanner lector = new Scanner(archivo);
            while (lector.hasNextLine()) {
                String linea = lector.nextLine().trim();
                if (!linea.isEmpty()) {
                    String[] partes = linea.split(",");
                    if (partes.length >= 5) {
                        lista.add(new Profesor(
                                partes[0].trim(),
                                partes[1].trim(),
                                partes[2].trim(),
                                partes[3].trim(),
                                partes[4].trim()
                        ));
                    }
                }
            }
            lector.close();
        } catch (FileNotFoundException e) {
            System.out.println("No se encontro profesores.txt");
        }

        return lista;
    }

    public ArrayList<Alumno> leerAlumnos() {
        ArrayList<Alumno> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_ALUMNOS);

        if (!archivo.exists()) {
            return lista;
        }

        try {
            Scanner lector = new Scanner(archivo);
            while (lector.hasNextLine()) {
                String linea = lector.nextLine().trim();
                if (!linea.isEmpty()) {
                    String[] partes = linea.split(",");
                    if (partes.length >= 7) {
                        double n1 = Double.parseDouble(partes[4].trim());
                        double n2 = Double.parseDouble(partes[5].trim());
                        double n3 = Double.parseDouble(partes[6].trim());
                        double[] notas = new double[]{n1, n2, n3};

                        lista.add(new Alumno(
                                partes[0].trim(),
                                partes[1].trim(),
                                partes[2].trim(),
                                partes[3].trim(),
                                notas
                        ));
                    }
                }
            }
            lector.close();
        } catch (FileNotFoundException e) {
            System.out.println("No se encontro alumnos.txt");
        } catch (NumberFormatException e) {
            System.out.println("Error en formato de nota dentro de alumnos.txt");
        }

        return lista;
    }

    public void guardarCertificados(ArrayList<String> lineasCertificados) {
        try {
            FileWriter escritor = new FileWriter(ARCHIVO_CERTIFICADOS, false);
            for (String linea : lineasCertificados) {
                escritor.write(linea + "\n");
            }
            escritor.close();
        } catch (IOException e) {
            System.out.println("Error al generar certificados_pendientes.txt");
        }
    }

    public void guardarListaAlumnos(ArrayList<Alumno> lista) {
        try {
            FileWriter escritor = new FileWriter(ARCHIVO_ALUMNOS, false);
            for (Alumno alumno : lista) {
                if (alumno != null) {
                    double[] notas = alumno.getNotas();
                    double n1 = (notas != null && notas.length > 0) ? notas[0] : 0.0;
                    double n2 = (notas != null && notas.length > 1) ? notas[1] : 0.0;
                    double n3 = (notas != null && notas.length > 2) ? notas[2] : 0.0;

                    String linea = alumno.getCedula() + ", "
                            + alumno.getNombre() + ", "
                            + alumno.getCorreo() + ", "
                            + alumno.getPrograma() + ", "
                            + n1 + ", " + n2 + ", " + n3 + "\n";
                    escritor.write(linea);
                }
            }
            escritor.close();
        } catch (IOException e) {
            System.out.println("Error al actualizar alumnos.txt");
        }
    }

    public void inicializarDataSemilla() {
        ArrayList<Alumno> alumnosActuales = leerAlumnos();
        if (alumnosActuales.isEmpty()) {
            ArrayList<Alumno> semillaAlumnos = new ArrayList<>();
            semillaAlumnos.add(new Alumno("V-101", "Ana Silva", "ana@email.com", "Curso", new double[]{10.0, 10.0, 10.0}));
            semillaAlumnos.add(new Alumno("V-202", "Carlos Perez", "carlos@email.com", "Diplomado", new double[]{14.0, 14.0, 13.0}));
            semillaAlumnos.add(new Alumno("V-303", "Maria Gomez", "maria@email.com", "Bootcamp", new double[]{20.0, 20.0, 13.0}));
            semillaAlumnos.add(new Alumno("V-404", "Luis Rojas", "luis@email.com", "Bootcamp", new double[]{14.0, 15.0, 14.0}));
            guardarListaAlumnos(semillaAlumnos);
        }

        ArrayList<Profesor> profesoresActuales = leerProfesores();
        if (profesoresActuales.isEmpty()) {
            guardarProfesor(new Profesor("P-505", "Dr. Pedro Infante", "pedro@email.com", "Backend", "POO y Algoritmos"));
        }
    }
}

class RegistroNota {
    String cedulaAlumno;
    double notaAgregada;

    RegistroNota(String cedulaAlumno, double notaAgregada) {
        this.cedulaAlumno = cedulaAlumno;
        this.notaAgregada = notaAgregada;
    }
}

public class Main {
    private static ProgramaAcademico obtenerPrograma(String nombrePrograma) {
        if (nombrePrograma == null) {
            return new Curso();
        }
        String limpio = nombrePrograma.trim().toLowerCase();
        if (limpio.contains("diplomado")) {
            return new Diplomado();
        }
        if (limpio.contains("bootcamp")) {
            return new Bootcamp();
        }
        return new Curso();
    }

    private static double leerDoubleSeguro(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un valor numérico válido");
            }
        }
    }

    private static void deshacerUltimaNota(ArrayList<Alumno> alumnos, Stack<RegistroNota> historial, Persistencia persistencia) {
        if (historial.isEmpty()) {
            System.out.println("No hay movimientos para deshacer.");
            return;
        }

        RegistroNota ultimo = historial.pop();
        for (Alumno a : alumnos) {
            if (a.getCedula().equalsIgnoreCase(ultimo.cedulaAlumno)) {
                if (a.eliminarUltimaNota()) {
                    persistencia.guardarListaAlumnos(alumnos);
                    System.out.println("Se deshizo la nota " + ultimo.notaAgregada + " de " + a.getNombre() + ".");
                } else {
                    System.out.println("El alumno no tiene notas para eliminar.");
                }
                break;
            }
        }
    }

    private static void generarColaCertificados(Persistencia persistencia) {
        ArrayList<Alumno> alumnosActuales = persistencia.leerAlumnos();
        Queue<Alumno> colaAprobados = new LinkedList<>();

        for (Alumno a : alumnosActuales) {
            ProgramaAcademico programa = obtenerPrograma(a.getPrograma());
            if (programa.evaluarAprobacion(a.getNotas())) {
                colaAprobados.offer(a);
            }
        }

        ArrayList<String> lineasReporte = new ArrayList<>();
        lineasReporte.add("=========================================");
        lineasReporte.add("REPORTE DE CERTIFICADOS PENDIENTES");
        lineasReporte.add("=========================================");
        lineasReporte.add("Total de graduandos en cola: " + colaAprobados.size());

        int posicion = 1;
        while (!colaAprobados.isEmpty()) {
            Alumno aprobado = colaAprobados.poll();
            ProgramaAcademico prog = obtenerPrograma(aprobado.getPrograma());
            String estatus = (prog instanceof Bootcamp)
                    ? "APROBADO (Cumple regla de ninguna nota < 14)"
                    : "APROBADO";

            lineasReporte.add(posicion + ". [" + aprobado.getCedula() + "] " + aprobado.getNombre());
            lineasReporte.add("   - Programa: " + aprobado.getPrograma());
            lineasReporte.add(String.format("   - Promedio Final: %.1f", aprobado.calcularPromedio()));
            lineasReporte.add("   - Estatus: " + estatus);
            posicion++;
        }

        lineasReporte.add("=========================================");
        lineasReporte.add("* Fin del reporte - Generado por SGA-DO *");

        persistencia.guardarCertificados(lineasReporte);
        System.out.println("Cola procesada y exportada a certificados_pendientes.txt (" + (posicion - 1) + " graduandos).");
    }

    private static void mostrarReporteGeneral(Persistencia persistencia) {
        ArrayList<Alumno> alumnosArchivo = persistencia.leerAlumnos();
        ArrayList<Profesor> profesoresArchivo = persistencia.leerProfesores();

        System.out.println("\n=== REPORTE GENERAL SGA-DO ===");
        System.out.println("--- PROFESORES ---");
        if (profesoresArchivo.isEmpty()) {
            System.out.println("No hay profesores registrados.");
        } else {
            for (Profesor p : profesoresArchivo) {
                System.out.println("[" + p.getCedula() + "] " + p.getNombre()
                        + " | Especialidad: " + p.getEspecialidad()
                        + " | Materia: " + p.getMateria()
                        + " | Correo: " + p.getCorreo());
            }
        }

        System.out.println("\n--- ALUMNOS ---");
        if (alumnosArchivo.isEmpty()) {
            System.out.println("No hay alumnos registrados.");
        } else {
            for (Alumno a : alumnosArchivo) {
                ProgramaAcademico prog = obtenerPrograma(a.getPrograma());
                boolean aprueba = prog.evaluarAprobacion(a.getNotas());
                System.out.println("[" + a.getCedula() + "] " + a.getNombre()
                        + " | Programa: " + a.getPrograma()
                        + String.format(" | Promedio: %.1f", a.calcularPromedio())
                        + " | Estatus: " + (aprueba ? "APROBADO" : "REPROBADO"));
            }
        }
    }

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        Persistencia persistencia = new Persistencia();
        persistencia.inicializarDataSemilla();

        ArrayList<Alumno> alumnos = persistencia.leerAlumnos();
        ArrayList<Profesor> profesores = persistencia.leerProfesores();
        Stack<RegistroNota> historialNotas = new Stack<>();

        boolean ejecutando = true;
        while (ejecutando) {
            System.out.println("\n==================================================");
            System.out.println("SGA-DO: SISTEMA DIPLOMADOSONLINE");
            System.out.println("==================================================");
            System.out.println("1. Registrar Alumno");
            System.out.println("2. Registrar Profesor");
            System.out.println("3. Registrar Notas a un Alumno");
            System.out.println("4. Deshacer Último Registro de Nota");
            System.out.println("5. Generar Cola de Certificados");
            System.out.println("6. Mostrar Reporte General");
            System.out.println("7. Salir");
            System.out.println("==================================================");
            System.out.print("Seleccione una opción (1-7): ");

            String opcion = teclado.nextLine().trim();

            switch (opcion) {
                case "1":
                    System.out.print("Cédula: ");
                    String cedulaA = teclado.nextLine().trim();
                    System.out.print("Nombre Completo: ");
                    String nombreA = teclado.nextLine().trim();
                    System.out.print("Correo Electrónico: ");
                    String correoA = teclado.nextLine().trim();
                    System.out.print("Tipo de Programa (Curso / Diplomado / Bootcamp): ");
                    String progA = teclado.nextLine().trim();

                    Alumno nuevoAlumno = new Alumno(cedulaA, nombreA, correoA, progA, new double[]{0.0, 0.0, 0.0});
                    alumnos.add(nuevoAlumno);
                    persistencia.guardarAlumno(nuevoAlumno);
                    System.out.println("Alumno registrado y guardado en alumnos.txt.");
                    break;

                case "2":
                    System.out.print("Cédula: ");
                    String cedulaP = teclado.nextLine().trim();
                    System.out.print("Nombre Completo: ");
                    String nombreP = teclado.nextLine().trim();
                    System.out.print("Correo Electrónico: ");
                    String correoP = teclado.nextLine().trim();
                    System.out.print("Especialidad Académica: ");
                    String espP = teclado.nextLine().trim();
                    System.out.print("Materia Asignada: ");
                    String matP = teclado.nextLine().trim();

                    Profesor nuevoProfesor = new Profesor(cedulaP, nombreP, correoP, espP, matP);
                    profesores.add(nuevoProfesor);
                    persistencia.guardarProfesor(nuevoProfesor);
                    System.out.println("Profesor registrado y guardado en profesores.txt.");
                    break;

                case "3":
                    System.out.print("Ingrese la Cédula del alumno: ");
                    String buscarCedula = teclado.nextLine().trim();
                    Alumno encontrado = null;

                    for (Alumno a : alumnos) {
                        if (a.getCedula().equalsIgnoreCase(buscarCedula)) {
                            encontrado = a;
                            break;
                        }
                    }

                    if (encontrado == null) {
                        System.out.println("No se encontró un alumno con la cédula " + buscarCedula + ".");
                    } else {
                        double nuevaNota = leerDoubleSeguro(teclado, "Ingrese la calificación: ");
                        encontrado.agregarNota(nuevaNota);
                        historialNotas.push(new RegistroNota(encontrado.getCedula(), nuevaNota));
                        persistencia.guardarListaAlumnos(alumnos);
                        System.out.println("Nota registrada para " + encontrado.getNombre() + ".");
                    }
                    break;

                case "4":
                    deshacerUltimaNota(alumnos, historialNotas, persistencia);
                    break;

                case "5":
                    generarColaCertificados(persistencia);
                    break;

                case "6":
                    mostrarReporteGeneral(persistencia);
                    break;

                case "7":
                    persistencia.guardarListaAlumnos(alumnos);
                    alumnos.clear();
                    profesores.clear();
                    historialNotas.clear();
                    ejecutando = false;
                    System.out.println("Cambios guardados y memoria limpia. ¡Hasta pronto!");
                    break;

                default:
                    System.out.println("Error: Ingrese un valor numérico válido");
                    break;
            }
        }

        teclado.close();
    }
}

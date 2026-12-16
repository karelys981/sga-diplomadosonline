#include <windows.h>
#include <iostream>
#include <fstream>
#include <sstream>
#include <vector>
#include <stack>
#include <queue>
#include <string>
#include <iomanip>
#include <algorithm>
#include <cctype>

using namespace std;

struct AccionNota {
    string cedula;
    int indiceNota;
    double notaAnterior;
};

static string trimTexto(const string& s) {
    size_t inicio = s.find_first_not_of(" \t\r\n");
    if (inicio == string::npos) return "";
    size_t fin = s.find_last_not_of(" \t\r\n");
    return s.substr(inicio, fin - inicio + 1);
}

static string aMayusculas(const string& s) {
    string res = trimTexto(s);
    for (char& c : res) {
        c = static_cast<char>(toupper(static_cast<unsigned char>(c)));
    }
    return res;
}

static string aMinusculas(const string& s) {
    string res = trimTexto(s);
    for (char& c : res) {
        c = static_cast<char>(tolower(static_cast<unsigned char>(c)));
    }
    return res;
}

static bool normalizarProgramaValido(const string& entrada, string& programaNormalizado) {
    string prog = aMinusculas(entrada);
    if (prog == "curso") {
        programaNormalizado = "Curso";
        return true;
    }
    if (prog == "diplomado") {
        programaNormalizado = "Diplomado";
        return true;
    }
    if (prog == "bootcamp") {
        programaNormalizado = "Bootcamp";
        return true;
    }
    return false;
}

class Persona {
protected:
    string cedula;
    string nombre;
    string correo;

public:
    Persona(string cedula, string nombre, string correo)
        : cedula(aMayusculas(cedula)), nombre(trimTexto(nombre)), correo(trimTexto(correo)) {}

    virtual ~Persona() = default;

    string getCedula() const { return cedula; }
    string getNombre() const { return nombre; }
    string getCorreo() const { return correo; }
};

class ProgramaAcademico {
public:
    virtual ~ProgramaAcademico() = default;

    virtual bool evaluarAprobacion(const double notas[3]) const {
        return false;
    }

protected:
    double calcularPromedioBase(const double notas[3]) const {
        double suma = notas[0] + notas[1] + notas[2];
        return suma / 3.0;
    }
};

class Curso : public ProgramaAcademico {
public:
    bool evaluarAprobacion(const double notas[3]) const override {
        return calcularPromedioBase(notas) >= 10.0;
    }
};

class Diplomado : public ProgramaAcademico {
public:
    bool evaluarAprobacion(const double notas[3]) const override {
        return calcularPromedioBase(notas) >= 14.0;
    }
};

class Bootcamp : public ProgramaAcademico {
public:
    bool evaluarAprobacion(const double notas[3]) const override {
        for (int i = 0; i < 3; i++) {
            if (notas[i] < 14.0) {
                return false;
            }
        }
        return true;
    }
};

class Alumno : public Persona {
private:
    string programa;
    double notas[3];

public:
    Alumno(string cedula, string nombre, string correo, string programa, const double n[3])
        : Persona(cedula, nombre, correo), programa(trimTexto(programa)) {
        for (int i = 0; i < 3; i++) {
            notas[i] = n[i];
        }
    }

    string getPrograma() const { return programa; }
    const double* getNotas() const { return notas; }

    double calcularPromedio() const {
        return (notas[0] + notas[1] + notas[2]) / 3.0;
    }

    int registrarNota(double nuevaNota, double& notaAnteriorOut) {
        for (int i = 0; i < 3; i++) {
            if (notas[i] == 0.0) {
                notaAnteriorOut = notas[i];
                notas[i] = nuevaNota;
                return i;
            }
        }
        notaAnteriorOut = notas[2];
        notas[2] = nuevaNota;
        return 2;
    }

    void restaurarNota(int indice, double valorAnterior) {
        if (indice >= 0 && indice < 3) {
            notas[indice] = valorAnterior;
        }
    }
};

class Profesor : public Persona {
private:
    string especialidad;
    string materia;

public:
    Profesor(string cedula, string nombre, string correo, string especialidad, string materia)
        : Persona(cedula, nombre, correo),
          especialidad(trimTexto(especialidad)),
          materia(trimTexto(materia)) {}

    string getEspecialidad() const { return especialidad; }
    string getMateria() const { return materia; }
};

class Persistencia {
private:
    const string ARCHIVO_ALUMNOS = "alumnos.txt";
    const string ARCHIVO_PROFESORES = "profesores.txt";
    const string ARCHIVO_CERTIFICADOS = "certificados_pendientes.txt";

public:
    void guardarListaAlumnos(const vector<Alumno*>& alumnos) const {
        ofstream out(ARCHIVO_ALUMNOS, ios::trunc);
        if (!out.is_open()) return;

        for (const Alumno* a : alumnos) {
            if (!a) continue;
            const double* n = a->getNotas();
            out << a->getCedula() << ", "
                << a->getNombre() << ", "
                << a->getCorreo() << ", "
                << a->getPrograma() << ", "
                << fixed << setprecision(1)
                << n[0] << ", " << n[1] << ", " << n[2] << "\n";
        }
    }

    void guardarProfesor(const Profesor* p) const {
        if (!p) return;
        ofstream out(ARCHIVO_PROFESORES, ios::app);
        if (!out.is_open()) return;

        out << p->getCedula() << ", "
            << p->getNombre() << ", "
            << p->getCorreo() << ", "
            << p->getEspecialidad() << ", "
            << p->getMateria() << "\n";
    }

    vector<Alumno*> cargarAlumnos() const {
        vector<Alumno*> lista;
        ifstream in(ARCHIVO_ALUMNOS);
        if (!in.is_open()) return lista;

        string linea;
        while (getline(in, linea)) {
            if (trimTexto(linea).empty()) continue;
            stringstream ss(linea);
            vector<string> partes;
            string item;
            while (getline(ss, item, ',')) {
                partes.push_back(trimTexto(item));
            }
            if (partes.size() >= 7) {
                double n[3] = {0.0, 0.0, 0.0};
                try {
                    n[0] = stod(partes[4]);
                    n[1] = stod(partes[5]);
                    n[2] = stod(partes[6]);
                } catch (...) {
                    n[0] = n[1] = n[2] = 0.0;
                }
                lista.push_back(new Alumno(partes[0], partes[1], partes[2], partes[3], n));
            }
        }
        return lista;
    }

    vector<Profesor*> cargarProfesores() const {
        vector<Profesor*> lista;
        ifstream in(ARCHIVO_PROFESORES);
        if (!in.is_open()) return lista;

        string linea;
        while (getline(in, linea)) {
            if (trimTexto(linea).empty()) continue;
            stringstream ss(linea);
            vector<string> partes;
            string item;
            while (getline(ss, item, ',')) {
                partes.push_back(trimTexto(item));
            }
            if (partes.size() >= 5) {
                lista.push_back(new Profesor(partes[0], partes[1], partes[2], partes[3], partes[4]));
            }
        }
        return lista;
    }

    void guardarCertificados(const vector<string>& lineasReporte, int totalGraduandos) const {
        ofstream out(ARCHIVO_CERTIFICADOS, ios::trunc);
        if (!out.is_open()) return;

        out << "========================================\n";
        out << "REPORTE DE CERTIFICADOS PENDIENTES\n";
        out << "========================================\n";
        out << "Total de graduandos en cola: " << totalGraduandos << "\n";
        for (const auto& l : lineasReporte) {
            out << l << "\n";
        }
        out << "========================================\n";
        out << "* Fin del reporte - Generado por SGA-DO *\n";
    }
};

static string formatPromedio(double valor) {
    ostringstream oss;
    oss << fixed << setprecision(1) << valor;
    return oss.str();
}

static ProgramaAcademico* crearPrograma(const string& nombreProg) {
    string prog = aMinusculas(nombreProg);
    if (prog == "diplomado") {
        return new Diplomado();
    }
    if (prog == "bootcamp") {
        return new Bootcamp();
    }
    return new Curso();
}

static bool existeCedulaAlumno(const vector<Alumno*>& alumnos, const string& cedula) {
    string objetivo = aMayusculas(cedula);
    for (const Alumno* a : alumnos) {
        if (a && aMayusculas(a->getCedula()) == objetivo) {
            return true;
        }
    }
    return false;
}

static bool existeCedulaProfesor(const vector<Profesor*>& profesores, const string& cedula) {
    string objetivo = aMayusculas(cedula);
    for (const Profesor* p : profesores) {
        if (p && aMayusculas(p->getCedula()) == objetivo) {
            return true;
        }
    }
    return false;
}

static bool parseDoubleSeguro(const string& entrada, double& resultado) {
    string limpia = trimTexto(entrada);
    if (limpia.empty()) return false;
    replace(limpia.begin(), limpia.end(), ',', '.');

    try {
        size_t idx = 0;
        double val = stod(limpia, &idx);
        if (idx != limpia.size()) return false;
        resultado = val;
        return true;
    } catch (...) {
        return false;
    }
}

static double leerNotaValida(const string& mensaje) {
    string linea;
    while (true) {
        cout << mensaje;
        if (!getline(cin, linea)) {
            cin.clear();
            continue;
        }
        double valor;
        if (!parseDoubleSeguro(linea, valor)) {
            cout << "[Error] Ingrese un valor numérico válido.\n";
            continue;
        }
        if (valor < 0.0 || valor > 20.0) {
            cout << "[Error] La nota debe estar entre 0 y 20 (no se permiten notas negativas).\n";
            continue;
        }
        return valor;
    }
}

static void liberarMemoria(vector<Alumno*>& alumnos, vector<Profesor*>& profesores) {
    for (Alumno* a : alumnos) {
        delete a;
    }
    alumnos.clear();

    for (Profesor* p : profesores) {
        delete p;
    }
    profesores.clear();
}

int main() {

    SetConsoleOutputCP(CP_UTF8);
    SetConsoleCP(CP_UTF8);
    Persistencia persistencia;
    vector<Alumno*> alumnos = persistencia.cargarAlumnos();
    vector<Profesor*> profesores = persistencia.cargarProfesores();
    stack<AccionNota> historialNotas;

    if (alumnos.empty()) {
        double n1[3] = {10.0, 10.0, 10.0};
        double n2[3] = {14.0, 14.0, 13.0};
        double n3[3] = {20.0, 20.0, 13.0};
        double n4[3] = {14.0, 15.0, 14.0};

        alumnos.push_back(new Alumno("V-101", "Ana Silva", "ana@email.com", "Curso", n1));
        alumnos.push_back(new Alumno("V-202", "Carlos Perez", "carlos@email.com", "Diplomado", n2));
        alumnos.push_back(new Alumno("V-303", "Maria Gomez", "maria@email.com", "Bootcamp", n3));
        alumnos.push_back(new Alumno("V-404", "Luis Rojas", "luis@email.com", "Bootcamp", n4));
        persistencia.guardarListaAlumnos(alumnos);
    }

    if (profesores.empty()) {
        Profesor* profSemilla = new Profesor("P-505", "Dr. Pedro Infante", "pedro@email.com", "Backend", "C++ y Algoritmos");
        profesores.push_back(profSemilla);
        persistencia.guardarProfesor(profSemilla);
    }

    string opcionStr;
    while (true) {
        cout << "\n==================================================\n";
        cout << "SGA-DO: SISTEMA DIPLOMADOSONLINE\n";
        cout << "==================================================\n";
        cout << "1. Registrar Alumno\n";
        cout << "2. Registrar Profesor\n";
        cout << "3. Registrar Notas a un Alumno\n";
        cout << "4. Deshacer Último Registro de Nota\n";
        cout << "5. Generar Cola de Certificados\n";
        cout << "6. Mostrar Reporte General\n";
        cout << "7. Salir\n";
        cout << "==================================================\n";
        cout << "Seleccione una opción (1-7): ";

        if (!getline(cin, opcionStr)) {
            cin.clear();
            continue;
        }

        string opLimpia = trimTexto(opcionStr);

        if (opLimpia == "1") {
            string cedula, nombre, correo, programaRaw, programaValido;
            cout << "Ingrese la Cédula: ";
            getline(cin, cedula);
            cedula = aMayusculas(cedula);

            cout << "Ingrese el Nombre: ";
            getline(cin, nombre);
            nombre = trimTexto(nombre);

            cout << "Ingrese el Correo: ";
            getline(cin, correo);
            correo = trimTexto(correo);

            cout << "Ingrese el Programa (Curso / Diplomado / Bootcamp): ";
            getline(cin, programaRaw);

            if (cedula.empty() || nombre.empty()) {
                cout << "[Error] La cédula y el nombre son obligatorios.\n";
                continue;
            }

            if (existeCedulaAlumno(alumnos, cedula)) {
                cout << "[Error] Ya existe un alumno registrado con la cédula " << cedula << ".\n";
                continue;
            }

            if (!normalizarProgramaValido(programaRaw, programaValido)) {
                cout << "[Error] Programa académico inválido. Solo se permite: Curso, Diplomado o Bootcamp.\n";
                continue;
            }

            double ceros[3] = {0.0, 0.0, 0.0};
            Alumno* nuevoAlumno = new Alumno(cedula, nombre, correo, programaValido, ceros);
            alumnos.push_back(nuevoAlumno);
            persistencia.guardarListaAlumnos(alumnos);
            cout << "Alumno registrado con éxito.\n";
        } else if (opLimpia == "2") {
            string cedula, nombre, correo, especialidad, materia;
            cout << "Ingrese la Cédula: ";
            getline(cin, cedula);
            cedula = aMayusculas(cedula);

            cout << "Ingrese el Nombre: ";
            getline(cin, nombre);
            nombre = trimTexto(nombre);

            cout << "Ingrese el Correo: ";
            getline(cin, correo);
            correo = trimTexto(correo);

            cout << "Ingrese la Especialidad: ";
            getline(cin, especialidad);
            especialidad = trimTexto(especialidad);

            cout << "Ingrese la Materia: ";
            getline(cin, materia);
            materia = trimTexto(materia);

            if (cedula.empty() || nombre.empty() || especialidad.empty() || materia.empty()) {
                cout << "[Error] Cédula, nombre, especialidad y materia son obligatorios.\n";
                continue;
            }

            if (existeCedulaProfesor(profesores, cedula)) {
                cout << "[Error] Ya existe un profesor registrado con la cédula " << cedula << ".\n";
                continue;
            }

            Profesor* nuevoProfesor = new Profesor(cedula, nombre, correo, especialidad, materia);
            profesores.push_back(nuevoProfesor);
            persistencia.guardarProfesor(nuevoProfesor);
            cout << "Profesor registrado con éxito.\n";
        } else if (opLimpia == "3") {
            string cedulaBuscada;
            cout << "Ingrese la Cédula del alumno: ";
            getline(cin, cedulaBuscada);
            cedulaBuscada = aMayusculas(cedulaBuscada);

            bool encontrado = false;
            for (Alumno* a : alumnos) {
                if (a && aMayusculas(a->getCedula()) == cedulaBuscada) {
                    double calificacion = leerNotaValida("Ingrese la calificación (0-20): ");
                    double anterior = 0.0;
                    int idx = a->registrarNota(calificacion, anterior);
                    historialNotas.push({a->getCedula(), idx, anterior});
                    persistencia.guardarListaAlumnos(alumnos);
                    cout << "Nota registrada para " << a->getNombre() << ".\n";
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) {
                cout << "No se encontró un alumno con esa cédula.\n";
            }
        } else if (opLimpia == "4") {
            if (historialNotas.empty()) {
                cout << "No hay registros de notas para deshacer.\n";
            } else {
                AccionNota ultima = historialNotas.top();
                historialNotas.pop();
                for (Alumno* a : alumnos) {
                    if (a && aMayusculas(a->getCedula()) == aMayusculas(ultima.cedula)) {
                        a->restaurarNota(ultima.indiceNota, ultima.notaAnterior);
                        persistencia.guardarListaAlumnos(alumnos);
                        cout << "Se deshizo el último registro de nota de " << a->getNombre() << ".\n";
                        break;
                    }
                }
            }
        } else if (opLimpia == "5") {
            queue<Alumno*> colaGraduandos;
            for (Alumno* a : alumnos) {
                if (!a) continue;
                ProgramaAcademico* prog = crearPrograma(a->getPrograma());
                if (prog->evaluarAprobacion(a->getNotas())) {
                    colaGraduandos.push(a);
                }
                delete prog;
            }

            vector<string> lineas;
            int contador = 1;
            int total = static_cast<int>(colaGraduandos.size());

            while (!colaGraduandos.empty()) {
                Alumno* grad = colaGraduandos.front();
                colaGraduandos.pop();

                lineas.push_back(to_string(contador) + ". [" + grad->getCedula() + "] " + grad->getNombre());
                lineas.push_back("   - Programa: " + grad->getPrograma());
                lineas.push_back("   - Promedio Final: " + formatPromedio(grad->calcularPromedio()));
                if (aMinusculas(grad->getPrograma()) == "bootcamp") {
                    lineas.push_back("   - Estatus: APROBADO (Cumple regla de ninguna nota < 14)");
                } else {
                    lineas.push_back("   - Estatus: APROBADO");
                }
                contador++;
            }

            persistencia.guardarCertificados(lineas, total);
            cout << "Cola procesada y exportada a certificados_pendientes.txt ("
                 << total << " graduandos).\n";
        } else if (opLimpia == "6") {
            vector<Profesor*> profActuales = persistencia.cargarProfesores();
            cout << "\n--- PROFESORES REGISTRADOS ---\n";
            for (const Profesor* p : profActuales) {
                if (!p) continue;
                cout << "[" << p->getCedula() << "] " << p->getNombre()
                     << " | Especialidad: " << p->getEspecialidad()
                     << " | Materia: " << p->getMateria() << "\n";
            }
            for (Profesor* p : profActuales) {
                delete p;
            }
            profActuales.clear();

            vector<Alumno*> alumActuales = persistencia.cargarAlumnos();
            cout << "\n--- ALUMNOS REGISTRADOS ---\n";
            for (const Alumno* a : alumActuales) {
                if (!a) continue;
                ProgramaAcademico* prog = crearPrograma(a->getPrograma());
                bool aprobado = prog->evaluarAprobacion(a->getNotas());
                delete prog;

                cout << "[" << a->getCedula() << "] " << a->getNombre()
                     << " | Programa: " << a->getPrograma()
                     << " | Promedio: " << formatPromedio(a->calcularPromedio())
                     << " | Estatus: " << (aprobado ? "APROBADO" : "REPROBADO") << "\n";
            }
            for (Alumno* a : alumActuales) {
                delete a;
            }
            alumActuales.clear();
        } else if (opLimpia == "7") {
            persistencia.guardarListaAlumnos(alumnos);
            liberarMemoria(alumnos, profesores);
            cout << "Memoria liberada y saliendo del sistema...\n";
            break;
        } else {
            cout << "[Error] Ingrese un valor numérico válido (1-7).\n";
        }
    }

    return 0;
}
from collections import deque
import os


# ==========================================
# SISTEMA DIPLOMADOSONLINE (SGA-DO)
# ==========================================

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
RUTA_ALUMNOS = os.path.join(BASE_DIR, "alumnos.txt")
RUTA_PROFESORES = os.path.join(BASE_DIR, "profesores.txt")
RUTA_CERTIFICADOS = os.path.join(BASE_DIR, "certificados_pendientes.txt")


# --- 1. CLASES Y POO (Herencia y Polimorfismo) ---
class ProgramaAcademico:
    def __init__(self, nombre):
        self.nombre = nombre

    def evaluar_aprobacion(self, notas):
        raise NotImplementedError("Las subclases deben implementar evaluar_aprobacion")

    @staticmethod
    def _tiene_notas_completas(notas, cantidad=3):
        if not notas or len(notas) < cantidad:
            return False
        return all(n > 0 for n in notas[:cantidad])


class Curso(ProgramaAcademico):
    def __init__(self):
        super().__init__("Curso")

    def evaluar_aprobacion(self, notas):
        if not self._tiene_notas_completas(notas, 3):
            return False
        promedio = sum(notas[:3]) / 3
        return promedio >= 10


class Diplomado(ProgramaAcademico):
    def __init__(self):
        super().__init__("Diplomado")

    def evaluar_aprobacion(self, notas):
        if not self._tiene_notas_completas(notas, 3):
            return False
        promedio = sum(notas[:3]) / 3
        return promedio >= 14


class Bootcamp(ProgramaAcademico):
    def __init__(self):
        super().__init__("Bootcamp")

    def evaluar_aprobacion(self, notas):
        if not self._tiene_notas_completas(notas, 3):
            return False
        return all(n >= 14 for n in notas[:3])


def crear_programa(tipo_programa):
    prog = tipo_programa.strip().lower()
    if "diplomado" in prog:
        return Diplomado()
    if "bootcamp" in prog:
        return Bootcamp()
    return Curso()


def normalizar_programa(tipo_programa):
    prog = tipo_programa.strip().lower()
    if prog in ("curso", "diplomado", "bootcamp"):
        return prog.capitalize()
    return None


class Persona:
    def __init__(self, cedula, nombre, correo):
        self.cedula = cedula.strip().upper()
        self.nombre = nombre.strip()
        self.correo = correo.strip()


class Alumno(Persona):
    def __init__(self, cedula, nombre, correo, tipo_programa, notas=None):
        super().__init__(cedula, nombre, correo)
        programa_limpio = normalizar_programa(tipo_programa)
        self.tipo_programa = programa_limpio if programa_limpio else tipo_programa.strip().capitalize()
        self.programa_obj = crear_programa(self.tipo_programa)
        if notas is not None and len(notas) == 3:
            self.notas = [int(n) for n in notas]
        else:
            self.notas = [0, 0, 0]

    def obtener_promedio(self):
        if not self.notas:
            return 0.0
        return sum(self.notas[:3]) / 3

    def evaluar_aprobacion(self):
        return self.programa_obj.evaluar_aprobacion(self.notas)

    def obtener_estatus(self):
        if self.evaluar_aprobacion():
            if isinstance(self.programa_obj, Bootcamp):
                return "APROBADO (Cumple regla de ninguna nota < 14)"
            return "APROBADO"
        if (
            isinstance(self.programa_obj, Bootcamp)
            and all(n > 0 for n in self.notas[:3])
            and any(n < 14 for n in self.notas[:3])
        ):
            return "REPROBADO (Regla: Ninguna nota < 14)"
        return "REPROBADO"

    def to_linea_txt(self):
        return (
            f"{self.cedula}, {self.nombre}, {self.correo}, "
            f"{self.tipo_programa}, {self.notas[0]}, {self.notas[1]}, {self.notas[2]}\n"
        )


class Profesor(Persona):
    def __init__(self, cedula, nombre, correo, especialidad, materia):
        super().__init__(cedula, nombre, correo)
        self.especialidad = especialidad.strip()
        self.materia = materia.strip()

    def to_linea_txt(self):
        return f"{self.cedula}, {self.nombre}, {self.correo}, {self.especialidad}, {self.materia}\n"


# --- 2. ESTRUCTURAS DE DATOS ---
pila_historial_notas = deque()  # LIFO: guarda tuplas (cedula, indice_nota)


# --- 3. FUNCIONES DE PERSISTENCIA (Archivos .txt) ---
def cargar_alumnos_desde_txt(ruta=RUTA_ALUMNOS):
    alumnos = []
    try:
        with open(ruta, "r", encoding="utf-8") as archivo:
            for linea in archivo:
                limpia = linea.strip()
                if not limpia:
                    continue
                datos = [campo.strip() for campo in limpia.split(",")]
                if len(datos) >= 7:
                    try:
                        notas = [int(datos[4]), int(datos[5]), int(datos[6])]
                        alumno = Alumno(datos[0], datos[1], datos[2], datos[3], notas)
                        alumnos.append(alumno)
                    except ValueError:
                        continue
    except FileNotFoundError:
        pass
    return alumnos


def guardar_todos_alumnos_en_txt(alumnos, ruta=RUTA_ALUMNOS):
    with open(ruta, "w", encoding="utf-8") as archivo:
        for alumno in alumnos:
            archivo.write(alumno.to_linea_txt())


def guardar_alumno_en_txt(alumno, ruta=RUTA_ALUMNOS):
    with open(ruta, "a", encoding="utf-8") as archivo:
        archivo.write(alumno.to_linea_txt())


def cargar_profesores_desde_txt(ruta=RUTA_PROFESORES):
    profesores = []
    try:
        with open(ruta, "r", encoding="utf-8") as archivo:
            for linea in archivo:
                limpia = linea.strip()
                if not limpia:
                    continue
                datos = [campo.strip() for campo in limpia.split(",")]
                if len(datos) >= 5:
                    cedula = datos[0]
                    nombre = datos[1]
                    correo = datos[2]
                    especialidad = datos[3]
                    materia = ", ".join(datos[4:])
                    prof = Profesor(cedula, nombre, correo, especialidad, materia)
                    profesores.append(prof)
    except FileNotFoundError:
        pass
    return profesores


def guardar_profesor_en_txt(profesor, ruta=RUTA_PROFESORES):
    with open(ruta, "a", encoding="utf-8") as archivo:
        archivo.write(profesor.to_linea_txt())


def existe_cedula_alumno(cedula, ruta=RUTA_ALUMNOS):
    cedula_obj = cedula.strip().upper()
    return any(al.cedula == cedula_obj for al in cargar_alumnos_desde_txt(ruta))


def existe_cedula_profesor(cedula, ruta=RUTA_PROFESORES):
    cedula_obj = cedula.strip().upper()
    return any(pr.cedula == cedula_obj for pr in cargar_profesores_desde_txt(ruta))


# --- 4. MENÚ PRINCIPAL Y LÓGICA ---
def mostrar_menu():
    print("\n==================================================")
    print("SGA-DO: SISTEMA DIPLOMADOSONLINE")
    print("==================================================")
    print("1. Registrar Alumno")
    print("2. Registrar Profesor")
    print("3. Registrar Notas a un Alumno")
    print("4. Deshacer Último Registro de Nota")
    print("5. Generar Cola de Certificados")
    print("6. Mostrar Reporte General")
    print("7. Salir")
    print("==================================================")


def main():
    alumnos_memoria = cargar_alumnos_desde_txt()
    profesores_memoria = cargar_profesores_desde_txt()

    while True:
        mostrar_menu()

        try:
            opcion = int(input("Seleccione una opción (1-7): ").strip())

            if opcion == 1:
                print("\n--- REGISTRO DE NUEVO ALUMNO ---")
                cedula = input("Ingrese Cédula (Ej. V-101): ").strip().upper()
                nombre = input("Ingrese Nombre Completo: ").strip()
                correo = input("Ingrese Correo Electrónico: ").strip()
                tipo_raw = input("Ingrese el Tipo de Programa (Curso, Diplomado, Bootcamp): ").strip()
                tipo_programa = normalizar_programa(tipo_raw)

                if not cedula or not nombre:
                    print("\n[Error] La cédula y el nombre son obligatorios.")
                    continue

                if not tipo_programa:
                    print("\n[Error] Tipo de programa inválido. Use Curso, Diplomado o Bootcamp.")
                    continue

                if existe_cedula_alumno(cedula):
                    print(f"\n[Error] Ya existe un alumno registrado con la cédula {cedula}.")
                    continue

                nuevo_alumno = Alumno(cedula, nombre, correo, tipo_programa)
                alumnos_memoria.append(nuevo_alumno)
                guardar_alumno_en_txt(nuevo_alumno)
                print(
                    f"\n¡Éxito! Alumno {nuevo_alumno.nombre} ({nuevo_alumno.cedula}) "
                    "registrado y guardado en alumnos.txt."
                )

            elif opcion == 2:
                print("\n--- REGISTRO DE NUEVO PROFESOR ---")
                cedula = input("Ingrese Cédula (Ej. P-505): ").strip().upper()
                nombre = input("Ingrese Nombre Completo: ").strip()
                correo = input("Ingrese Correo Electrónico: ").strip()
                especialidad = input("Ingrese Especialidad (Ej. Backend): ").strip()
                materia = input("Ingrese Materia Asignada (Ej. C++ y Algoritmos): ").strip()

                if not cedula or not nombre or not especialidad or not materia:
                    print("\n[Error] Cédula, nombre, especialidad y materia son obligatorios.")
                    continue

                if existe_cedula_profesor(cedula):
                    print(f"\n[Error] Ya existe un profesor registrado con la cédula {cedula}.")
                    continue

                nuevo_profesor = Profesor(cedula, nombre, correo, especialidad, materia)
                profesores_memoria.append(nuevo_profesor)
                guardar_profesor_en_txt(nuevo_profesor)
                print(
                    f"\n¡Éxito! Profesor {nuevo_profesor.nombre} ({nuevo_profesor.cedula}) "
                    "registrado y guardado en profesores.txt."
                )

            elif opcion == 3:
                print("\n--- REGISTRAR NOTA A UN ALUMNO ---")
                cedula_buscar = input("Ingrese la Cédula del alumno a buscar: ").strip().upper()
                alumnos = cargar_alumnos_desde_txt()
                alumnos_memoria = alumnos

                if not alumnos:
                    print("\n[Aviso] No hay alumnos registrados en alumnos.txt todavía.")
                    continue

                encontrado = False
                for alumno in alumnos:
                    if alumno.cedula == cedula_buscar:
                        encontrado = True
                        print(
                            f"Alumno encontrado: {alumno.nombre} | Programa: {alumno.tipo_programa} "
                            f"| Notas actuales: {alumno.notas}"
                        )

                        if all(n > 0 for n in alumno.notas):
                            print("[Aviso] Este alumno ya tiene sus 3 notas registradas.")
                            break

                        try:
                            nueva_nota = int(input("Ingrese la nota a registrar (0-20): ").strip())
                            if nueva_nota < 0 or nueva_nota > 20:
                                print("\n[Error] La nota debe estar entre 0 y 20.")
                                break

                            idx_modificado = None
                            for i in range(3):
                                if alumno.notas[i] == 0:
                                    alumno.notas[i] = nueva_nota
                                    idx_modificado = i
                                    break

                            if idx_modificado is not None:
                                pila_historial_notas.append((alumno.cedula, idx_modificado))
                                guardar_todos_alumnos_en_txt(alumnos)
                                print(
                                    f"¡Nota {nueva_nota} registrada con éxito en posición "
                                    f"{idx_modificado + 1}!"
                                )
                        except ValueError:
                            print("\n[Error]: Ingrese un valor numérico válido.")
                        break

                if not encontrado:
                    print(f"\n[Error] No se encontró ningún alumno con la cédula {cedula_buscar}.")

            elif opcion == 4:
                print("\n--- DESHACER ÚLTIMO REGISTRO DE NOTA (PILAS) ---")
                if not pila_historial_notas:
                    print("\n[Aviso] No hay acciones recientes en la pila para deshacer.")
                else:
                    cedula_afectada, idx_a_borrar = pila_historial_notas.pop()
                    alumnos = cargar_alumnos_desde_txt()
                    actualizado = False

                    for alumno in alumnos:
                        if alumno.cedula == cedula_afectada and 0 <= idx_a_borrar < 3:
                            alumno.notas[idx_a_borrar] = 0
                            actualizado = True
                            break

                    if actualizado:
                        alumnos_memoria = alumnos
                        guardar_todos_alumnos_en_txt(alumnos)
                        print(
                            f"\n¡Se ha deshecho la última nota registrada para la cédula "
                            f"{cedula_afectada}!"
                        )
                    else:
                        print(
                            f"\n[Aviso] No se encontró el registro de la cédula "
                            f"{cedula_afectada} en alumnos.txt."
                        )

            elif opcion == 5:
                print("\n--- GENERAR COLA DE CERTIFICADOS (COLAS) ---")
                alumnos = cargar_alumnos_desde_txt()
                alumnos_memoria = alumnos
                if not alumnos:
                    print("\n[Aviso] No hay alumnos registrados en alumnos.txt.")
                    continue

                cola_certificados = deque()
                for alumno in alumnos:
                    if alumno.evaluar_aprobacion():
                        cola_certificados.append(alumno)

                total_graduandos = len(cola_certificados)
                with open(RUTA_CERTIFICADOS, "w", encoding="utf-8") as cert_file:
                    cert_file.write("=========================================\n")
                    cert_file.write("REPORTE DE CERTIFICADOS PENDIENTES\n")
                    cert_file.write("=========================================\n")
                    cert_file.write(f"Total de graduandos en cola: {total_graduandos}\n\n")

                    contador = 1
                    while cola_certificados:
                        graduando = cola_certificados.popleft()
                        promedio = graduando.obtener_promedio()
                        cert_file.write(f"{contador}. [{graduando.cedula}] {graduando.nombre}\n")
                        cert_file.write(f"   - Programa: {graduando.tipo_programa}\n")
                        cert_file.write(f"   - Promedio Final: {promedio:.1f}\n")
                        cert_file.write(f"   - Estatus: {graduando.obtener_estatus()}\n\n")
                        contador += 1

                    cert_file.write("=========================================\n")
                    cert_file.write("* Fin del reporte - Generado por SGA-DO *\n")

                print(
                    f"\n¡Cola procesada con éxito! Se generó 'certificados_pendientes.txt' "
                    f"con {total_graduandos} graduando(s)."
                )

            elif opcion == 6:
                print("\n=================================")
                print("       REPORTE GENERAL DEL SGA     ")
                print("=================================")

                alumnos = cargar_alumnos_desde_txt()
                alumnos_memoria = alumnos
                print(f"\n--- LISTADO DE ALUMNOS ({len(alumnos)}) ---")
                if not alumnos:
                    print("No hay registros de alumnos todavía.")
                else:
                    for al in alumnos:
                        prom = al.obtener_promedio()
                        estatus = al.obtener_estatus()
                        print(
                            f"Cédula: {al.cedula} | Nombre: {al.nombre} | Correo: {al.correo} | "
                            f"Programa: {al.tipo_programa} | Notas: {al.notas} | "
                            f"Promedio: {prom:.1f} | Estatus: {estatus}"
                        )

                profesores = cargar_profesores_desde_txt()
                profesores_memoria = profesores
                print(f"\n--- LISTADO DE PROFESORES ({len(profesores)}) ---")
                if not profesores:
                    print("No hay registros de profesores todavía.")
                else:
                    for prof in profesores:
                        print(
                            f"Cédula: {prof.cedula} | Nombre: {prof.nombre} | Correo: {prof.correo} | "
                            f"Especialidad: {prof.especialidad} | Materia: {prof.materia}"
                        )

                print("=================================")
                input("\nPresione Enter para volver al menú...")

            elif opcion == 7:
                guardar_todos_alumnos_en_txt(alumnos_memoria)
                pila_historial_notas.clear()
                alumnos_memoria.clear()
                profesores_memoria.clear()
                print("\nSistema cerrado de forma segura. ¡Hasta luego!")
                break

            else:
                print("\n[Advertencia] Opción fuera de rango (1-7).")

        except ValueError:
            print("\n[Error]: Ingrese un valor numérico válido.")


if __name__ == "__main__":
    main()
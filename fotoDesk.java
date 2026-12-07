import java.util.Scanner;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.PrintWriter;

public class fotoDesk {

    static Scanner sc = new Scanner(System.in);

    static final String FORMATO_FECHA = "((0[1-9]|[12]\\d|3[01])/(0[13578]|1[02])"
            + "|(0[1-9]|[12]\\d|30)/(0[469]|11)"
            + "|(0[1-9]|1\\d|2\\d)/02)/20\\d{2}";

    static final String FORMATO_HORA = "(0?[1-9]|1[0-2]):[0-5]\\d ?(am|pm)";

    // Arreglos paralelos: Misma posición en todos para un mismo servicio.
    static final int MAX = 100;
    static final String[] nombres = new String[MAX];
    static final String[] telefonos = new String[MAX];
    static final String[] paquetes = new String[MAX];
    static final String[] fechas = new String[MAX];
    static final String[] horas = new String[MAX];
    static final String[] extras = new String[MAX];
    static final double[] totales = new double[MAX];
    static int cantidad = 0;

    static void mostrarMenu() {
        System.out.println("=====================================");
        System.out.println("              FotoDesk");
        System.out.println("=====================================");
        System.out.println(" ");
        System.out.println("1. Registros del dato del cliente");
        System.out.println("2. Seleccion de servicio (paquete,fecha y horario)");
        System.out.println("3. Seleccion de extras");
        System.out.println("4. Registrar servicios");
        // agregue la opción 5 para consultar servicios y se movió Salir a la 7 esto es
        // para que desde
        // el mismo menú puedas ver todos los servicios que ya se registraron antes
        System.out.println("5. Consultar Servicios");
        System.out.println("6. Servicios por precio (mayor a menor)");
        System.out.println("7. Salir");
        System.out.println("Seleccione alguna de las opciones: ");
    }

    static boolean nombreValido(String n) {
        if (n.isEmpty() || n.length() > 50 || n.length() < 3)
            return false;

        for (char c : n.toCharArray())
            if (!Character.isLetter(c) && c != ' ')
                return false;
        return true;
    }

    static String Pedirnombre() {
        String nombre;
        do {
            System.out.print("Escriba su nombre: ");
            nombre = sc.nextLine().trim();
            if (!nombreValido(nombre))
                System.out.println("Nombre inválido. Solo letras y espacios, máx 50, min 3, no vacio.");
        } while (!nombreValido(nombre));
        return nombre;
    }

    static String pedirTelefono() {
        String telefono;
        do {
            System.out.print("Ingrese el Numero del cliente: ");
            telefono = sc.nextLine().trim();
            if (!telefono.matches("\\d{10}")) {
                System.out.println("El telefono debe tener 10 digitos, solo numeros.");
            }
        } while (!telefono.matches("\\d{10}"));
        return telefono;
    }

    static void mostrarPaquetes() {
        System.out.println("-- Paquetes fotograficos --");
        System.out.println("1. 15 años (2000 MXN)");
        System.out.println("2. Boda (5000 MXN)");
        System.out.println("3. Fotografia empresarial para negocios (500 MXN)");
        System.out.println("4. Fotografia de productos (250 MXN)");
        System.out.println("5. Volver al menu");
        System.out.println("Ingrese una de las opciones: ");
    }

    static String pedirFecha() {
        String fecha;
        boolean valida;
        do {
            System.out.print("Ingrese la fecha del evento (dd/mm/aaaa): ");
            fecha = sc.nextLine().trim();
            valida = fecha.matches(FORMATO_FECHA);

            if (!valida) {
                System.out.println("Fecha inválida. Use el formato dd/mm/aaaa con una fecha que exista.");
            } else {
                String[] partes = fecha.split("/");
                int anio = Integer.parseInt(partes[2]);
                boolean esBisiesto = (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0;

                if (partes[0].equals("29") && partes[1].equals("02") && !esBisiesto) {
                    System.out.println("El " + anio + " no es bisiesto: febrero tiene 28 días.");
                    valida = false;
                }
            }
        } while (!valida);
        return fecha;
    }

    static String pedirHora() {
        String hora;
        boolean valida;
        do {
            System.out.print("Ingrese la hora del evento (hh:mm am/pm, ej. 02:30 pm): ");
            hora = sc.nextLine().trim().toLowerCase();
            valida = hora.matches(FORMATO_HORA);
            if (!valida) {
                System.out.println("Hora inválida. Use el formato hh:mm am/pm, con hora de 1 a 12.");
            }
        } while (!valida);
        return hora;
    }

    static void datosCliente(String Nombre, String Telefono) {
        System.out.println("- Datos del cliente -");
        System.out.println("Nombre completo: " + Nombre);
        System.out.println("Numero de contacto: " + Telefono);
        System.out.println(" ");
    }

    static void fechaServicio(String fecha, String Hora) {
        System.out.println("- Fecha del servicio -");
        System.out.println(fecha);
        System.out.println(Hora);
        System.out.println(" ");
    }

    static void servicio(String paquete) {
        System.out.println("- Servicios -");
        System.out.println(paquete);
        System.out.println(" ");
    }

    static void servicioExtra(String Extra) {
        System.out.println("¿Desea agregar servicio extra Fotografia con Dron?");
        System.out.println(Extra);
        System.out.println(" ");
    }

    static void precioIVA(double subtotal, double precio, double servicioExtra, double precioIVA, double Total) {
        System.out.println("Servicio - $" + precio);
        // Solo muestra el de Extra en el ticket si si se contrato
        if (servicioExtra > 0) {
            System.out.println("Extra - $" + servicioExtra);
        }
        System.out.println("IVA (16%) - $" + precioIVA); // Faltaba el precio IVA
        System.out.println(" ");
        System.out.println("-------------------");
        System.out.println("Subtotal: $" + subtotal);
        System.out.println("Total: $" + Total);
        System.out.println("=====================================");
    }

    // max va a recibir la opcion que envie el usuarioes como una cajita
    // reutilizable por que
    // se usara para cada seccion del menu

    static int validarOpcion(String opc, int max) {
        if (opc.matches("[1-" + max + "]")) {
            return Integer.parseInt(opc);
        }
        System.out.println("Opcion invalida (1-" + max + ").");
        return -1;
    }

    // Consulta leyendo paquetes.txt línea por línea
    static void consultarServicios() {
        System.out.print("Nombre o telefono a buscar (Enter para ver todos): ");
        String filtro = sc.nextLine().trim().toLowerCase();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO))) {
            String linea;
            boolean hayDatos = false;
            while ((linea = br.readLine()) != null) {
                if (filtro.isEmpty() || linea.toLowerCase().contains(filtro)) {
                    System.out.println(linea);
                    hayDatos = true;
                }
            }
            if (!hayDatos)
                System.out.println("No se encontraron registros.");
        } catch (IOException e) {
            System.out.println("No hay registros todavia.");
        }
    }

    static final String ARCHIVO = "paquetes.txt";

    static void guardarServicio(String linea) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO, true))) {
            pw.println(linea);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    // Guarda un servicio en todos los arreglos en la primera posición libre
    static void registrarEnArreglos(String n, String t, String p, String f,
            String h, String e, double tot) {
        if (cantidad < MAX) {
            nombres[cantidad] = n;
            telefonos[cantidad] = t;
            paquetes[cantidad] = p;
            fechas[cantidad] = f;
            horas[cantidad] = h;
            extras[cantidad] = e;
            totales[cantidad] = tot;
            cantidad++;
        } else {
            System.out.println("No se pueden registrar más servicios, ya no hay espacio.");
        }
    }

    // Al iniciar el programa pasa lo guardado en paquetes.txt a los arreglos
    static void cargarServicios() {
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] d = linea.split("\\|");
                if (d.length == 7)
                    registrarEnArreglos(d[0], d[1], d[2], d[3], d[4], d[5],
                            Double.parseDouble(d[6]));
            }
        } catch (IOException | NumberFormatException e) {
            // Si no hay archivo o hay error se ignora.
        }
    }

    static void intercambiarTexto(String[] a, int j) {
        String temp = a[j];
        a[j] = a[j + 1];
        a[j + 1] = temp;
    }

    // Intercambia la posición j con j + 1 en todos los arreglos.
    static void intercambiar(int j) {
        intercambiarTexto(nombres, j);
        intercambiarTexto(telefonos, j);
        intercambiarTexto(paquetes, j);
        intercambiarTexto(fechas, j);
        intercambiarTexto(horas, j);
        intercambiarTexto(extras, j);
        double temp = totales[j];
        totales[j] = totales[j + 1];
        totales[j + 1] = temp;
    }

    // Burbuja de mayor a menor por total
    static void ordenarPorTotalDescendente() {
        for (int i = 0; i < cantidad - 1; i++) {
            for (int j = 0; j < cantidad - 1 - i; j++) {
                if (totales[j] < totales[j + 1]) {
                    intercambiar(j);
                }
            }
        }
    }

    static void mostrarServicios(String titulo, String filtro) {
        int mostrados = 0;
        System.out.println(titulo);
        for (int i = 0; i < cantidad; i++) {
            if (coincide(i, filtro)) {
                mostrados++;
                System.out.println(mostrados + ". " + nombres[i] + " | " + paquetes[i]
                        + " | " + fechas[i] + " | " + horas[i] + " | $" + totales[i]);
            }
        }
        if (mostrados == 0)
            System.out.println("No se encontraron servicios.");
    }

    static String pedirFiltro() {
        System.out.print("Nombre o telefono del cliente (Enter para ver todos): ");
        return sc.nextLine().trim().toLowerCase();
    }

    static boolean coincide(int i, String filtro) {
        return filtro.isEmpty()
                || nombres[i].toLowerCase().contains(filtro)
                || telefonos[i].contains(filtro);
    }

    public static void main(String[] args) {
        int opcion, opcion2 = 0, opcion3 = 0;
        String Nombre = "", Telefono = "", paquete = "", fecha = "",
                Hora = "", Extra = "";
        double servicioExtra = 0, precio = 0, subtotal = 0, precioIVA = 0, Total = 0;

        cargarServicios();

        do {
            // Menu principal(Juan)
            do {
                mostrarMenu();
                String entrada = sc.nextLine().trim();
                // El menu principal ahora valida del 1 al 7
                opcion = validarOpcion(entrada, 7);
            } while (opcion == -1);

            switch (opcion) {
                case 1:
                    // Solicitud de nombre y telefono (Rafael)
                    Nombre = Pedirnombre();
                    Telefono = pedirTelefono();
                    // lo que hacemos es limpiar el servicio anterior si registran un cliente nuevo
                    paquete = "";
                    fecha = "";
                    Hora = "";
                    Extra = "";
                    precio = 0;
                    servicioExtra = 0;
                    break;

                case 2:
                    // No deja elegir paquete sin nombre y teléfono
                    if (Nombre.isEmpty() || Telefono.isEmpty()) {
                        System.out.println("Primero registra nombre y telefono (Opcion 1).");
                        break;
                    }

                    // Mostrar paquetes(Rafael)
                    do {
                        mostrarPaquetes();
                        opcion2 = validarOpcion(sc.nextLine().trim(), 5);
                    } while (opcion2 == -1);
                    if (opcion2 == 5)
                        break;

                    // Cree las variables temporales para no borrar nada de los datos anteriores
                    //
                    String nombrePaquete = "";
                    //
                    double precioPaquete = 0;
                    switch (opcion2) {
                        case 1:
                            nombrePaquete = "15 años";
                            precioPaquete = 2000.0;
                            break;
                        case 2:
                            nombrePaquete = "Boda";
                            precioPaquete = 5000.0;
                            break;
                        case 3:
                            nombrePaquete = "Fotografia empresarial";
                            precioPaquete = 500.0;
                            break;
                        case 4:
                            nombrePaquete = "Fotografia de productos";
                            precioPaquete = 250.0;
                            break;
                    }

                    // FECHA Y HORA (Juan)
                    // Solo se guardaba una fecha si habia 2 servicios o mas // Aporte Isaac:)
                    // Primero creamos las 2 variables

                    String nuevaFecha = pedirFecha();
                    String nuevaHora = pedirHora();

                    fecha = fecha.isEmpty() ? nuevaFecha : fecha + ", " + nuevaFecha;
                    Hora = Hora.isEmpty() ? nuevaHora : Hora + ", " + nuevaHora; // nuevaHora
                    paquete = paquete.isEmpty() ? nombrePaquete : paquete + ", " + nombrePaquete;
                    precio += precioPaquete;
                    // Esto sirve para resetear lo del dron antes se habia seleccionado el
                    // servicioExtra de dron entonces
                    // al volver al menu no debe aparecer seleccionado
                    Extra = "";
                    servicioExtra = 0;
                    break;

                case 3:
                    // No deja elegir extra sin paquete, fecha y hora
                    if (paquete.isEmpty() || fecha.isEmpty() || Hora.isEmpty()) {
                        System.out.println("Primero selecciona paquete, fecha y hora (Opcion 2).");
                        break;
                    }

                    // Servicio extra (Corzo)
                    do {
                        System.out.println("Desea añadir el servicio extra de dron por 300 MXN? (1. Si / 2. No)");
                        opcion3 = validarOpcion(sc.nextLine().trim(), 2);
                    } while (opcion3 == -1);

                    servicioExtra = (opcion3 == 1) ? 300 : 0;
                    Extra = (opcion3 == 1) ? "SI" : "NO";
                    break;

                case 4:
                    // No va a dejar imprimir si falta algún dato
                    if (Nombre.isEmpty() || Telefono.isEmpty() || paquete.isEmpty() || fecha.isEmpty() || Hora.isEmpty()
                            || Extra.isEmpty()) {
                        System.out.println("No puedes imprimir el ticket: completa primero las opciones 1, 2 y 3.");
                        break;
                    }

                    // Calculos(No para funcion)
                    subtotal = precio + servicioExtra;
                    precioIVA = subtotal * 0.16;
                    Total = subtotal + precioIVA;

                    System.out.println("=====================================");
                    System.out.println("        REGISTRO DE SERVICIO");
                    System.out.println("=====================================");
                    datosCliente(Nombre, Telefono);
                    fechaServicio(fecha, Hora);
                    servicio(paquete);
                    // Solo se muestra si el cliente eligio SI
                    if (Extra.equals("SI")) {
                        servicioExtra(Extra);
                    }
                    precioIVA(subtotal, precio, servicioExtra, precioIVA, Total);

                    // Guarda el ticket completo en el archivo de paquetes
                    guardarServicio(Nombre + "|" + Telefono + "|" + paquete + "|" + fecha + "|" + Hora + "|" + Extra
                            + "|" + Total);
                    // Tambien lo guarda en los arreglos (ANTES de limpiar las variables)
                    registrarEnArreglos(Nombre, Telefono, paquete, fecha, Hora, Extra, Total);
                    paquete = "";
                    fecha = "";
                    Hora = "";
                    Extra = "";
                    precio = 0;
                    servicioExtra = 0;
                    break;

                // Consulta los servicios
                case 5:
                    mostrarServicios("-- Servicios registrados --", pedirFiltro());
                    break;

                // Ordena con burbuja de mayor a menor y muestra el resultado
                case 6:
                    ordenarPorTotalDescendente();
                    mostrarServicios("-- Servicios de mayor a menor precio --", pedirFiltro());
                    break;

                // Solo cambiamos el numero de opcion salir a 7
                default:
                    if (opcion == 7) {
                        System.out.println("Gracias por utilizar el programa");
                    } else {
                        System.out.println("Opcion no valida");
                    }
            }

        } while (opcion != 7);

        sc.close();
    }
}
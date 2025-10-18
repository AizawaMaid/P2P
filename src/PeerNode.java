import java.net.*;
import java.io.*;
import java.util.Scanner;

public class PeerNode {
    private int port; // Puerto donde este nodo escucha

    public PeerNode(int port) {
        this.port = port;
    }

    // El nodo actúa como SERVIDOR: escucha mensajes de otros
    private void startServer() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("✅ MODO SERVIDOR: Escuchando en el puerto " + port);

                while (true) {
                    // Acepta una nueva conexión de un peer (cliente)
                    Socket clientSocket = serverSocket.accept();

                    // Maneja la conexión en un hilo para no bloquear el bucle principal
                    handleClient(clientSocket);
                }
            } catch (IOException e) {
                System.err.println("Error en el modo servidor: " + e.getMessage());
            }
        }).start();
    }

    // Lógica para manejar el mensaje entrante
    private void handleClient(Socket clientSocket) {
        new Thread(() -> {
            try (
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(clientSocket.getInputStream()));
            ) {
                String message = in.readLine();
                System.out.println("\n<<< RECIBIDO en " + port + ": " + message);
            } catch (IOException e) {
                System.err.println("Error al manejar el cliente: " + e.getMessage());
            } finally {
                try { clientSocket.close(); } catch (IOException ignored) {}
            }
        }).start();
    }

    // El nodo actúa como CLIENTE: envía un mensaje a otro peer
    private void startClient(String targetIp, int targetPort, String message) {
        try (
                // Conecta a la dirección IP y puerto del peer objetivo
                Socket socket = new Socket(targetIp, targetPort);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ) {
            out.println(message);
            System.out.println("\n>>> ENVIADO desde " + port + " a " + targetPort + ": " + message);
        } catch (ConnectException e) {
            System.err.println("\n❌ ERROR: No se pudo conectar al peer en " + targetPort + ". Asegúrate de que esté en ejecución.");
        } catch (IOException e) {
            System.err.println("Error al enviar mensaje: " + e.getMessage());
        }
    }

    // Interfaz de usuario para enviar mensajes
    public void start() {
        startServer(); // Inicia el componente servidor
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n-- Iniciando Nodo P2P en el puerto " + port + " --");
        System.out.println("Escribe 'ENVIAR <IP_destino> <Puerto_destino> <Mensaje>' (ej: ENVIAR localhost 8081 Hola)");

        while (true) {
            try {
                System.out.print("> ");
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("SALIR")) break;

                String[] parts = input.split(" ", 4);
                if (parts.length == 4 && parts[0].equalsIgnoreCase("ENVIAR")) {
                    String targetIp = parts[1];
                    int targetPort = Integer.parseInt(parts[2]);
                    String message = parts[3];
                    startClient(targetIp, targetPort, message); // Inicia el componente cliente
                } else {
                    System.out.println("Comando inválido. Usa: ENVIAR <IP> <Puerto> <Mensaje>");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: El puerto debe ser un número válido.");
            }
        }
    }


}
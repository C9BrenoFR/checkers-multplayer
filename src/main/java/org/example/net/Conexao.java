package org.example.net;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Conexao implements Connection, AutoCloseable {
    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter saida;

    private Conexao(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.saida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    // Host: abre a porta e espera um convidado
    public static Conexao hospedar(int porta) throws IOException {
        try (ServerSocket servidor = new ServerSocket(porta)) {
            return new Conexao(servidor.accept());
        }
    }

    // Convidado: conecta no host
    public static Conexao entrar(String ip, int porta) throws IOException {
        return new Conexao(new Socket(ip, porta));
    }

    public void enviar(String mensagem) {
        saida.println(mensagem);
    }

    // Espera chegar uma linha; retorna null se o outro lado fechou a conexão
    public String receber() throws IOException {
        return entrada.readLine();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
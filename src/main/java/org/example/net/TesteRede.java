package org.example.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class TesteRede {
    public static void main(String[] args) throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Digite 1 para hospedar ou 2 para entrar:");
        boolean souHost = console.readLine().trim().equals("1");

        String ip = "";
        if (souHost) {
            System.out.println("Esperando convidado...");
        } else {
            System.out.println("IP do host:");
            ip = console.readLine().trim();
        }

        try (Conexao c = souHost ? Conexao.hospedar(5000)
                : Conexao.entrar(ip, 5000)) {
            if (souHost) {
                HostGame.executar(c, console);
            } else {
                GuestGame.executar(c, console);
            }
        }
    }
}
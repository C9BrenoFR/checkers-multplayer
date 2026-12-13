package org.example.net;

import java.io.IOException;

public class TesteRede {
    public static void main(String[] args) throws IOException {
        boolean souHost = args.length > 0 && args[0].equals("host");

        if (souHost) System.out.println("Esperando convidado...");

        try (Conexao c = souHost ? Conexao.hospedar(5000)
                                 : Conexao.entrar("localhost", 5000)) {
            if (souHost) {
                c.enviar("Oi, convidado!");
                System.out.println("Recebi: " + c.receber());
            } else {
                System.out.println("Recebi: " + c.receber());
                c.enviar("Oi, host!");
            }
        }
    }
}
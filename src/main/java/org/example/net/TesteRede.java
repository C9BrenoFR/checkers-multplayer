package org.example.net;

import java.io.IOException;
import java.util.Scanner;

public class TesteRede {
    public static void main(String[] args) throws IOException {
        System.out.println("Digite 1 para hospedar ou 2 para entrar:");
        boolean souHost = new Scanner(System.in).nextLine().trim().equals("1");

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
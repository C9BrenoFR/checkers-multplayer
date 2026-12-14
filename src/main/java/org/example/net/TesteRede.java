package org.example.net;

import java.io.IOException;
import java.util.Scanner;

public class TesteRede {
    public static void main(String[] args) throws IOException {
        
        Scanner teclado = new Scanner(System.in);
        System.out.println("Digite 1 para hospedar ou 2 para entrar:");
        boolean souHost = teclado.nextLine().trim().equals("1");

        String ip = "";
        if (souHost) {
            System.out.println("Esperando convidado...");
        } else {
            System.out.println("IP do host:");
            ip = teclado.nextLine().trim();
        }

        try (Conexao c = souHost ? Conexao.hospedar(5000)
                                 : Conexao.entrar(ip, 5000)) {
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
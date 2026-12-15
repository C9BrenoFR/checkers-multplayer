package org.example;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    // Simula o teclado e guarda a saída sem deixar alterações nos outros testes.
    private String executar(String comandos) throws IOException {
        var teclado = System.in;
        var tela = System.out;
        var saida = new ByteArrayOutputStream();
        try (var captura = new PrintStream(saida, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(comandos.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captura);
            Main.main(new String[0]);
            return saida.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(teclado);
            System.setOut(tela);
        }
    }

    @Test
    void opcaoInvalidaPermiteConsultarRegrasESair() throws IOException {
        String tela = executar("9\n4\n0\n1\n");
        assertTrue(tela.contains("Opção inválida"));
        assertTrue(tela.contains("COMO JOGAR"));
        assertFalse(tela.contains("Vez das brancas"));
    }

    @Test
    void ajudaEFormatoInvalidoPreservamAVez() throws IOException {
        String tela = executar("1\nAJUDA\nabc\n B3   A4 \ndesistir\n0\n");
        assertTrue(tela.contains("COMO JOGAR"));
        assertTrue(tela.contains("Use duas casas"));
        assertTrue(tela.contains("Jogada das brancas: b3 -> a4"));
        assertTrue(tela.contains("Vitória das brancas"));
    }

    @Test
    void capturaObrigatoriaAtualizaPlacar() throws IOException {
        String tela = executar("1\nb3 a4\nc6 b5\nd3 c4\na4 c6\nsurrender\n0\n");
        assertTrue(tela.contains("captura obrigatória"));
        assertFalse(tela.contains("d3 -> c4"));
        assertTrue(tela.contains("Brancas 12 | Pretas 11"));
        assertTrue(tela.contains("Vitória das brancas"));
    }

    @Test
    void novaPartidaRecomecaComAsBrancas() throws IOException {
        String tela = executar("1\nb3 a4\ndesistir\n1\nDESISTIR\n0\n");
        int primeira = tela.indexOf("Vitória das brancas");
        assertTrue(primeira >= 0);
        assertTrue(tela.indexOf("Vitória das pretas") > primeira);
    }

    @Test
    void fimDaEntradaEncerraSemDeclararVencedor() throws IOException {
        String tela = executar("1\n");
        assertTrue(tela.contains("Vez das brancas"));
        assertFalse(tela.contains("Vitória"));
    }
}

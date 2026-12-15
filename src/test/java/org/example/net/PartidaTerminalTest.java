package org.example.net;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTerminalTest {
    // A fila substitui o socket. Uma fila vazia representa uma desconexão.
    private static class RedeSimulada implements Connection {
        final ArrayDeque<String> recebidas = new ArrayDeque<>();
        final List<String> enviadas = new ArrayList<>();

        public void enviar(String linha) {
            enviadas.add(linha);
        }

        public String receber() {
            return recebidas.poll();
        }
    }

    private BufferedReader teclado(String linhas) {
        return new BufferedReader(new StringReader(linhas));
    }

    @Test
    void anfitriaoEConvidadoReproduzemAMesmaPartida() throws IOException {
        var host = new RedeSimulada();
        List<String> comandos = List.of("JOGAR abc", "JOGAR c6 b5", "DESISTIR");
        host.recebidas.addAll(comandos);
        HostGame.executar(host, teclado("b3 a4\na4 c6\n"));
        assertEquals(List.of("INICIAR BLACK", "JOGADA_FEITA WHITE b3 a4",
                "INVALIDA INVALID_FORMAT", "JOGADA_FEITA BLACK c6 b5",
                "JOGADA_FEITA WHITE a4 c6", "VITORIA WHITE"), host.enviadas);

        var convidado = new RedeSimulada();
        convidado.recebidas.addAll(host.enviadas);
        GuestGame.executar(convidado, teclado("abc\najuda\nc6 b5\ndesistir\n"));
        assertEquals(comandos, convidado.enviadas);
        assertTrue(convidado.recebidas.isEmpty());
    }

    @Test
    void erroLocalNaoEhEnviadoAoConvidado() throws IOException {
        var rede = new RedeSimulada();
        HostGame.executar(rede, teclado("abc\nsurrender\n"));
        assertEquals(List.of("INICIAR BLACK", "VITORIA BLACK"), rede.enviadas);
    }

    @Test
    void convidadoNaoConsomeEntradaSeHostDesconectarAntesDaJogada() throws IOException {
        var rede = new RedeSimulada();
        rede.recebidas.add("INICIAR BLACK");
        var console = teclado("desistir\n");
        GuestGame.executar(rede, console);
        assertEquals("desistir", console.readLine());
        assertTrue(rede.enviadas.isEmpty());
    }
}

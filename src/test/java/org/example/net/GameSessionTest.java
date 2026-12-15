package org.example.net;

import org.example.game.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {

    private GameSession sessao;

    @BeforeEach
    void preparar() {
        sessao = new GameSession();
    }

    @Test
    void jogadaValidaVaiParaOsDoisLados() {
        var r = sessao.tratar(Player.WHITE, "JOGAR b3 c4");
        assertEquals(List.of("JOGADA_FEITA WHITE b3 c4"), r.paraRemetente());
        assertEquals(List.of("JOGADA_FEITA WHITE b3 c4"), r.paraAdversario());
        assertEquals(Player.BLACK, sessao.tabuleiro().getCurrentPlayer());
    }

    @Test
    void jogadaEhNormalizada() {
        var r = sessao.tratar(Player.WHITE, "jogar   B3   C4 ");
        assertEquals(List.of("JOGADA_FEITA WHITE b3 c4"), r.paraRemetente());
    }

    @Test
    void convidadoNaoJogaNaVezDoHost() {
        var r = sessao.tratar(Player.BLACK, "JOGAR a6 b5");
        assertEquals(List.of("INVALIDA NOT_YOUR_TURN"), r.paraRemetente());
        assertTrue(r.paraAdversario().isEmpty());
        assertEquals(Player.WHITE, sessao.tabuleiro().getCurrentPlayer());
    }

    @Test
    void jogadaInvalidaVaiSoParaQuemEnviou() {
        var r = sessao.tratar(Player.WHITE, "JOGAR a2 b3");
        assertEquals(List.of("INVALIDA INVALID_DESTINATION"), r.paraRemetente());
        assertTrue(r.paraAdversario().isEmpty());
    }

    @Test
    void comandoDesconhecidoEhFormatoInvalido() {
        assertEquals(List.of("INVALIDA INVALID_FORMAT"), sessao.tratar(Player.WHITE, "OLA").paraRemetente());
        assertEquals(List.of("INVALIDA INVALID_FORMAT"), sessao.tratar(Player.WHITE, "JOGAR").paraRemetente());
        assertEquals(List.of("INVALIDA INVALID_FORMAT"), sessao.tratar(Player.WHITE, "JOGAR surrender").paraRemetente());
        assertFalse(sessao.terminou());
    }

    @Test
    void desistirEncerraParaOsDoisLados() {
        var r = sessao.tratar(Player.BLACK, "DESISTIR");
        assertEquals(List.of("VITORIA WHITE"), r.paraRemetente());
        assertEquals(List.of("VITORIA WHITE"), r.paraAdversario());
        assertTrue(sessao.terminou());
        assertEquals(Player.WHITE, sessao.vencedor());
    }

    @Test
    void nadaFuncionaDepoisDoFimDeJogo() {
        sessao.tratar(Player.WHITE, "DESISTIR");
        var r = sessao.tratar(Player.WHITE, "JOGAR b3 c4");
        assertEquals(List.of("INVALIDA JOGO_ENCERRADO"), r.paraRemetente());
    }
}

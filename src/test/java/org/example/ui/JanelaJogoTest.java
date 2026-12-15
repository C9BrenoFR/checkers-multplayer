package org.example.ui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class JanelaJogoTest {
    // Executa os cliques na thread do Swing sem abrir uma janela visível.
    private void testar(Consumer<Map<String, JButton>> teste) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Swing precisa de ambiente gráfico");
        SwingUtilities.invokeAndWait(() -> {
            JanelaJogo janela = new JanelaJogo();
            try {
                Map<String, JButton> casas = new HashMap<>();
                for (Component painel : janela.getContentPane().getComponents()) {
                    if (painel instanceof JPanel grupo) {
                        for (Component item : grupo.getComponents()) {
                            if (item instanceof JButton casa && casa.getToolTipText() != null) {
                                casas.put(casa.getToolTipText(), casa);
                            }
                        }
                    }
                }
                assertEquals(64, casas.size());
                teste.accept(casas);
            } finally {
                janela.dispose();
            }
        });
    }

    @Test
    void segundoCliqueCancelaSelecao() throws Exception {
        testar(casas -> {
            JButton origem = casas.get("b3");
            Color fundo = origem.getBackground();
            origem.doClick(0);
            assertNotEquals(fundo, origem.getBackground());
            origem.doClick(0);
            assertEquals(fundo, origem.getBackground());
            casas.get("a4").doClick(0);
            assertFalse(origem.getText().isEmpty());
            assertTrue(casas.get("a4").getText().isEmpty());
        });
    }

    @Test
    void movimentoInvalidoMantemPecaETurno() throws Exception {
        testar(casas -> {
            casas.get("b3").doClick(0);
            casas.get("b4").doClick(0);
            assertFalse(casas.get("b3").getText().isEmpty());
            assertTrue(casas.get("b4").getText().isEmpty());
            casas.get("b3").doClick(0);
            casas.get("a4").doClick(0);
            assertTrue(casas.get("b3").getText().isEmpty());
            assertFalse(casas.get("a4").getText().isEmpty());
        });
    }

    @Test
    void capturaRemovePecaAdversariaETrocaCorNoDestino() throws Exception {
        testar(casas -> {
            Color brancas = casas.get("b3").getForeground();
            for (String casa : new String[]{"b3", "a4", "c6", "b5"}) {
                casas.get(casa).doClick(0);
            }
            assertFalse(casas.get("b5").getText().isEmpty());
            assertTrue(casas.get("c6").getText().isEmpty());
            casas.get("a4").doClick(0);
            casas.get("c6").doClick(0);
            assertTrue(casas.get("a4").getText().isEmpty());
            assertTrue(casas.get("b5").getText().isEmpty());
            assertFalse(casas.get("c6").getText().isEmpty());
            assertEquals(brancas, casas.get("c6").getForeground());
        });
    }
}

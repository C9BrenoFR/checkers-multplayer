package org.example.net;

import java.io.IOException;

public interface Connection {
    void enviar(String linha) throws IOException;

    String receber() throws IOException;
}

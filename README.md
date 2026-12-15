# Checkers Multiplayer

Implementação em Java do jogo de damas (checkers), com as regras básicas do jogo
(movimentação diagonal, captura obrigatória e promoção a dama).

## Requisitos

- Java 25
- Maven

## Interface gráfica (Swing)

Execute o método `main` de `org.example.ui.JanelaJogo` na IDE ou use o PowerShell na raiz do projeto.

```powershell
mvn compile
java -cp target/classes org.example.ui.JanelaJogo
```

- **Jogar localmente** permite que duas pessoas alternem as jogadas no mesmo computador.
- **Hospedar** inicia a partida como brancas e espera uma conexão TCP na porta 5000.
- **Entrar por IP** conecta as pretas ao endereço do anfitrião. Para testar no mesmo computador, abra uma segunda janela e use `127.0.0.1`.

As brancas começam. Clique na peça e depois no destino. Clique novamente na peça para cancelar a seleção. O círculo duplo identifica uma dama. Para iniciar outra partida, feche a janela e execute o programa novamente.

## Jogar pelo terminal

```powershell
mvn compile
java -cp target/classes org.example.Main
```

Ou, pela sua IDE, rode o método `main` da classe [`Main`](src/main/java/org/example/Main.java).

Escolha **1** para jogar no mesmo computador, **2** para hospedar, **3** para entrar por IP, **4** para consultar as regras ou **0** para sair. Em rede, o anfitrião joga de brancas e o convidado de pretas. Use a porta TCP 5000. Para jogar em dois terminais no mesmo computador, hospede no primeiro e informe `127.0.0.1` no segundo.

Na sua vez, digite uma jogada como `b3 c4`, use `ajuda` para rever as regras ou `desistir` para encerrar a partida. O comando `surrender` também funciona. Ao fim da partida, o menu reaparece.

## Como rodar os testes

```powershell
mvn test
```

Além das regras e da sessão de jogo, a suíte verifica o menu e os comandos (`MainTest`), a troca de mensagens com uma conexão simulada (`PartidaTerminalTest`) e os cliques no tabuleiro (`JanelaJogoTest`). Os testes de Swing são ignorados quando o Java está em modo `headless`, sem ambiente gráfico.

## Estrutura do projeto

```text
src/main/java/org/example/
├── Main.java            # Menu e modos de jogo pelo terminal
├── ui/                  # Janela Swing e leitura de comandos
├── net/                 # Conexão, sessão e protocolo
└── game/
    ├── Board.java        # Tabuleiro e regras do jogo
    ├── Move.java         # Representa um movimento (origem -> destino)
    ├── MoveStatus.java   # Resultado da validação/execução de um movimento
    ├── Player.java       # Os dois jogadores (BLACK e WHITE)
    ├── Position.java     # Uma posição (linha, coluna) no tabuleiro
    └── Square.java       # O conteúdo de uma casa do tabuleiro
```

## O tabuleiro (`Board`)

A classe [`Board`](src/main/java/org/example/game/Board.java) representa o estado
completo de uma partida: a grade `8x8` de casas, o jogador da vez e a contagem de
peças restantes de cada lado.

### Criando um tabuleiro

```java
Board board = new Board();
```

O construtor monta o tabuleiro inicial de damas:

- As casas são jogáveis apenas quando `(linha + coluna) % 2 == 1`; as demais ficam
  marcadas como `EMPTY_INVALID` e nunca recebem peças.
- As 3 primeiras linhas (índices `0`–`2`) começam com peças brancas (`WHITE`).
- As 3 últimas linhas (índices `5`–`7`) começam com peças pretas (`BLACK`).
- As linhas do meio (`3` e `4`) começam vazias (`EMPTY_VALID`).
- O jogador `WHITE` sempre começa jogando, e cada lado inicia com 12 peças.

### Consultando o estado

| Método | Descrição |
| --- | --- |
| `getCurrentPlayer()` | Retorna o `Player` da vez. |
| `getSquare(int row, int col)` | Retorna o `Square` na posição indicada (`row`/`col` de `0` a `7`). |
| `getWhitePieces()` | Quantidade de peças brancas restantes. |
| `getBlackPieces()` | Quantidade de peças pretas restantes. |

### Fazendo uma jogada

```java
MoveStatus status = board.move("b3 c4");
```

O método `move(String input)` aceita uma string com a casa de **origem** e a casa de
**destino**, separadas por espaço. Cada casa é escrita como uma letra de coluna
(`A`–`H`) seguida de um número de linha (`1`–`8`), por exemplo `b3 c4`. Maiúsculas e
minúsculas são equivalentes.

Também é possível desistir da partida enviando `"surrender"` — o jogador da vez perde
imediatamente.

Regras aplicadas na validação do movimento:

- Só é possível mover uma peça do próprio jogador (`NOT_YOUR_PIECE`) que exista
  na origem informada (`INVALID_ORIGIN`), para uma casa vazia e jogável
  (`INVALID_DESTINATION`), em linha diagonal (`INVALID_MOVEMENT`).
- Peças comuns só andam uma casa por vez para frente (direção depende da cor) ou
  capturam saltando duas casas sobre uma peça adversária (`INVALID_DIRECTION` /
  `INVALID_MOVEMENT` nos demais casos).
- Damas (`WHITE_KING`/`BLACK_KING`) podem andar qualquer distância na diagonal, em
  qualquer direção, desde que não passem por mais de uma peça adversária e não
  passem por nenhuma peça própria no caminho.
- Se existir alguma captura disponível para o jogador da vez, jogar um movimento
  sem captura retorna `CAPTURE_REQUIRED` (a captura é obrigatória).
- Peças que alcançam a última linha do lado adversário são promovidas a dama
  automaticamente.
- Quando um jogador fica sem peças ou sem jogadas possíveis, o método retorna
  `WHITE_WIN` ou `BLACK_WIN`.

### Exibindo o tabuleiro

- `printBoard()` imprime o tabuleiro atual no console, com colunas `A`–`H` e linhas
  `1`–`8`.
- `printTutorial()` imprime um tutorial com os símbolos usados e as regras básicas
  do jogo.

## Os enums

### `Player`

[`Player`](src/main/java/org/example/game/Player.java) representa os dois lados da
partida:

```java
public enum Player {
    BLACK,
    WHITE
}
```

### `Square`

[`Square`](src/main/java/org/example/game/Square.java) representa o conteúdo de uma
casa do tabuleiro:

| Valor | Símbolo | Descrição |
| --- | --- | --- |
| `EMPTY_VALID` | `.` | Casa vazia onde é possível jogar. |
| `EMPTY_INVALID` | `░` | Casa que nunca recebe peças (não jogável). |
| `WHITE` | `○` | Peça branca comum. |
| `WHITE_KING` | `◎` | Dama branca. |
| `BLACK` | `●` | Peça preta comum. |
| `BLACK_KING` | `◉` | Dama preta. |

Métodos úteis:

- `symbol()` — retorna o caractere usado para representar a casa no tabuleiro impresso.
- `isKing()` — indica se a casa contém uma dama (`WHITE_KING` ou `BLACK_KING`).
- `owner()` — retorna o `Player` dono da peça na casa, ou `null` se a casa estiver vazia.
- `belongsTo(Player player)` — indica se a peça da casa pertence ao jogador informado.
- `promoted()` — retorna a versão "dama" do valor atual (peças comuns viram damas;
  damas e casas vazias permanecem iguais).
- `Square.fromSymbol(char c)` — método estático que retorna o `Square` correspondente
  a um símbolo, lançando `IllegalArgumentException` se o símbolo for desconhecido.

### `MoveStatus`

[`MoveStatus`](src/main/java/org/example/game/MoveStatus.java) representa o
resultado de uma tentativa de movimento, retornado pelo método `Board.move(String)`:

| Valor | Significado |
| --- | --- |
| `OK` | O movimento foi validado e executado com sucesso. |
| `NOT_YOUR_TURN` | Não é a vez do jogador que tentou mover. |
| `NOT_YOUR_PIECE` | A peça na origem não pertence ao jogador da vez. |
| `INVALID_ORIGIN` | Não há peça na casa de origem. |
| `INVALID_DESTINATION` | A casa de destino não está vazia ou não é jogável. |
| `INVALID_MOVEMENT` | O movimento não segue as regras de deslocamento/captura. |
| `INVALID_FORMAT` | A string informada não pôde ser interpretada como um movimento. |
| `INVALID_DIRECTION` | Peça comum tentando mover para a direção errada. |
| `WHITE_WIN` | As brancas venceram a partida. |
| `BLACK_WIN` | As pretas venceram a partida. |
| `CAPTURE_REQUIRED` | Existe uma captura obrigatória disponível e o movimento informado não captura. |

## Tipos auxiliares

- [`Position`](src/main/java/org/example/game/Position.java): `record` que guarda
  uma coordenada `(row, col)` no tabuleiro, validando que ambos os valores estejam
  entre `0` e `7`.
- [`Move`](src/main/java/org/example/game/Move.java): `record` que guarda uma
  posição de origem e uma de destino, com métodos auxiliares para calcular a
  distância, direção (`stepRow`/`stepCol`), se o movimento é diagonal
  (`isDiagonal()`) e para obter posições intermediárias do caminho (`at(int i)`).

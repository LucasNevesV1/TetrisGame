# Funcionalidade Hold Piece - Documentação

## Visão Geral
A funcionalidade `holdPiece()` permite ao jogador guardar a peça atual para utilizá-la mais tarde, seguindo as regras clássicas do Tetris moderno.

## Regras de Funcionamento

1. **Primeira vez usando Hold**: Se nenhuma peça estiver guardada, a peça atual vai para o espaço de "hold" e uma nova peça é gerada da fila.

2. **Troca de peças**: Se já houver uma peça guardada, o jogo troca a peça atual pela peça guardada.

3. **Limitação por rodada**: O jogador só pode usar o hold **uma vez por rodada**. Depois de guardar/trocar uma peça, ele só poderá usar o hold novamente quando a peça atual for colocada no tabuleiro.

4. **Tecla de atalho**: O jogador pressiona **Shift** para ativar o hold.

## Implementação

### 1. Variáveis Adicionadas na Classe Board

```java
// Peça guardada no espaço de hold (null se vazio)
private Piece heldPiece;

// Controla se o jogador pode usar o hold nesta rodada
// true = pode usar | false = já usou nesta rodada
private boolean canHold;
```

### 2. Inicialização no Construtor

```java
public Board() {
    boardGrid = new Shape.Tetrominoe[BOARD_WIDTH * BOARD_HEIGHT];
    currentPiece = new Piece();
    nextPiece = new Piece();
    heldPiece = null;          // Inicialmente não há peça guardada
    canHold = true;            // Permitir usar hold na primeira vez
    loadHighScore();
    clearBoard();
}
```

### 3. Reset ao Iniciar Novo Jogo

```java
public void start() {
    // ... outros códigos de reset ...
    heldPiece = null;          // Limpar a peça guardada
    canHold = true;            // Permitir usar hold
    clearBoard();
    nextPiece.setRandomShape();
    newPiece();
}
```

### 4. Reativar Hold ao Soltar Peça

```java
private void pieceDropped() {
    // ... código de adicionar peça ao tabuleiro ...
    removeFullLines();
    
    // Permitir usar hold novamente quando uma nova peça for gerada
    canHold = true;
    
    if (!isGameOver) {
        newPiece();
    }
}
```

### 5. Método Principal: holdPiece()

```java
/**
 * Função holdPiece() - Permite ao jogador guardar a peça atual para usar depois.
 * 
 * Comportamento:
 * 1. Se canHold for false, não permite trocar (jogador já usou o hold nesta rodada)
 * 2. Se não houver peça guardada:
 *    - Move a peça atual para o hold
 *    - Gera uma nova peça (da fila next)
 * 3. Se já houver peça guardada:
 *    - Troca a peça atual pela peça guardada
 * 4. Marca canHold como false para impedir uso múltiplo na mesma rodada
 */
public void holdPiece() {
    // Verificar se o jogador pode usar o hold
    if (!canHold) {
        return; // Já usou o hold nesta rodada
    }
    
    // Caso 1: Não há peça guardada
    if (heldPiece == null) {
        // Guardar a forma da peça atual
        heldPiece = new Piece();
        heldPiece.setShape(currentPiece.getShape());
        
        // Gerar uma nova peça da fila (nextPiece)
        currentPiece = nextPiece;
        currentPiece.setX(BOARD_WIDTH / 2);
        currentPiece.setY(BOARD_HEIGHT - 1 + currentPiece.minY());
        
        // Gerar próxima peça
        nextPiece = new Piece();
        nextPiece.setRandomShape();
    } 
    // Caso 2: Já existe uma peça guardada - fazer a troca
    else {
        // Salvar a forma da peça atual temporariamente
        Shape.Tetrominoe tempShape = currentPiece.getShape();
        
        // Trocar: peça atual recebe a peça guardada
        currentPiece.setShape(heldPiece.getShape());
        currentPiece.setX(BOARD_WIDTH / 2);
        currentPiece.setY(BOARD_HEIGHT - 1 + currentPiece.minY());
        
        // A peça guardada agora é a que estava em jogo
        heldPiece.setShape(tempShape);
    }
    
    // Impedir que o jogador use o hold novamente até a próxima peça
    canHold = false;
}
```

### 6. Getters Públicos

```java
// Retorna a peça guardada (ou null se não houver)
public Piece getHeldPiece() { 
    return heldPiece; 
}

// Retorna se o jogador pode usar o hold neste momento
public boolean canUseHold() { 
    return canHold; 
}
```

### 7. Integração no GameController

```java
@Override
public void keyPressed(KeyEvent e) {
    int keycode = e.getKeyCode();
    
    // ... outros controles ...
    
    if (board.isPaused()) {
        return;
    }

    switch (keycode) {
        case KeyEvent.VK_LEFT:
            board.moveLeft();
            break;
        case KeyEvent.VK_RIGHT:
            board.moveRight();
            break;
        case KeyEvent.VK_DOWN:
            board.movePieceDown();
            break;
        case KeyEvent.VK_UP:
            board.rotateRight();
            break;
        case KeyEvent.VK_Z:
            board.rotateLeft();
            break;
        case KeyEvent.VK_SPACE:
            board.dropDown();
            break;
        case KeyEvent.VK_SHIFT:
            // Ativa a função de hold (guardar/trocar peça)
            board.holdPiece();
            break;
    }
    
    updateView();
}
```

## Visualização na Interface

A peça guardada é exibida no painel lateral direito (InfoPanel), em um bloco dedicado chamado "PEÇA GUARDADA", localizado acima do bloco "PRÓXIMA PEÇA".

### Método de Desenho no InfoPanel

```java
private int drawHoldPiecePanel(Graphics2D g, String title, int x, int y, 
                               int width, int height, Color textColor) {
    // Desenha o fundo e bordas do painel
    // ...
    
    // Desenha a peça guardada se existir
    Piece heldPiece = board.getHeldPiece();
    if (heldPiece != null) {
        // Renderiza os 4 blocos da peça
        for (int i = 0; i < 4; i++) {
            int px = previewX + (heldPiece.x(i) + 1) * SQUARE_PREVIEW_SIZE;
            int py = previewY + (1 - heldPiece.y(i)) * SQUARE_PREVIEW_SIZE;
            drawSquare(g, px, py, heldPiece.getShape(), SQUARE_PREVIEW_SIZE);
        }
    } else {
        // Se não houver peça guardada, mostra "VAZIO"
        g.drawString("VAZIO", emptyX, emptyY);
    }
    
    return y + height;
}
```

## Fluxo de Uso

```
1. Jogador pressiona SHIFT
   ↓
2. holdPiece() verifica canHold
   ↓ (se true)
3a. Se heldPiece == null:
    - Guarda peça atual
    - Pega próxima peça da fila
    OU
3b. Se heldPiece != null:
    - Troca peça atual com guardada
   ↓
4. canHold = false (bloqueia novo hold)
   ↓
5. Jogador joga com a nova peça
   ↓
6. Peça é colocada no tabuleiro (pieceDropped)
   ↓
7. canHold = true (permite hold novamente)
   ↓
8. Nova peça é gerada
```

## Comandos do Jogo Atualizados

```
← MOVER ESQUERDA
→ MOVER DIREITA
↓ MOVER BAIXO
↑ ROTACIONAR
Z ROTACIONAR
ESPAÇO SOLTAR
SHIFT GUARDAR  ← NOVO
P PAUSAR
G SOMBRA
```

## Vantagens desta Implementação

1. **Código limpo e organizado**: Toda a lógica está em um único método bem documentado
2. **Segurança**: Impede uso abusivo através da flag `canHold`
3. **Integração simples**: Apenas uma linha de código no GameController
4. **Visual intuitivo**: Painel dedicado mostra claramente qual peça está guardada
5. **Compatível com o restante do jogo**: Usa as mesmas classes Piece e Shape existentes

## Exemplo de Uso no Jogo

```
Situação: Peça "I" caindo, mas o jogador quer uma peça "L"

1. Jogador pressiona SHIFT
   - Peça "I" vai para o hold
   - Nova peça (ex: "T") aparece

2. Jogador joga com a peça "T" e a coloca no tabuleiro

3. Nova peça aparece (ex: "L" - a que ele queria!)

4. Jogador pressiona SHIFT novamente
   - Peça "L" vai para o hold
   - Peça "I" (que estava guardada) volta ao jogo

5. Jogador usa a peça "I" e a coloca

6. Agora ele pode usar SHIFT para pegar a peça "L" de volta!
```

---

**Nota**: Esta implementação segue o padrão MVC do projeto, mantendo a lógica no Model (Board), o controle no Controller (GameController) e a visualização no View (InfoPanel).

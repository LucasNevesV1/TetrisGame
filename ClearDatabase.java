import com.tetris.db.Database;

/**
 * Utilitário para limpar o banco de dados do jogo Tetris.
 * Execute este arquivo para zerar todos os registros.
 */
public class ClearDatabase {
    public static void main(String[] args) {
        System.out.println("Limpando banco de dados...");
        Database.clearDatabase();
        System.out.println("Processo concluído!");
    }
}

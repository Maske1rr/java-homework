// отвечает за конфигурацию игры
public class GameConfig {
	// перечисление сложностей
	public enum Difficulty { EASY, MEDIUM, HARD }
	// метод для получения количества попыток в зависимости от сложности
	public static int attemptsFor(Difficulty d) {
		switch (d) {
			// для легкого - 6 попыток ввода буквы
			case EASY: return 6;
			// для среднего - 6 попыток ввода буквы
			case MEDIUM: return 5;
			// для сложного - 5 попыток ввода буквы
			case HARD: return 4;
			// по умолчанию - средний уровень сложности
			default: return 5;
		}
	}
}

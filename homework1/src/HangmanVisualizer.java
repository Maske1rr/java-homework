// импорт множеств из встроенной библиотеки
import java.util.Set;

// визуализатор основной части игры
// (виселица, отображение состояния отгадывания слова, ошибочные попытки, оставшиеся попытки)
public class HangmanVisualizer {
	// неизменемый массив строк со свеми вариантами отображения виселицы
	private static final String[] STAGES = new String[] {
		"  +---+\n  |   |\n      |\n      |\n      |\n      |\n=========",
		"  +---+\n  |   |\n  O   |\n      |\n      |\n      |\n=========",
		"  +---+\n  |   |\n  O   |\n  |   |\n      |\n      |\n=========",
		"  +---+\n  |   |\n  O   |\n /|   |\n      |\n      |\n=========",
		"  +---+\n  |   |\n  O   |\n /|\\  |\n      |\n      |\n=========",
		"  +---+\n  |   |\n  O   |\n /|\\  |\n /    |\n      |\n=========",
		"  +---+\n  |   |\n  O   |\n /|\\  |\n / \\  |\n      |\n========="
	};

	// уровень сложности игры задаёт начальную стадию виселицы
	public enum Difficulty {
		EASY, MEDIUM, HARD
	}

	// сама функция вывода
	// передается загаданное слово, множество угаданных букв, множество ошибочных букв, максимальное количество попыток, уровень сложности
	public void render(String secretWord, Set<Character> correct, Set<Character> wrong, int maxAttempts, Difficulty difficulty) {
		// переменная для выбора отображения виселицы на основе количества ошибок и сложности
		int baseIndex;
		// выбор начальной стадии виселицы в зависимости от сложности
		switch (difficulty) {
			case MEDIUM:
				baseIndex = 1;
				break;
			case HARD:
				baseIndex = 2;
				break;
			case EASY:
			default:
				baseIndex = 0;
				break;
		}
		// вывод первого выбора отображения виселицы
		System.out.println(STAGES[Math.min(baseIndex + wrong.size(), STAGES.length - 1)]);
		StringBuilder mask = new StringBuilder();
		// перебор каждого символа в загаданном слове
		for (char ch : secretWord.toCharArray()) {
			// переменная-проверка, угадана ли буква (в любом регистре)
			boolean guessed = correct.contains(ch) || correct.contains(Character.toLowerCase(ch)) || correct.contains(Character.toUpperCase(ch));
			// если символ угадан - вставляем его в маску
			if (guessed) {
				mask.append(ch);
			}
			// иначе вставляем подчеркивание по заданию
			else {
				mask.append('_');
			}
			// пробел для читаемости или дизайна типа того короче
			mask.append(' ');
		}
		// вывод секретного слова с отгаданными частями
		System.out.println("\nWord: " + mask.toString().trim());
		// вывод ошибочных множества букв
		System.out.println("Wrong guesses: " + wrong);
		// вывод оставшихся попыток
		System.out.println("Attempts remaining: " + (maxAttempts - wrong.size()));
	}
}

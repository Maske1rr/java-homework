// библиотека для работы с хэшами хз хз
import java.util.HashSet;
// библиотека для работы с множествами
import java.util.Set;

// основной класс игры, который связывает все остальные классы и реализует логику игровой сессии
public class Game {
	// создание экземпляров необходимых классов для игры
	private final WordDictionary dict = new WordDictionary();
	private final HangmanVisualizer viz = new HangmanVisualizer();
	private final PlayerInput input = new PlayerInput();

	public void playInteractive() {
		// создание случайеых настроек для игровой сессии
		GameConfig.Difficulty diff = dict.getRandomDifficulty();
		HangmanVisualizer.Difficulty vizDiff;
		switch (diff) {
			case MEDIUM:
				vizDiff = HangmanVisualizer.Difficulty.MEDIUM;
				break;
			case HARD:
				vizDiff = HangmanVisualizer.Difficulty.HARD;
				break;
			case EASY:
			default:
				vizDiff = HangmanVisualizer.Difficulty.EASY;
				break;
		}
		String category = dict.getRandomCategory(diff);
		String secret = dict.getRandomWord(diff, category);
		String secretLower = secret.toLowerCase();
		int maxAttempts = GameConfig.attemptsFor(diff);

		// вывод выпавшей категории и сложности игровой сессии
		System.out.println("Category: " + category + " | Difficulty: " + diff);

		// подготовка множеств для хранения угаданных и ошибочных букв
		Set<Character> correctGuesses = new HashSet<>();
		Set<Character> wrongGuesses = new HashSet<>();

		// засчита пробелов как угаданных, чтобы не было лишних подчеркиваний
		for (int i = 0; i < secret.length(); i++) {
			if (secret.charAt(i) == ' ') {
				correctGuesses.add(' ');
			}
		}

		// флаг, показывающий, что слово полностью угадано
		boolean wordGuessed = false;

		// основной цикл логики игры
		while (wrongGuesses.size() < maxAttempts) {
			boolean allGuessed = true;
			for (int i = 0; i < secretLower.length(); i++) {
				char ch = secretLower.charAt(i);
				if (ch == ' '){
					continue;
				}
				if (!correctGuesses.contains(ch)) {
					allGuessed = false;
					break;
				}
			}
			if (allGuessed){
				wordGuessed = true;
				break;
			}

			// рендер текущего состояния игры
			viz.render(secret, correctGuesses, wrongGuesses, maxAttempts, vizDiff);
			// ввод буквы от игрока
			char guess = input.nextLetter();
			// пустрая строка для fasion u know 
			System.out.println();
			// проверка, была ли уже угадана эта буква
			if (correctGuesses.contains(guess) || wrongGuesses.contains(guess)) {
				System.out.println("You already guessed " + guess);
				continue;
			}
			// проверка, есть ли буква в загаданном слове по индексу
			if (secretLower.indexOf(guess) > -1) {
				correctGuesses.add(guess);
			}
			else {
				wrongGuesses.add(guess);
			}
		}
		// финальный рендер для отображения итогового состояния игры 
		viz.render(secret, correctGuesses, wrongGuesses, maxAttempts, vizDiff);

		// вывод результата игры
		if (wordGuessed) {
			System.out.println("Congratulations! You guessed the word: " + secret);
		}
		else {
			System.out.println("Game over. The word was: " + secret);
		}
		// закрытие сканера для блокировки ввода
		input.close();
	}
}

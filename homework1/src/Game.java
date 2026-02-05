import java.util.HashSet;
import java.util.Set;

public class Game {
	private final WordDictionary dict = new WordDictionary();
	private final HangmanVisualizer viz = new HangmanVisualizer();
	private final PlayerInput input = new PlayerInput();

	public void playInteractive() {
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

		System.out.println("Category: " + category + " | Difficulty: " + diff);
		Set<Character> correctGuesses = new HashSet<>();
		Set<Character> wrongGuesses = new HashSet<>();

		for (int i = 0; i < secret.length(); i++) {
			if (secret.charAt(i) == ' ') {
				correctGuesses.add(' ');
			}
		}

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
				break;
			}

			viz.render(secret, correctGuesses, wrongGuesses, maxAttempts, vizDiff);

			char guess = input.nextLetter();

			if (correctGuesses.contains(guess) || wrongGuesses.contains(guess)) {
				System.out.println("You already guessed " + guess);
				continue;
			}

			if (secretLower.indexOf(guess) >= 0) {
				correctGuesses.add(guess);
			}
			else {
				wrongGuesses.add(guess);
			}
		}

		viz.render(secret, correctGuesses, wrongGuesses, maxAttempts, vizDiff);
		boolean wordGuessed = true;
		for (int i = 0; i < secretLower.length(); i++) {
			char ch = secretLower.charAt(i);
			if (ch == ' '){
				continue;
			}
			if (!correctGuesses.contains(ch)) {
				wordGuessed = false;
				break;
			}
		}

		if (wordGuessed) {
			System.out.println("Congratulations! You guessed the word: " + secret);
		}
		else {
			System.out.println("Game over. The word was: " + secret);
		}
		input.close();
	}
}

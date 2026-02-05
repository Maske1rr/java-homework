import java.util.*;

// словарь со всей датой для игры (слова, категории, сложности)
public class WordDictionary {
	private final Map<GameConfig.Difficulty, Map<String, List<String>>> data = new EnumMap<>(GameConfig.Difficulty.class);
	// генератор случайных чисел
	private final Random rand = new Random();

	public WordDictionary() {
		// запарка с хэшмапом с сохранением последовательности добавления элементов для каждой сложности вот как то так не знаю
		for (GameConfig.Difficulty d : GameConfig.Difficulty.values()) {
			data.put(d, new LinkedHashMap<>());
		}
		data.get(GameConfig.Difficulty.EASY).put("Fruits", Arrays.asList("apple", "pear", "grape", "lemon"));
		data.get(GameConfig.Difficulty.EASY).put("Animals", Arrays.asList("cat", "dog", "cow", "pig"));
		data.get(GameConfig.Difficulty.MEDIUM).put("Fruits", Arrays.asList("orange", "banana", "cherry"));
		data.get(GameConfig.Difficulty.MEDIUM).put("Animals", Arrays.asList("rabbit", "giraffe", "tiger"));
		data.get(GameConfig.Difficulty.HARD).put("Countries", Arrays.asList("kazakhstan", "australia", "argentina"));
		data.get(GameConfig.Difficulty.HARD).put("Technology", Arrays.asList("algorithm", "compiler", "interface"));
	}

	// выбирает случайную сложность
	public GameConfig.Difficulty getRandomDifficulty() {
		GameConfig.Difficulty[] vals = GameConfig.Difficulty.values();
		return vals[rand.nextInt(vals.length)];
	}
	// выбирает случайную категорию для данной сложности
	public String getRandomCategory(GameConfig.Difficulty diff) {
		Map<String, List<String>> map = data.get(diff);
		List<String> cats = new ArrayList<>(map.keySet());
		return cats.get(rand.nextInt(cats.size()));
	}
	// выбирает случайное слово для данной сложности и категории
	public String getRandomWord(GameConfig.Difficulty diff, String category) {
		Map<String, List<String>> map = data.get(diff);
		List<String> list = map.getOrDefault(category, Collections.emptyList());
		return list.get(rand.nextInt(list.size())).toUpperCase();
	}
}
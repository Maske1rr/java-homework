// библиотека встроенная для работы с вводом
import java.util.Scanner;

// отвечает за ввод данных от игрока
public class PlayerInput {
	// сканер для чтения строк из стандартного ввода
	private final Scanner scanner = new Scanner(System.in);

	// Читает одну букву от пользователя и возвращает её в нижнем регистре
	public char nextLetter() {
		// бесконечный цикл до тех пор, пока не будет введена корректная одна буква
		while (true) {
			System.out.print("Enter a letter: ");
			// чтение строки из ввода
			String line = scanner.nextLine();
			// удаление пробелов по краям
			line = line.trim();
			// если строка пустая - повтор попытки
			if (line.isEmpty()){
				// ругаем
				System.out.println("(ノಠ益ಠ)ノ Enter a letter");
				continue;
			}
			// проверка, если введен не один символ
			if (line.length() != 1) {
				// ругаем
				System.out.println("(ﾉꐦ ◎曲◎)ﾉ Enter exactly one letter");
				continue;
			}
			char c = line.charAt(0);
			// проверка, что символ из английского алфавита в любом регистре
			if (!((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'))) {
				// ругаем
				System.out.println("(╯°□°）╯ Enter an English letter (A-Z)");
				continue;
			}
			// возвращение готовый символ для работы символ
			return Character.toLowerCase(c);
		}
	}

	// закрытие сканера для блокировки ввода
	public void close() {
		scanner.close();
	}
}

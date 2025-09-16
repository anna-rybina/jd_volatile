package com.github.annarybina;

// Импорт классов для работы со случайными числами и потокобезопасными счетчиками
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class NicknameGenerator {
    // Создаем три потокобезопасных счетчика для слов разной длины
    private static final AtomicInteger count3 = new AtomicInteger(0); // Для слов из 3 букв
    private static final AtomicInteger count4 = new AtomicInteger(0); // Для слов из 4 букв
    private static final AtomicInteger count5 = new AtomicInteger(0); // Для слов из 5 букв

    public static void main(String[] args) throws InterruptedException {
        // Создаем генератор случайных чисел
        Random random = new Random();
        // Массив для 100 тысяч слов
        String[] texts = new String[100_000];

        // Заполняем массив случайными словами
        for (int i = 0; i < texts.length; i++) {
            // Генерируем слово из букв "abc" длиной 3, 4 или 5 символов
            texts[i] = generateText("abc", 3 + random.nextInt(3));
        }

        // Поток 1: ищет слова-палиндромы (читаются одинаково с обеих сторон)
        Thread t1 = new Thread(() -> {
            for (String text : texts) {
                // Проверяем: палиндром И НЕ все буквы одинаковые И НЕ по возрастанию
                if (isPalindrome(text) && !isSameLetter(text) && !isAscending(text)) {
                    incrementCounter(text.length()); // Увеличиваем счетчик
                }
            }
        });

        // Поток 2: ищет слова из одинаковых букв (например, "aaa")
        Thread t2 = new Thread(() -> {
            for (String text : texts) {
                if (isSameLetter(text)) {
                    incrementCounter(text.length()); // Увеличиваем счетчик
                }
            }
        });

        // Поток 3: ищет слова где буквы идут по возрастанию (например, "abc")
        Thread t3 = new Thread(() -> {
            for (String text : texts) {
                // Проверяем: по возрастанию И НЕ палиндром
                if (isAscending(text) && !isPalindrome(text)) {
                    incrementCounter(text.length()); // Увеличиваем счетчик
                }
            }
        });

        // Запускаем все три потока одновременно
        t1.start(); t2.start(); t3.start();
        // Ждем пока все потоки закончат работу
        t1.join(); t2.join(); t3.join();

        // Выводим результаты подсчета
        System.out.println("Красивых слов с длиной 3: " + count3.get() + " шт");
        System.out.println("Красивых слов с длиной 4: " + count4.get() + " шт");
        System.out.println("Красивых слов с длиной 5: " + count5.get() + " шт");
    }

    // Метод для генерации случайного слова
    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        // Собираем слово из случайных букв
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    // Метод для увеличения нужного счетчика в зависимости от длины слова
    private static void incrementCounter(int len) {
        switch (len) {
            case 3 -> count3.incrementAndGet(); // +1 для слов длины 3
            case 4 -> count4.incrementAndGet(); // +1 для слов длины 4
            case 5 -> count5.incrementAndGet(); // +1 для слов длины 5
        }
    }

    // Проверка: является ли слово палиндромом?
    private static boolean isPalindrome(String text) {
        int left = 0, right = text.length() - 1;
        // Сравниваем симметричные буквы с обоих концов
        while (left < right) {
            if (text.charAt(left++) != text.charAt(right--)) return false;
        }
        return true;
    }

    // Проверка: все ли буквы в слове одинаковые?
    private static boolean isSameLetter(String text) {
        if (text.isEmpty()) return false;
        char first = text.charAt(0);
        // Сравниваем все буквы с первой
        for (int i = 1; i < text.length(); i++) {
            if (text.charAt(i) != first) return false;
        }
        return true;
    }

    // Проверка: идут ли буквы по возрастанию? (a -> b -> c)
    private static boolean isAscending(String text) {
        // Проверяем что каждая следующая буква не меньше предыдущей
        for (int i = 0; i < text.length() - 1; i++) {
            if (text.charAt(i) > text.charAt(i + 1)) return false;
        }
        return true;
    }
}

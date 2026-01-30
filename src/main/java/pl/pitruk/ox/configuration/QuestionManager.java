package pl.pitruk.ox.configuration;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import pl.pitruk.ox.Ox;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class QuestionManager {

    private final Ox plugin;
    private File file;
    private YamlConfiguration config;
    private final List<Question> questions = new ArrayList<>();
    private final List<Question> availableQuestions = new ArrayList<>();
    private final Random random = new Random();

    public QuestionManager(Ox plugin) {
        this.plugin = plugin;
        loadQuestions();
    }

    public void loadQuestions() {
        file = new File(plugin.getDataFolder(), "questions.yml");
        if (!file.exists()) {
            plugin.saveResource("questions.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(file);

        questions.clear();
        availableQuestions.clear();

        ConfigurationSection section = config.getConfigurationSection("questions");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                String questionText = section.getString(key + ".question");
                String answerText = section.getString(key + ".answer");
                boolean answer = "YES".equalsIgnoreCase(answerText) || "TAK".equalsIgnoreCase(answerText);
                questions.add(new Question(questionText, answer));
            }
        }
        resetPool();
    }

    public void resetPool() {
        availableQuestions.clear();
        availableQuestions.addAll(questions);
    }

    public Question getRandomQuestion() {
        if (availableQuestions.isEmpty()) {
            resetPool();
            if (availableQuestions.isEmpty())
                return null;
        }
        int index = random.nextInt(availableQuestions.size());
        return availableQuestions.remove(index);
    }

    public static class Question {
        private final String text;
        private final boolean answer; // true = TAK, false = NIE

        public Question(String text, boolean answer) {
            this.text = text;
            this.answer = answer;
        }

        public String getText() {
            return text;
        }

        public boolean isAnswer() {
            return answer;
        }
    }
}

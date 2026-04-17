import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class Question {
    String question;
    String[] options;
    int answer;

    Question(String q, String[] opt, int ans) {
        question = q;
        options = opt;
        answer = ans;
    }
}

class QuizService {
    Question[] questions;
    int index = 0;
    int score = 0;

    QuizService() {
        questions = new Question[] {
            new Question("Capital of India?",
                    new String[]{"Delhi", "Mumbai", "Chennai", "Kolkata"}, 0),
            new Question("Java is a ___ language?",
                    new String[]{"Low-level", "High-level", "Machine", "Assembly"}, 1),
            new Question("2 + 5 = ?",
                    new String[]{"5", "6", "7", "8"}, 2)
        };
    }

    Question getQuestion() {
        return questions[index];
    }

    void checkAnswer(int selected) {
        if (selected == questions[index].answer) {
            score++;
        }
        index++;
    }

    boolean hasNext() {
        return index < questions.length;
    }
}

class TimerThread extends Thread {
    int time;
    JLabel label;
    boolean running = true;

    TimerThread(int time, JLabel label) {
        this.time = time;
        this.label = label;
    }

    public void run() {
        try {
            while (time >= 0 && running) {
                label.setText("Time Left: " + time);
                Thread.sleep(1000);
                time--;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    void stopTimer() {
        running = false;
    }
}

public class QuizUI extends JFrame implements ActionListener {

    QuizService service = new QuizService();

    JLabel questionLabel = new JLabel();
    JLabel timerLabel = new JLabel();

    JRadioButton[] options = new JRadioButton[4];
    ButtonGroup group = new ButtonGroup();

    JButton nextBtn = new JButton("Next");

    TimerThread timer;

    QuizUI() {
        setTitle("Quiz Application");
        setSize(400, 300);
        setLayout(new GridLayout(7, 1));

        add(timerLabel);
        add(questionLabel);

        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            group.add(options[i]);
            add(options[i]);
        }

        add(nextBtn);
        nextBtn.addActionListener(this);

        loadQuestion();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    void loadQuestion() {
        if (timer != null) {
            timer.stopTimer();
        }

        if (service.hasNext()) {
            Question q = service.getQuestion();
            questionLabel.setText(q.question);

            group.clearSelection();

            for (int i = 0; i < 4; i++) {
                options[i].setText(q.options[i]);
            }

            timer = new TimerThread(10, timerLabel);
            timer.start();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Quiz Over! Your Score: " + service.score);
        }
    }

    public void actionPerformed(ActionEvent e) {
        int selected = -1;

        for (int i = 0; i < 4; i++) {
            if (options[i].isSelected()) {
                selected = i;
            }
        }

        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Please select an answer");
            return;
        }

        service.checkAnswer(selected);
        loadQuestion();
    }

    public static void main(String[] args) {
        new QuizUI();
    }
}
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ScoreUserInterface {
    public static void main(String[] args) {
        MyFrame frame = new MyFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}

class MyFrame extends JFrame implements ActionListener {
    JLabel winLabel;
    JLabel loseLabel;
    JLabel tieLabel;
    JLabel textLabel;


    JTextField winField;
    JTextField loseField;
    JTextField tieField;

    JButton getButton;
    JButton saveButton;

    JTextArea textArea;
    JScrollPane scrollPane;


    public MyFrame() {
        setTitle("Score Sheet");

        setLayout(new GridLayout(5, 2));

        winLabel = new JLabel("Wins:");
        loseLabel = new JLabel("Losses:");
        tieLabel = new JLabel("Ties:");
        textLabel = new JLabel("Data:");


        winField = new JTextField(20);
        loseField = new JTextField(20);
        tieField = new JTextField(20);

        getButton = new JButton("Get Score");
        saveButton = new JButton("Save Score");

        textArea = new JTextArea();
        scrollPane = new JScrollPane(textArea);

        getButton.addActionListener(this);
        saveButton.addActionListener(this);

        add(winLabel);
        add(winField);
        add(loseLabel);
        add(loseField);
        add(tieLabel);
        add(tieField);
        add(getButton);
        add(saveButton);
        add(textLabel);
        add(scrollPane);


        pack();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == getButton) {
            performGet();
        } else if  (e.getSource() == saveButton) {
            performSave();
        }
    }

    public void performGet() {
        HttpClient client;
        String BASE_URL = "http://localhost:8080/score";
        HttpRequest request;
        HttpResponse<String> response;

        client = HttpClient.newHttpClient();
        request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();

        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());

            parseJson(response.body());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void parseJson(String json) {
        textArea.setText(json);

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            Score myScore = objectMapper.readValue(json, Score.class);
            winField.setText("" + myScore.getWins());
            loseField.setText("" + myScore.getLosses());
            tieField.setText("" + myScore.getTies());
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

    }

    public void performSave() {
        HttpClient client;
        String BASE_URL = "http://localhost:8080/score";
        HttpRequest request;
        HttpResponse<String> response;

        int wins = Integer.parseInt(winField.getText());
        int losses = Integer.parseInt(loseField.getText());
        int ties = Integer.parseInt(tieField.getText());

        Score myScore = new Score(wins, losses, ties);

        ObjectMapper objectMapper = new ObjectMapper();


        try {
            String jsonString = objectMapper.writeValueAsString(myScore);


            client = HttpClient.newHttpClient();
            request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonString))
                    .build();

            client.send(request, HttpResponse.BodyHandlers.ofString());

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        winField.setText("");
        loseField.setText("");
        tieField.setText("");
        textArea.setText("");
    }


}

class Score {

    int wins;
    int ties;
    int losses;


    public Score() {
    }

    public Score(int wins, int ties, int losses) {
        super();
        this.wins = wins;
        this.ties = ties;
        this.losses = losses;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getTies() {
        return ties;
    }

    public void setTies(int ties) {
        this.ties = ties;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }
}
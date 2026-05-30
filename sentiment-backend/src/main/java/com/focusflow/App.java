package com.focusflow;

import io.javalin.Javalin;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.util.CoreMap;
import java.util.Properties;

public class App {
    public static void main(String[] args) {
        // Initialize the CoreNLP Model Properties
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize, ssplit, parse, sentiment");
        StanfordCoreNLP pipeline = new StanfordCoreNLP(props);

        System.out.println("🚀 Real AI Sentiment Server initialized!");

        // Fire up web service on local port 7070
        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> it.anyHost());
            });
        }).start(7070);

        // Receive data pipeline channel
        app.post("/analyze", ctx -> {
            String text = ctx.body();

            if (text == null || text.trim().isEmpty()) {
                ctx.result("Neutral");
                return;
            }

            Annotation annotation = pipeline.process(text);
            String primarySentiment = "Neutral";
            int longestLength = 0;

            // Deep text parsing via the Neural Network Layer
            for (CoreMap sentence : annotation.get(CoreAnnotations.SentencesAnnotation.class)) {
                String sentiment = sentence.get(SentimentCoreAnnotations.SentimentClass.class);
                int length = sentence.toString().length();

                if (length > longestLength) {
                    longestLength = length;
                    primarySentiment = sentiment;
                }
            }

            System.out.println("AI Computed Result for Input: -> " + primarySentiment);
            ctx.result(primarySentiment);
        });
    }
}

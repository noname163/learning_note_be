package com.learningnote.service;

import org.springframework.stereotype.Service;

@Service
public class QuestionTemplateService {
    private static final String CSV_HEADER = "questionType,choiceMode,difficulty,questionText,options,correctAnswers,explanation,sampleAnswer,gradingCriteria,keyPoints,commonMistakes,relatedTopics,interviewTips,frontText,backText,hint,tags";

    public String csvTemplate() {
        return CSV_HEADER + "\n"
                + "MULTIPLE_CHOICE,SINGLE,EASY,\"HashMap uses what to choose a bucket?\",\"equals()|hashCode()|toString()|compareTo()\",\"hashCode()\",\"HashMap uses hashCode first, then equals for collisions.\",,,,,\"hashCode()|collision\",,,,\"Think about put/get key lookup.\",\"java|hashmap\"\n"
                + "MULTIPLE_CHOICE,MULTIPLE,MEDIUM,\"Which statements about HashMap lookup are correct?\",\"hashCode identifies a bucket|equals confirms equality|equals always runs first|same hash guarantees equality\",\"hashCode identifies a bucket|equals confirms equality\",\"HashMap narrows by hash and confirms by equals.\",,,,,,,,,\"java|hashmap\"\n"
                + "ESSAY,,MEDIUM,\"Explain the difference between race condition and data race.\",,,\"\",\"A race condition is a logic issue caused by timing. A data race is concurrent access to shared data with at least one write and no synchronization.\",\"Race condition is broader|Data race is about shared memory|Includes an example\",\"Race condition is broader|Data race is about shared memory|Includes an example\",\"Treating both terms as identical\",\"thread safety|synchronization\",\"Give one concrete concurrent example\",,,\"One is broader; one is more specific.\",\"java|thread\"\n"
                + "FLASHCARD,,EASY,,,,,,,,,,\"capacity|threshold\",\"Mention default 0.75 in interviews\",\"What is HashMap load factor?\",\"Load factor is the threshold that decides when HashMap resizes. The default is 0.75.\",\"Related to capacity and threshold.\",\"java|hashmap\"\n";
    }

    public String jsonTemplate() {
        return """
                {
                  "questions": [
                    {
                      "questionType": "MULTIPLE_CHOICE",
                      "choiceMode": "SINGLE",
                      "difficulty": "EASY",
                      "questionText": "HashMap uses what to choose a bucket?",
                      "options": ["equals()", "hashCode()", "toString()", "compareTo()"],
                      "correctAnswers": ["hashCode()"],
                      "explanation": "HashMap uses hashCode first, then equals for collisions.",
                      "hint": "Think about put/get key lookup.",
                      "tags": ["java", "hashmap"]
                    },
                    {
                      "questionType": "MULTIPLE_CHOICE",
                      "choiceMode": "MULTIPLE",
                      "difficulty": "MEDIUM",
                      "questionText": "Which statements about HashMap lookup are correct?",
                      "options": ["hashCode identifies a bucket", "equals confirms equality", "equals always runs first", "same hash guarantees equality"],
                      "correctAnswers": ["hashCode identifies a bucket", "equals confirms equality"],
                      "explanation": "HashMap narrows by hash and confirms by equals.",
                      "tags": ["java", "hashmap"]
                    },
                    {
                      "questionType": "ESSAY",
                      "difficulty": "MEDIUM",
                      "questionText": "Explain the difference between race condition and data race.",
                      "sampleAnswer": "A race condition is a logic issue caused by timing. A data race is concurrent access to shared data with at least one write and no synchronization.",
                      "gradingCriteria": ["Race condition is broader", "Data race is about shared memory", "Includes an example"],
                      "keyPoints": ["Race condition is broader", "Data race is about shared memory", "Includes an example"],
                      "commonMistakes": ["Treating race condition and data race as identical"],
                      "relatedTopics": ["thread safety", "synchronization"],
                      "interviewTips": ["Give one concrete concurrent example"],
                      "hint": "One is broader; one is more specific.",
                      "tags": ["java", "thread"]
                    },
                    {
                      "questionType": "FLASHCARD",
                      "difficulty": "EASY",
                      "frontText": "What is HashMap load factor?",
                      "backText": "Load factor is the threshold that decides when HashMap resizes. The default is 0.75.",
                      "hint": "Related to capacity and threshold.",
                      "tags": ["java", "hashmap"]
                    }
                  ]
                }
                """;
    }
}

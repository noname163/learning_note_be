package com.learningnote.service;

import org.springframework.stereotype.Service;

@Service
public class QuestionTemplateService {
    private static final String CSV_HEADER = "questionType,difficulty,questionText,options,correctAnswer,explanation,sampleAnswer,gradingCriteria,frontText,backText,hint,tags";

    public String csvTemplate() {
        return CSV_HEADER + "\n"
                + "MULTIPLE_CHOICE,EASY,\"HashMap uses what to choose a bucket?\",\"equals()|hashCode()|toString()|compareTo()\",\"hashCode()\",\"HashMap uses hashCode first, then equals for collisions.\",,,,,\"Think about put/get key lookup.\",\"java|hashmap\"\n"
                + "ESSAY,MEDIUM,\"Explain the difference between race condition and data race.\",,,\"\",\"A race condition is a logic issue caused by timing. A data race is concurrent access to shared data with at least one write and no synchronization.\",\"Race condition is broader|Data race is about shared memory|Includes an example\",,,\"One is broader; one is more specific.\",\"java|thread\"\n"
                + "FLASHCARD,EASY,,,,,,,\"What is HashMap load factor?\",\"Load factor is the threshold that decides when HashMap resizes. The default is 0.75.\",\"Related to capacity and threshold.\",\"java|hashmap\"\n";
    }

    public String jsonTemplate() {
        return """
                {
                  "questions": [
                    {
                      "questionType": "MULTIPLE_CHOICE",
                      "difficulty": "EASY",
                      "questionText": "HashMap uses what to choose a bucket?",
                      "options": ["equals()", "hashCode()", "toString()", "compareTo()"],
                      "correctAnswer": "hashCode()",
                      "explanation": "HashMap uses hashCode first, then equals for collisions.",
                      "hint": "Think about put/get key lookup.",
                      "tags": ["java", "hashmap"]
                    },
                    {
                      "questionType": "ESSAY",
                      "difficulty": "MEDIUM",
                      "questionText": "Explain the difference between race condition and data race.",
                      "sampleAnswer": "A race condition is a logic issue caused by timing. A data race is concurrent access to shared data with at least one write and no synchronization.",
                      "gradingCriteria": ["Race condition is broader", "Data race is about shared memory", "Includes an example"],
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

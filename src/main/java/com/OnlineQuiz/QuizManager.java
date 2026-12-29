package com.OnlineQuiz;

import java.io.*;
import java.util.HashMap;
import com.google.gson.Gson;

public class QuizManager {
    int NoQuizzes = 0;
    HashMap<Integer, HashMap<String, HashMap<String, String[]>>> Quizzes = new HashMap<>(); //Declare static master HashMap
    public int NewQuiz (String QuizName) {
        int nextQuizNo = this.NoQuizzes + 1; //Get The Number of the next Quiz to create
        HashMap<String,String[]> metaMap = new HashMap<>(); //Create the inside of the meta HashMap
        metaMap.put("QuizName", new String[]{QuizName}); //Put values inside the meta HashMap
        HashMap<String, HashMap<String, String[]>> thisQuizMap = new HashMap<>(); //Create the HashMap for each Quiz
        thisQuizMap.put("meta", metaMap); //Place the meta HashMap inside of the HashMap for each quiz
        this.Quizzes.put(nextQuizNo, thisQuizMap); //Place the HashMap for this quiz inside the static master HashMap
        return nextQuizNo; //Give the number that represents that quiz back to the caller of the method
    }
    public void addQuestion (int QuizNo, String Question, String[] Answers, String[] Correct) { //By passing Correct as an Array allows for multiple correct answers
        Integer currentQuestions = this.Quizzes.get(QuizNo).size(); //Get the current number of questions in the quiz (Using Integer as if the quizNo does not exist, it will return null)
        String thisQuestion = Integer.toString(currentQuestions); //Do Not need to increment it as it counts the metadata as a question
        HashMap<String, String[]> questionMap = new HashMap<>(); //Create the HashMap for the new question
        String[] questionArray = {Question}; //have to convert the Question to an array of 1 element as HashMap takes an array
        questionMap.put("Question", questionArray);
        questionMap.put("Answers", Answers);
        questionMap.put("Correct", Correct);
        this.Quizzes.get(QuizNo).put(thisQuestion, questionMap); //Add the question HashMap to the HashMap for the quiz (stored in the master HashMap)
    }
    public HashMap<Integer, HashMap<String, HashMap<String, String[]>>> fetchAllData () {
        return this.Quizzes;
    }
    public void addQuestions (int QuizNo, String[] Questions, String[][] Answers, String[][] Correct) {
        for (int i=0; i < Questions.length; i++) {
            Integer currentQuestions = this.Quizzes.get(QuizNo).size();
            String thisQuestion = Integer.toString(currentQuestions);
            HashMap<String, String[]> questionMap = new HashMap<>();
            String[] questionArray = {Questions[i]};
            questionMap.put("Question", questionArray);
            questionMap.put("Answers", Answers[i]);
            questionMap.put("Correct", Correct[i]);
            this.Quizzes.get(QuizNo).put(thisQuestion, questionMap);
        }
    }
    public String fetchQuizJson() {
        Gson gson = new Gson();
        String json = gson.toJson(this.Quizzes);
        return json;
    }
    public void dumpQuizJson(String fileName) throws IOException {
        Gson gson = new Gson();
        File gsonFile = new File(fileName);
        String json = gson.toJson(this.Quizzes);
        FileWriter fw = new FileWriter(gsonFile, true);
        fw.write(json);
    }
    // Next implement an addQuestions method that takes an Array for the "Question" argument and nested arrays for the "Answers" and "Correct" arguments
}
/*
 * Master:{
 * 	1:{
 * 		"meta":{
 * 			"QuizName":["My Quiz"],
 * 			"NoQs":["2"],
 * 			"QuizType":["Quiz"],
 * 		},
 * 		"1":{
 * 			"Question":["What is my favourite colour?"],
 * 			"Answers":["Blue","Red","Yellow","Green","Indigo"],
 * 			"Correct":["Blue"],
 * 		},
 * 		"2":{
 * 			"Question":["What is my favourite bus route?"],
 * 			"Answers":["60","75","468","466","50","109","250","450","130","289"],
 * 			"Correct":["60"],
 * 		},
 * 	},
 * 	2:{
 * 		"meta":{
 * 			"QuizName":"My Other Quiz",
 * 			"NoQs":"2",
 * 			"QuizType":"Quiz",
 * 		},
 * 		"1":{
 * 			"Question":["What is least my favourite colour?"],
 * 			"Answers":["Blue","Red","Yellow","Green","Indigo"],
 * 			"Correct":["Indigo"],
 * 		},
 * 		"2":{
 * 			"Question":["What is my least favourite bus route?"],
 * 			"Answers":["60","75","468","466","50","109","250","450","130","289"],
 * 			"Correct":["109"],
 * 		},
 * 	},
 * }
 * */

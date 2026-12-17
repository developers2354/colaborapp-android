package com.coppel.rhconecta.dev.domain.poll.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;

import java.util.List;
import java.util.Objects;

/**
 *
 *
 */
public class Question {

    /* */
    private int id;
    /* */
    private int pollId;
    /* */
    private String question;
    /* */
    private List<Answer> answers;
    /* */
    private Answer selectedAnswer;

    /**
     *
     *
     */
    public Question(int id, int pollId, String question, List<Answer> answers) {
        this.id = id;
        this.pollId = pollId;
        this.question = question;
        this.answers = answers;
    }

    /**
     *
     *
     */
    public int getId() {
        return id;
    }

    /**
     *
     *
     */
    public int getPollId() {
        return pollId;
    }

    /**
     *
     *
     */
    public String getQuestion() {
        return question;
    }

    /**
     *
     *
     */
    public List<Answer> getAnswers() {
        return answers;
    }

    /**
     *
     *
     */
    public Answer getSelectedAnswer() {
        return selectedAnswer;
    }

    /**
     *
     *
     */
    public void setSelectedAnswer(Answer selectedAnswer) {
        this.selectedAnswer = selectedAnswer;
    }

    /**
     *
     *
     */
    @NonNull
    @Override
    public String toString() {
        return new Gson().toJson(this);
    }

    /**
     *
     *
     */
    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;

        if (obj instanceof Question other) {
            return this.id == other.id;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     *
     *
     */
    public static class Answer {

        /* */
        private int value;
        /* */
        private String content;

        /**
         *
         *
         */
        public Answer(int value, String content) {
            this.value = value;
            this.content = content;
        }

        /**
         *
         *
         */
        public int getValue() {
            return value;
        }

        /**
         *
         *
         */
        public String getContent() {
            return content;
        }

        /**
         *
         *
         */
        @Override
        public boolean equals(@Nullable Object obj) {
            if (this == obj) return true;

            if (obj instanceof Question.Answer other) {
                return Objects.equals(this.content, other.content);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hash(content);
        }

        /**
         *
         *
         */
        @NonNull
        @Override
        public String toString() {
            return new Gson().toJson(this);
        }
    }

}

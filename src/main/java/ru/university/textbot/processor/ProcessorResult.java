package ru.university.textbot.processor;

public class ProcessorResult {
    private final boolean success;
    private final String abbreviation;
    private final String errorMessage;

    private ProcessorResult(boolean success, String abbreviation, String errorMessage) {
        this.success = success;
        this.abbreviation = abbreviation;
        this.errorMessage = errorMessage;
    }

    public static ProcessorResult success(String abbreviation) {
        return new ProcessorResult(true, abbreviation, null);
    }

    public static ProcessorResult error(String errorMessage) {
        return new ProcessorResult(false, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
package model;

public enum ContentType {
    TEXT_PLAIN("text/plain"),
    OCTET_STREAM("application/octet-stream");

    private final String value;

    ContentType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}

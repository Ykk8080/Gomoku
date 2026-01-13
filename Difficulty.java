public enum Difficulty {
    EASY("简单"),
    NORMAL("一般"),
    HARD("困难");

    private String displayName;

    Difficulty(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

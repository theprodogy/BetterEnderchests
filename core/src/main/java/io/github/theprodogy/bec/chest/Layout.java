package io.github.theprodogy.bec.chest;

public record Layout(int rows, int pages, boolean nav) {

    public int size() {
        return nav ? Math.min(rows + 1, 6) * 9 : rows * 9;
    }

    public int storage() {
        return nav ? size() - 9 : size();
    }
}

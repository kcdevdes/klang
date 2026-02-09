package klang.parse;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public record SourceFile(Path path, String text, List<Integer> lineStarts) {
    public static SourceFile from(Path path, String text) {
        List<Integer> starts = new ArrayList<>();
        starts.add(0);
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                starts.add(i + 1);
            }
        }
        return new SourceFile(path, text, List.copyOf(starts));
    }

    public String lineText(int line) {
        if (line < 1 || line > lineStarts.size()) {
            return "";
        }
        int start = lineStarts.get(line - 1);
        int end = text.length();
        for (int i = start; i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                end = i;
                break;
            }
        }
        return text.substring(start, end);
    }
}

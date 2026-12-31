package com.example.widget;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure layout maths for the Lock Screen verse (all values in dp). No Android imports, so it can be
 * tested on a plain JVM. The verse and reference form one block, centred in the widget: verse lines
 * are left aligned inside it and the reference is right aligned to the same block.
 */
public final class VerseFit {
    public static final float PAD_H = 8f, PAD_V = 5f, GAP = 1f;
    static final float MAX_BODY = 9f, MIN_BODY = 3f, STEP = 0.25f;
    static final float MIN_REF = 6f, MAX_REF = 9f;
    /** Inter's line box and ascent as multiples of the text size. */
    static final float LINE = 1.22f, ASCENT = 0.97f;

    public interface Measurer { float width(String s, float size); }

    public static final class Result {
        public final List<String> lines = new ArrayList<>();
        public float bodySize, refSize, x, blockWidth, top, blockHeight, refX, refBaseline;
        public boolean truncated;
        public float baseline(int i) { return top + i * bodySize * LINE + bodySize * ASCENT; }
    }

    public static Result fit(String verse, String ref, float width, float height, Measurer m) {
        float maxW = width - 2 * PAD_H, maxH = height - 2 * PAD_V;
        Result r = new Result();
        List<String> lines = null;
        float size = MAX_BODY, refSize = MIN_REF;
        for (; ; size -= STEP) {
            refSize = Math.max(MIN_REF, Math.min(MAX_REF, size * 1.2f));
            float refW = m.width(ref, refSize);
            if (refW > maxW) refSize *= maxW / refW;
            lines = wrap(verse, size, maxW, m);
            float h = lines.size() * size * LINE + GAP + refSize * LINE;
            if (h <= maxH || size - STEP < MIN_BODY) break;
        }
        int room = Math.max(1, (int) ((maxH - GAP - refSize * LINE) / (size * LINE)));
        if (lines.size() > room) {
            lines = new ArrayList<>(lines.subList(0, room));
            String last = lines.get(room - 1);
            while (last.length() > 0 && m.width(last + "\u2026", size) > maxW) {
                last = last.substring(0, last.length() - 1);
            }
            lines.set(room - 1, last + "\u2026");
            r.truncated = true;
        }
        r.lines.addAll(lines);
        r.bodySize = size;
        r.refSize = refSize;
        float refW = m.width(ref, refSize);
        r.blockWidth = refW;
        for (String line : lines) r.blockWidth = Math.max(r.blockWidth, m.width(line, size));
        r.blockHeight = lines.size() * size * LINE + GAP + refSize * LINE;
        r.x = (width - r.blockWidth) / 2f;
        r.top = (height - r.blockHeight) / 2f;
        r.refX = r.x + r.blockWidth - refW;
        r.refBaseline = r.top + lines.size() * size * LINE + GAP + refSize * ASCENT;
        return r;
    }

    /** Greedy (ragged right) wrapping that may also break after an em dash. */
    static List<String> wrap(String text, float size, float maxW, Measurer m) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : text.trim().split("\\s+")) {
            boolean first = true;
            for (String part : word.split("(?<=\u2014)")) {
                String joined = line.isEmpty() ? part : line + (first ? " " : "") + part;
                first = false;
                if (m.width(joined, size) <= maxW) {
                    line = joined;
                    continue;
                }
                if (!line.isEmpty()) out.add(line);
                line = part;
                // A single token wider than the box (e.g. text without spaces): split it.
                while (line.length() > 1 && m.width(line, size) > maxW) {
                    int cut = line.length() - 1;
                    while (cut > 1 && m.width(line.substring(0, cut), size) > maxW) cut--;
                    out.add(line.substring(0, cut));
                    line = line.substring(cut);
                }
            }
        }
        if (!line.isEmpty()) out.add(line);
        return out;
    }
}

package gym.web;

/** A tiny JSON writer (we build the text ourselves, no library needed). */
public class Json {

    private final StringBuilder sb = new StringBuilder();
    private boolean needComma = false;

    public Json beginObject() { comma(); sb.append('{'); needComma = false; return this; }
    public Json endObject() { sb.append('}'); needComma = true; return this; }
    public Json beginArray() { comma(); sb.append('['); needComma = false; return this; }
    public Json endArray() { sb.append(']'); needComma = true; return this; }

    public Json key(String k) { comma(); sb.append(quote(k)).append(':'); needComma = false; return this; }

    public Json value(String v) { comma(); sb.append(v == null ? "null" : quote(v)); needComma = true; return this; }
    public Json value(int v) { comma(); sb.append(v); needComma = true; return this; }
    public Json value(double v) { comma(); sb.append(String.format(java.util.Locale.ROOT, "%.3f", v)); needComma = true; return this; }
    public Json value(boolean v) { comma(); sb.append(v); needComma = true; return this; }
    public Json nullValue() { comma(); sb.append("null"); needComma = true; return this; }

    public Json field(String k, String v) { return key(k).value(v); }
    public Json field(String k, int v) { return key(k).value(v); }
    public Json field(String k, boolean v) { return key(k).value(v); }

    private void comma() { if (needComma) sb.append(','); }

    public static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20 || c == '<' || c == '>') out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        return out.append('"').toString();
    }

    @Override public String toString() { return sb.toString(); }
}

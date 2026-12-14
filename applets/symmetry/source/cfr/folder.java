/*
 * Decompiled with CFR 0.152.
 */
class folder {
    String name;
    int start;
    int end;
    int yr;
    int mon;

    public folder(String s, int st, int en, int y, int m) {
        this.name = s;
        this.start = st;
        this.end = en;
        this.yr = y;
        this.mon = m;
    }

    public void print() {
        System.out.println(String.valueOf(this.start) + "/" + this.end + " -> " + this.name);
    }
}


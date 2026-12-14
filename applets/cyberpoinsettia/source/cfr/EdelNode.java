/*
 * Decompiled with CFR 0.152.
 */
class EdelNode {
    int n;
    boolean inusep = false;
    int x;
    int y;
    char c = (char)103;
    int[] nodes = new int[5];
    float[] vext = new float[3];

    public EdelNode() {
        this.vext[0] = (float)(Math.random() * Math.PI);
        this.vext[1] = (float)(Math.random() * Math.PI);
        this.vext[2] = (float)(Math.random() * Math.PI);
    }

    public void addconn(int j) {
        this.nodes[this.n++] = j;
    }

    String tostr() {
        String s = "" + this.x + "/" + this.y + ":" + this.c + ":" + this.n + "@";
        int i = 0;
        while (i < this.n) {
            s = s + "" + this.nodes[i] + ",";
            ++i;
        }
        return s;
    }
}

/*
 * Decompiled with CFR 0.152.
 */
class Asagao {
    public int x;
    public int y;
    public int rad;
    public int color;
    public float rot;
    public long birth;
    public boolean donep = false;

    public Asagao(int a, int b, int c, int d, float e) {
        this.x = a;
        this.y = b;
        this.rad = c;
        this.color = d;
        this.birth = System.currentTimeMillis();
        this.rot = e;
    }
}

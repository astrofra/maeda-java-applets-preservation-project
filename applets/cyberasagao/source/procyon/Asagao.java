// 
// Decompiled by Procyon v0.6.0
// 

class Asagao
{
    public int x;
    public int y;
    public int rad;
    public int color;
    public float rot;
    public long birth;
    public boolean donep;
    
    public Asagao(final int a, final int b, final int c, final int d, final float e) {
        this.donep = false;
        this.x = a;
        this.y = b;
        this.rad = c;
        this.color = d;
        this.birth = System.currentTimeMillis();
        this.rot = e;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

class EdelNode
{
    int n;
    boolean inusep;
    int x;
    int y;
    char c;
    int[] nodes;
    float[] vext;
    
    public EdelNode() {
        this.inusep = false;
        this.c = 'g';
        this.nodes = new int[5];
        (this.vext = new float[3])[0] = (float)(Math.random() * 3.141592653589793);
        this.vext[1] = (float)(Math.random() * 3.141592653589793);
        this.vext[2] = (float)(Math.random() * 3.141592653589793);
    }
    
    public void addconn(final int j) {
        this.nodes[this.n++] = j;
    }
    
    String tostr() {
        String s = "" + this.x + "/" + this.y + ":" + this.c + ":" + this.n + "@";
        for (int i = 0; i < this.n; ++i) {
            s = s + "" + this.nodes[i] + ",";
        }
        return s;
    }
}

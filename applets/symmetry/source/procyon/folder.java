// 
// Decompiled by Procyon v0.6.0
// 

class folder
{
    String name;
    int start;
    int end;
    int yr;
    int mon;
    
    public folder(final String s, final int st, final int en, final int y, final int m) {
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

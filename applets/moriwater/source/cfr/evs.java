/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;

public class evs
extends clockable {
    boolean visp;
    public shtl a;
    public shtl b;
    public shtl2 c;
    qu p = new qu();
    int cq = 0;

    public evs() {
        this.a = new shtl(0, 15000, 0);
        this.b = new shtl(0, 15000, 0);
        this.c = new shtl2(0, 15000, 0, 0);
        this.a.ac();
        this.b.ac();
        this.c.ac();
    }

    public void clock(long t, GsOT ot) {
        Graphics g = ot.g;
        if (ot.mb) {
            this.b.goval(ot.mx);
            this.a.goval(ot.my);
            this.c.goval(ot.mx, ot.my);
            this.p.push(ot.mx);
        }
        if (this.p.availp(t)) {
            this.cq = this.p.pop();
        }
        g.setColor(Color.green);
        g.drawLine(this.cq, 0, this.cq, 800);
        g.setColor(Color.white);
        g.drawLine(0, this.a.evalue, 400, this.a.evalue);
        g.drawLine(this.b.evalue, 0, this.b.evalue, 400);
        g.setColor(Color.red);
        g.drawLine(0, this.c.evalue2, 100, this.c.evalue2);
        g.drawLine(this.c.evalue, 0, this.c.evalue, 100);
        g.setColor(Color.orange);
    }
}


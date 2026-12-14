import java.awt.Container;
import java.awt.CardLayout;
import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class TitleCard extends Panel
{
    GraphicsCards crds;
    public Ctm ctm;
    Orchid ff;
    public float[] xs;
    public float[] ys;
    public float[] sc;
    public float[] sh;
    Random ran;
    
    public void jtmsign(final Graphics gr) {
        gr.setColor(Color.white);
        this.ctm.push();
        this.ctm.translate(1122.0f, 325.0f);
        this.ctm.moveto(8.0f, 264.0f);
        this.ctm.curveto(12.0f, 262.0f, 15.0f, 260.0f, 19.0f, 259.0f);
        this.ctm.curveto(20.0f, 258.0f, 22.0f, 257.0f, 24.0f, 256.0f);
        this.ctm.curveto(17.0f, 252.0f, 9.0f, 251.0f, 2.0f, 250.0f);
        this.ctm.curveto(1.0f, 249.0f, 0.0f, 249.0f, 0.0f, 248.0f);
        this.ctm.curveto(0.0f, 247.0f, 0.0f, 244.0f, 2.0f, 245.0f);
        this.ctm.curveto(10.0f, 245.0f, 19.0f, 247.0f, 26.0f, 251.0f);
        this.ctm.curveto(28.0f, 253.0f, 29.0f, 255.0f, 28.0f, 257.0f);
        this.ctm.curveto(27.0f, 260.0f, 24.0f, 262.0f, 22.0f, 263.0f);
        this.ctm.curveto(17.0f, 265.0f, 13.0f, 267.0f, 10.0f, 269.0f);
        this.ctm.curveto(15.0f, 274.0f, 23.0f, 275.0f, 25.0f, 281.0f);
        this.ctm.curveto(27.0f, 284.0f, 24.0f, 287.0f, 21.0f, 289.0f);
        this.ctm.curveto(19.0f, 290.0f, 15.0f, 290.0f, 13.0f, 292.0f);
        this.ctm.curveto(17.0f, 296.0f, 24.0f, 296.0f, 26.0f, 301.0f);
        this.ctm.curveto(27.0f, 304.0f, 27.0f, 306.0f, 26.0f, 308.0f);
        this.ctm.curveto(24.0f, 310.0f, 21.0f, 310.0f, 21.0f, 312.0f);
        this.ctm.curveto(21.0f, 315.0f, 24.0f, 317.0f, 25.0f, 319.0f);
        this.ctm.curveto(26.0f, 324.0f, 29.0f, 329.0f, 26.0f, 333.0f);
        this.ctm.curveto(26.0f, 334.0f, 24.0f, 334.0f, 23.0f, 334.0f);
        this.ctm.curveto(21.0f, 332.0f, 24.0f, 330.0f, 23.0f, 328.0f);
        this.ctm.curveto(22.0f, 325.0f, 19.0f, 327.0f, 17.0f, 327.0f);
        this.ctm.curveto(15.0f, 327.0f, 16.0f, 331.0f, 14.0f, 332.0f);
        this.ctm.curveto(13.0f, 332.0f, 11.0f, 332.0f, 11.0f, 331.0f);
        this.ctm.curveto(11.0f, 331.0f, 11.0f, 331.0f, 11.0f, 332.0f);
        this.ctm.curveto(13.0f, 335.0f, 14.0f, 339.0f, 15.0f, 341.0f);
        this.ctm.curveto(17.0f, 344.0f, 23.0f, 343.0f, 24.0f, 347.0f);
        this.ctm.curveto(25.0f, 353.0f, 20.0f, 359.0f, 15.0f, 362.0f);
        this.ctm.curveto(19.0f, 365.0f, 24.0f, 366.0f, 25.0f, 371.0f);
        this.ctm.curveto(26.0f, 374.0f, 26.0f, 376.0f, 24.0f, 379.0f);
        this.ctm.curveto(22.0f, 382.0f, 19.0f, 384.0f, 15.0f, 386.0f);
        this.ctm.curveto(17.0f, 393.0f, 16.0f, 399.0f, 16.0f, 405.0f);
        this.ctm.curveto(11.0f, 400.0f, 14.0f, 394.0f, 11.0f, 388.0f);
        this.ctm.curveto(7.0f, 389.0f, 1.0f, 390.0f, 0.0f, 384.0f);
        this.ctm.curveto(0.0f, 383.0f, 1.0f, 382.0f, 2.0f, 383.0f);
        this.ctm.curveto(5.0f, 384.0f, 9.0f, 385.0f, 10.0f, 382.0f);
        this.ctm.curveto(11.0f, 380.0f, 9.0f, 377.0f, 7.0f, 375.0f);
        this.ctm.curveto(7.0f, 373.0f, 9.0f, 370.0f, 11.0f, 371.0f);
        this.ctm.curveto(12.0f, 372.0f, 13.0f, 374.0f, 13.0f, 375.0f);
        this.ctm.curveto(15.0f, 377.0f, 13.0f, 380.0f, 15.0f, 380.0f);
        this.ctm.curveto(18.0f, 380.0f, 23.0f, 377.0f, 21.0f, 373.0f);
        this.ctm.curveto(19.0f, 368.0f, 11.0f, 366.0f, 6.0f, 364.0f);
        this.ctm.curveto(5.0f, 364.0f, 3.0f, 362.0f, 3.0f, 360.0f);
        this.ctm.curveto(3.0f, 358.0f, 5.0f, 355.0f, 7.0f, 357.0f);
        this.ctm.curveto(7.0f, 357.0f, 9.0f, 359.0f, 9.0f, 359.0f);
        this.ctm.curveto(14.0f, 359.0f, 19.0f, 353.0f, 20.0f, 349.0f);
        this.ctm.curveto(16.0f, 347.0f, 12.0f, 347.0f, 8.0f, 349.0f);
        this.ctm.curveto(6.0f, 349.0f, 4.0f, 349.0f, 3.0f, 349.0f);
        this.ctm.curveto(2.0f, 348.0f, 2.0f, 346.0f, 3.0f, 345.0f);
        this.ctm.curveto(5.0f, 342.0f, 10.0f, 344.0f, 10.0f, 341.0f);
        this.ctm.curveto(11.0f, 336.0f, 4.0f, 333.0f, 6.0f, 328.0f);
        this.ctm.curveto(6.0f, 326.0f, 7.0f, 325.0f, 7.0f, 323.0f);
        this.ctm.curveto(7.0f, 321.0f, 9.0f, 321.0f, 10.0f, 320.0f);
        this.ctm.curveto(11.0f, 320.0f, 12.0f, 321.0f, 13.0f, 322.0f);
        this.ctm.curveto(16.0f, 322.0f, 21.0f, 323.0f, 21.0f, 320.0f);
        this.ctm.curveto(20.0f, 318.0f, 17.0f, 315.0f, 15.0f, 314.0f);
        this.ctm.curveto(12.0f, 314.0f, 8.0f, 317.0f, 6.0f, 315.0f);
        this.ctm.curveto(5.0f, 314.0f, 5.0f, 312.0f, 6.0f, 311.0f);
        this.ctm.curveto(7.0f, 310.0f, 9.0f, 311.0f, 11.0f, 311.0f);
        this.ctm.curveto(11.0f, 310.0f, 13.0f, 310.0f, 12.0f, 309.0f);
        this.ctm.curveto(11.0f, 307.0f, 9.0f, 304.0f, 9.0f, 301.0f);
        this.ctm.curveto(10.0f, 300.0f, 13.0f, 300.0f, 14.0f, 301.0f);
        this.ctm.curveto(15.0f, 303.0f, 15.0f, 306.0f, 17.0f, 307.0f);
        this.ctm.curveto(19.0f, 308.0f, 21.0f, 306.0f, 23.0f, 304.0f);
        this.ctm.curveto(18.0f, 299.0f, 10.0f, 300.0f, 7.0f, 294.0f);
        this.ctm.curveto(6.0f, 293.0f, 6.0f, 291.0f, 7.0f, 290.0f);
        this.ctm.curveto(11.0f, 286.0f, 17.0f, 286.0f, 21.0f, 283.0f);
        this.ctm.curveto(17.0f, 278.0f, 9.0f, 278.0f, 6.0f, 272.0f);
        this.ctm.curveto(4.0f, 270.0f, 5.0f, 266.0f, 8.0f, 264.0f);
        this.ctm.fill(gr);
        this.ctm.pop();
    }
    
    public void shiseidologo(final Graphics gr) {
        gr.setColor(Color.white);
        this.ctm.push();
        this.ctm.translate(0.0f, 130.0f);
        this.ctm.moveto(5.0f, 21.0f);
        this.ctm.curveto(5.0f, 21.0f, 21.0f, 43.0f, 50.0f, 42.0f);
        this.ctm.curveto(82.0f, 42.0f, 99.0f, 9.0f, 109.0f, -31.0f);
        this.ctm.curveto(115.0f, -55.0f, 129.0f, -97.0f, 176.0f, -108.0f);
        this.ctm.curveto(203.0f, -113.0f, 224.0f, -100.0f, 224.0f, -100.0f);
        this.ctm.lineto(220.0f, -94.0f);
        this.ctm.curveto(220.0f, -94.0f, 209.0f, -101.0f, 191.0f, -101.0f);
        this.ctm.curveto(177.0f, -101.0f, 163.0f, -94.0f, 153.0f, -80.0f);
        this.ctm.curveto(143.0f, -65.0f, 136.0f, -46.0f, 131.0f, -25.0f);
        this.ctm.curveto(123.0f, 7.0f, 109.0f, 30.0f, 88.0f, 42.0f);
        this.ctm.curveto(67.0f, 53.0f, 49.0f, 53.0f, 30.0f, 47.0f);
        this.ctm.curveto(11.0f, 41.0f, 0.0f, 27.0f, 0.0f, 27.0f);
        this.ctm.lineto(5.0f, 21.0f);
        this.ctm.fill(gr);
        this.ctm.moveto(380.0f, 30.0f);
        this.ctm.curveto(380.0f, 30.0f, 390.0f, 38.0f, 405.0f, 38.0f);
        this.ctm.curveto(419.0f, 37.0f, 425.0f, 31.0f, 429.0f, 24.0f);
        this.ctm.curveto(433.0f, 17.0f, 444.0f, -10.0f, 449.0f, -25.0f);
        this.ctm.curveto(456.0f, -44.0f, 467.0f, -65.0f, 479.0f, -75.0f);
        this.ctm.curveto(491.0f, -85.0f, 501.0f, -90.0f, 514.0f, -90.0f);
        this.ctm.curveto(527.0f, -90.0f, 534.0f, -85.0f, 534.0f, -85.0f);
        this.ctm.lineto(531.0f, -79.0f);
        this.ctm.curveto(531.0f, -79.0f, 523.0f, -83.0f, 515.0f, -83.0f);
        this.ctm.curveto(505.0f, -83.0f, 496.0f, -79.0f, 489.0f, -68.0f);
        this.ctm.curveto(487.0f, -65.0f, 484.0f, -62.0f, 480.0f, -50.0f);
        this.ctm.curveto(476.0f, -34.0f, 473.0f, -29.0f, 470.0f, -21.0f);
        this.ctm.curveto(463.0f, 0.0f, 455.0f, 16.0f, 444.0f, 30.0f);
        this.ctm.curveto(433.0f, 43.0f, 414.0f, 47.0f, 400.0f, 45.0f);
        this.ctm.curveto(386.0f, 43.0f, 377.0f, 34.0f, 377.0f, 34.0f);
        this.ctm.lineto(380.0f, 30.0f);
        this.ctm.fill(gr);
        this.ctm.moveto(926.0f, -79.0f);
        this.ctm.curveto(960.0f, -79.0f, 977.0f, -59.0f, 977.0f, -22.0f);
        this.ctm.curveto(977.0f, 16.0f, 959.0f, 37.0f, 927.0f, 37.0f);
        this.ctm.curveto(895.0f, 37.0f, 876.0f, 19.0f, 876.0f, -20.0f);
        this.ctm.curveto(876.0f, -68.0f, 902.0f, -79.0f, 926.0f, -79.0f);
        this.ctm.lineto(926.0f, -89.0f);
        this.ctm.curveto(891.0f, -89.0f, 853.0f, -66.0f, 853.0f, -20.0f);
        this.ctm.curveto(853.0f, 18.0f, 884.0f, 46.0f, 926.0f, 46.0f);
        this.ctm.curveto(971.0f, 46.0f, 1000.0f, 16.0f, 1000.0f, -22.0f);
        this.ctm.curveto(1000.0f, -60.0f, 969.0f, -89.0f, 926.0f, -89.0f);
        this.ctm.lineto(926.0f, -79.0f);
        this.ctm.fill(gr);
        this.ctm.moveto(733.0f, 33.0f);
        this.ctm.lineto(733.0f, -77.0f);
        this.ctm.lineto(766.0f, -77.0f);
        this.ctm.curveto(803.0f, -77.0f, 815.0f, -52.0f, 815.0f, -24.0f);
        this.ctm.curveto(815.0f, 23.0f, 795.0f, 33.0f, 761.0f, 33.0f);
        this.ctm.lineto(733.0f, 33.0f);
        this.ctm.lineto(733.0f, 43.0f);
        this.ctm.lineto(759.0f, 43.0f);
        this.ctm.curveto(814.0f, 43.0f, 837.0f, 15.0f, 837.0f, -23.0f);
        this.ctm.curveto(837.0f, -62.0f, 808.0f, -87.0f, 764.0f, -87.0f);
        this.ctm.lineto(711.0f, -87.0f);
        this.ctm.lineto(711.0f, 43.0f);
        this.ctm.lineto(733.0f, 43.0f);
        this.ctm.lineto(733.0f, 33.0f);
        this.ctm.fill(gr);
        gr.setColor(Color.white);
        this.ctm.moveto(687.0f, 43.0f);
        this.ctm.lineto(687.0f, -86.0f);
        this.ctm.lineto(665.0f, -86.0f);
        this.ctm.lineto(665.0f, 43.0f);
        this.ctm.lineto(687.0f, 43.0f);
        this.ctm.fill(gr);
        this.ctm.moveto(367.0f, 42.0f);
        this.ctm.lineto(367.0f, -87.0f);
        this.ctm.lineto(345.0f, -87.0f);
        this.ctm.lineto(345.0f, 42.0f);
        this.ctm.lineto(367.0f, 42.0f);
        this.ctm.fill(gr);
        this.ctm.moveto(299.0f, -88.0f);
        this.ctm.lineto(299.0f, -30.0f);
        this.ctm.lineto(229.0f, -30.0f);
        this.ctm.lineto(229.0f, -88.0f);
        this.ctm.lineto(207.0f, -88.0f);
        this.ctm.lineto(207.0f, 42.0f);
        this.ctm.lineto(229.0f, 42.0f);
        this.ctm.lineto(229.0f, -21.0f);
        this.ctm.lineto(299.0f, -21.0f);
        this.ctm.lineto(299.0f, 42.0f);
        this.ctm.lineto(321.0f, 42.0f);
        this.ctm.lineto(321.0f, -88.0f);
        this.ctm.lineto(299.0f, -88.0f);
        this.ctm.fill(gr);
        this.ctm.moveto(645.0f, -77.0f);
        this.ctm.lineto(645.0f, -86.0f);
        this.ctm.lineto(543.0f, -86.0f);
        this.ctm.lineto(543.0f, 43.0f);
        this.ctm.lineto(645.0f, 43.0f);
        this.ctm.lineto(645.0f, 34.0f);
        this.ctm.lineto(566.0f, 34.0f);
        this.ctm.lineto(566.0f, -21.0f);
        this.ctm.lineto(627.0f, -21.0f);
        this.ctm.lineto(627.0f, -30.0f);
        this.ctm.lineto(566.0f, -30.0f);
        this.ctm.lineto(566.0f, -77.0f);
        this.ctm.lineto(645.0f, -77.0f);
        this.ctm.fill(gr);
        this.ctm.pop();
    }
    
    public TitleCard(final Orchid f, final GraphicsCards cards) {
        this.xs = new float[50];
        this.ys = new float[50];
        this.sc = new float[50];
        this.sh = new float[50];
        this.crds = cards;
        this.ff = f;
        (this.ctm = new Ctm()).init();
        this.ran = new Random();
        for (int i = 0; i < 50; ++i) {
            this.xs[i] = this.ran.nextFloat();
            this.ys[i] = this.ran.nextFloat();
            this.sc[i] = this.ran.nextFloat();
            this.sh[i] = this.ran.nextFloat();
        }
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        final float shsc = 0.3f;
        final float basesc = r.height / 1050.0f;
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
        for (int i = 0; i < 50; ++i) {
            this.ff.drawOrchidAt(g, (int)(this.xs[i] * r.width), (int)(this.ys[i] * r.height), (this.sc[i] * 0.1f + 0.1f) * basesc, this.sh[i] * 0.8f + 0.2f, true);
        }
        this.ctm.push();
        this.ctm.translate((r.width - shsc * 1000.0f) / 2.0f, (r.height - shsc * 280.0f) / 2.0f);
        this.ctm.scale(shsc, shsc);
        this.shiseidologo(g);
        this.jtmsign(g);
        this.ctm.pop();
        g.setColor(Color.white);
        final Font f = new Font("System", 0, 10);
        g.setFont(f);
        final String helps = "Click here for help.";
        g.drawString(helps, (r.width - g.getFontMetrics().stringWidth(helps)) / 2 + 2, r.height * 3 / 4);
    }
    
    public boolean handleEvent(final Event evt) {
        switch (evt.id) {
            case 502: {
                ((CardLayout)this.crds.getLayout()).show(this.crds, "help");
                break;
            }
        }
        return true;
    }
}

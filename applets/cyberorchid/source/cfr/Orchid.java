/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.TextArea;
import java.awt.TextComponent;
import java.awt.TextField;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.Random;

class Orchid {
    public String userid = null;
    public String passwd = null;
    public int TreeWidth;
    public int TreeHeight;
    public int TreeCurve;
    public float starscale;
    private int[] PentaX = new int[15];
    private int[] PentaY = new int[15];
    public String sendResultString = "There is no result string.";
    public boolean sendResult = false;
    public Ctm ctm;
    Graphics gr;
    public TextField to;
    Date senddate = null;
    Random ran = new Random();
    public float brightscale = 1.0f;
    public float mydegoff = 0.0f;
    public boolean fhdrawrecentp = false;
    public float myhue = 0.0f;
    public float myshape = 1.0f;
    public int mailType = 0;
    public int msgTyp = 0;
    public TextComponent ta;
    public int msgPpos = 0;
    public float[] msgXs = new float[2048];
    public float[] msgYs = new float[2048];
    int varnum;
    public float bkgndcolorval = 0.0f;
    public float relorchscale = 0.5f;
    public float maxorcharrx = 0.12222222f;
    public float maxorcharry = 0.12222222f;
    public float maxorchcloud = 0.0f;
    public float[] cloudxpts = new float[100];
    public float[] cloudypts = new float[100];
    public float[] cloudsc = new float[100];
    public int cloudlen = 0;
    public float heartbasescale = 0.5f;
    public float heartelementscale = 0.5f;
    public float scbasescale = 0.5f;
    public float scmaxscale = 0.5f;
    public float rotbasescale = 0.5f;
    public float rotmaxscale = 0.5f;
    public float[] fhxpts = new float[256];
    public float[] fhypts = new float[256];
    public int fhcount = 0;
    public float fhbasescale = 0.5f;
    public float fhtreescale = 0.5f;
    public float TreeWidthScale;
    public float frotcount = 0.0f;
    public float frotscale = 0.5f;
    public float frotorient = 0.0f;

    public Orchid() {
        this.ctm = new Ctm();
        this.ctm.init();
        this.to = new TextField("user@shiseido.co.jp", 30);
        ((Component)this.to).setBackground(Color.white);
        this.ta = new TextArea("Message goes here.");
        this.internalInit();
    }

    public void internalInit() {
        this.setVariation(1);
        this.senddate = null;
        Date dt = new Date();
        int dayone = 1;
        Date dd = new Date(dt.getYear(), 11, 1);
        if (dd.getDate() == 2) {
            dayone = 0;
        }
        this.senddate = new Date(dt.getYear(), dt.getMonth(), dt.getDate() + dayone);
        this.sendResultString = "There is no result string.";
        this.sendResult = false;
        this.brightscale = 1.0f;
        this.mydegoff = 0.0f;
        this.fhdrawrecentp = false;
        this.myhue = 0.0f;
        this.myshape = 1.0f;
        ((TextComponent)this.to).setText("user@shiseido.co.jp");
        this.mailType = 0;
        this.msgTyp = 0;
        this.ta.setText("Message goes here.");
        this.msgPpos = 0;
        this.setVariation(1);
        this.generateCLOUD(0.0f);
        this.varnum = 1;
        this.bkgndcolorval = 0.0f;
        this.relorchscale = 0.5f;
        this.maxorcharrx = 0.12222222f;
        this.maxorcharry = 0.12222222f;
        this.maxorchcloud = 0.0f;
        this.heartbasescale = 0.5f;
        this.heartelementscale = 0.5f;
        this.scbasescale = 0.5f;
        this.scmaxscale = 0.5f;
        this.rotbasescale = 0.5f;
        this.rotmaxscale = 0.5f;
        this.fhcount = 0;
        this.fhbasescale = 0.5f;
        this.fhtreescale = 0.5f;
        this.frotcount = 0.0f;
        this.frotscale = 0.5f;
        this.frotorient = 0.0f;
    }

    public String getSendDate() {
        if (this.senddate != null) {
            return String.valueOf(Integer.toString(this.senddate.getYear())) + "." + Integer.toString(this.senddate.getMonth() + 1) + "." + Integer.toString(this.senddate.getDate());
        }
        return "0.0.0";
    }

    public String makeSubmitQS(String user, String pass) {
        if (this.mailType == 0) {
            return "e." + this.getSendDate() + "." + user + "." + pass + "." + this.to.getText();
        }
        return "c." + this.getSendDate() + "." + user + "." + pass + ".";
    }

    public void setHue(float h) {
        this.myhue = h;
    }

    public void setShape(float s) {
        this.myshape = s;
    }

    public void setBkgndColorVal(float s) {
        this.bkgndcolorval = s;
    }

    public void messageAddStroke(int[] xs, int[] ys, float w, float h, int npts) {
        if (this.msgPpos + npts + 1 <= this.msgXs.length) {
            this.msgXs[this.msgPpos++] = npts;
            int i = 0;
            while (i < npts) {
                this.msgXs[this.msgPpos] = (float)xs[i] / w;
                this.msgYs[this.msgPpos++] = (float)ys[i] / h;
                ++i;
            }
        }
    }

    public void messageDrawStrokes(Graphics g, int x, int y, int w, int h) {
        int i = 0;
        g.setColor(Color.black);
        while (i < this.msgPpos) {
            int j = 0;
            int maxj = (int)this.msgXs[i++];
            int xx = x + (int)((float)w * this.msgXs[i]);
            int yy = y + (int)((float)h * this.msgYs[i++]);
            j = 1;
            while (j < maxj) {
                int xx2 = x + (int)((float)w * this.msgXs[i]);
                int yy2 = y + (int)((float)h * this.msgYs[i++]);
                g.drawLine(xx, yy, xx2, yy2);
                xx = xx2;
                yy = yy2;
                ++j;
            }
        }
    }

    public int lenOrchidCore() {
        return 8;
    }

    public void writeOrchidCore(DataOutputStream out) {
        try {
            out.writeFloat(this.myhue);
            out.writeFloat(this.myshape);
        }
        catch (IOException iOException) {}
    }

    public void readOrchidCore(DataInputStream in) {
        try {
            this.myhue = in.readFloat();
            this.myshape = in.readFloat();
        }
        catch (IOException iOException) {}
    }

    public int lenOrchidMessage() {
        if (this.msgTyp == 0) {
            return 6 + this.getMessage().length() * 2;
        }
        if (this.msgTyp == 1) {
            return 4 + this.msgPpos * 2 * 4;
        }
        return 0;
    }

    public void writeOrchidMessage(DataOutputStream out) {
        try {
            System.out.println("Starting write orchid msg");
            out.writeChar(this.msgTyp == 0 ? 116 : 100);
            if (this.msgTyp == 0) {
                out.writeInt(this.getMessage().length());
                out.writeChars(this.getMessage());
            } else if (this.msgTyp == 1) {
                out.writeInt(this.msgPpos);
                System.out.println("Writing " + this.msgPpos + "floats.");
                int i = 0;
                while (i < this.msgPpos) {
                    out.writeFloat(this.msgXs[i]);
                    out.writeFloat(this.msgYs[i]);
                    ++i;
                }
            }
            System.out.println("Done message.");
        }
        catch (IOException iOException) {}
    }

    public void readOrchidMessage(DataInputStream in) {
        try {
            int n = this.msgTyp = in.readChar() == 't' ? 0 : 1;
            if (this.msgTyp == 0) {
                int len = in.readInt();
                String a = "";
                int i = 0;
                while (i < len) {
                    a = String.valueOf(a) + in.readChar();
                    ++i;
                }
                this.ta.setText(a);
            } else if (this.msgTyp == 1) {
                this.msgPpos = in.readInt();
                int i = 0;
                while (i < this.msgPpos) {
                    this.msgXs[i] = in.readFloat();
                    this.msgYs[i] = in.readFloat();
                    ++i;
                }
            }
        }
        catch (IOException iOException) {}
    }

    public int lenOrchidVariation() {
        int len = 0;
        len += 4;
        len += 4;
        switch (this.varnum) {
            case 1: {
                len += 4;
                break;
            }
            case 2: {
                len += 8;
                break;
            }
            case 3: {
                len += 8;
                int i = 0;
                while (i < this.cloudlen) {
                    len += 12;
                    ++i;
                }
                break;
            }
            case 4: {
                len += 12;
                break;
            }
            case 5: {
                len += 8;
                break;
            }
            case 6: {
                len += 8;
                break;
            }
            case 7: {
                len += 12;
                int i = 0;
                while (i < this.fhcount) {
                    len += 8;
                    ++i;
                }
                break;
            }
        }
        return len;
    }

    public void writeOrchidVariation(DataOutputStream out) {
        try {
            out.writeInt(this.varnum);
            out.writeFloat(this.bkgndcolorval);
            switch (this.varnum) {
                case 1: {
                    out.writeFloat(this.relorchscale);
                    break;
                }
                case 2: {
                    out.writeFloat(this.maxorcharrx);
                    out.writeFloat(this.maxorcharry);
                    break;
                }
                case 3: {
                    out.writeFloat(this.maxorchcloud);
                    out.writeInt(this.cloudlen);
                    int i = 0;
                    while (i < this.cloudlen) {
                        out.writeFloat(this.cloudxpts[i]);
                        out.writeFloat(this.cloudypts[i]);
                        out.writeFloat(this.cloudsc[i]);
                        ++i;
                    }
                    break;
                }
                case 4: {
                    out.writeFloat(this.frotcount);
                    out.writeFloat(this.frotscale);
                    out.writeFloat(this.frotorient);
                    break;
                }
                case 5: {
                    out.writeFloat(this.scbasescale);
                    out.writeFloat(this.scmaxscale);
                    break;
                }
                case 6: {
                    out.writeFloat(this.rotbasescale);
                    out.writeFloat(this.rotmaxscale);
                    break;
                }
                case 7: {
                    out.writeFloat(this.fhbasescale);
                    out.writeFloat(this.fhtreescale);
                    out.writeInt(this.fhcount);
                    int i = 0;
                    while (i < this.fhcount) {
                        out.writeFloat(this.fhxpts[i]);
                        out.writeFloat(this.fhypts[i]);
                        ++i;
                    }
                    break;
                }
                default: {
                    return;
                }
            }
        }
        catch (IOException iOException) {}
    }

    public void readOrchidVariation(DataInputStream in) {
        try {
            this.varnum = in.readInt();
            this.bkgndcolorval = in.readFloat();
            switch (this.varnum) {
                case 1: {
                    this.relorchscale = in.readFloat();
                    break;
                }
                case 2: {
                    this.maxorcharrx = in.readFloat();
                    this.maxorcharry = in.readFloat();
                    break;
                }
                case 3: {
                    this.maxorchcloud = in.readFloat();
                    this.cloudlen = in.readInt();
                    int i = 0;
                    while (i < this.cloudlen) {
                        this.cloudxpts[i] = in.readFloat();
                        this.cloudypts[i] = in.readFloat();
                        this.cloudsc[i] = in.readFloat();
                        ++i;
                    }
                    break;
                }
                case 4: {
                    this.frotcount = in.readFloat();
                    this.frotscale = in.readFloat();
                    this.frotorient = in.readFloat();
                    break;
                }
                case 5: {
                    this.scbasescale = in.readFloat();
                    this.scmaxscale = in.readFloat();
                    break;
                }
                case 6: {
                    this.rotbasescale = in.readFloat();
                    this.rotmaxscale = in.readFloat();
                    break;
                }
                case 7: {
                    this.fhbasescale = in.readFloat();
                    this.fhtreescale = in.readFloat();
                    this.fhcount = in.readInt();
                    int i = 0;
                    while (i < this.fhcount) {
                        this.fhxpts[i] = in.readFloat();
                        this.fhypts[i] = in.readFloat();
                        ++i;
                    }
                    break;
                }
                default: {
                    return;
                }
            }
        }
        catch (IOException iOException) {}
    }

    public void messageClearStrokes() {
        this.msgPpos = 0;
    }

    public String getMessage() {
        return this.ta.getText();
    }

    public String getAddressee() {
        return this.to.getText();
    }

    public int getMessageType() {
        return this.msgTyp;
    }

    public int getMailType() {
        return this.mailType;
    }

    public void setVariation(int v) {
        this.varnum = v;
    }

    public int getVariation() {
        return this.varnum;
    }

    public int numVariations() {
        return 7;
    }

    public void drawVariation(Graphics g, int vary, int x, int y, int width, int height, float s, boolean previewp) {
        switch (vary) {
            case 1: {
                this.drawVariationPLAIN(g, x, y, width, height, s, previewp);
                break;
            }
            case 2: {
                this.drawVariationARRAY(g, x, y, width, height, s, previewp);
                break;
            }
            case 3: {
                this.drawVariationCLOUD(g, x, y, width, height, s, previewp);
                break;
            }
            case 5: {
                this.drawVariationBURST(g, x, y, width, height, s, previewp);
                break;
            }
            case 6: {
                this.drawVariationSWIRL(g, x, y, width, height, s, previewp);
                break;
            }
            case 4: {
                this.drawVariationROT(g, x, y, width, height, s, previewp);
                break;
            }
            case 7: {
                this.drawVariationTREE(g, x, y, width, height, s, previewp);
                break;
            }
            default: {
                this.drawVariationPLAIN(g, x, y, width, height, s, previewp);
            }
        }
    }

    public void drawCenteredVanilla(Graphics g, int x, int y, int width, int height, float s) {
        float basesc = (float)width / 1480.0f;
        this.ctm.push();
        this.ctm.translate(x + width / 2, y + height / 2);
        this.gr = g;
        this.drawOrchidInternal(g, basesc * s, this.myshape, true, true);
        this.ctm.pop();
    }

    public void drawCenteredVanillaStroke(Graphics g, int x, int y, int width, int height, float s) {
        float basesc = (float)width / 1480.0f;
        this.ctm.push();
        this.ctm.translate(x + width / 2, y + height / 2);
        this.gr = g;
        this.drawOrchidInternal(g, basesc, this.myshape, false, true);
        this.ctm.pop();
    }

    public void drawCenteredVanillaSkeleton(Graphics g, int x, int y, int width, int height, float s) {
        float basesc = (float)width / 1480.0f;
        this.ctm.push();
        this.ctm.translate(x + width / 2, y + height / 2);
        this.gr = g;
        this.drawOrchidInternal(g, basesc, this.myshape, false, false);
        this.ctm.pop();
    }

    public void setbkgd(Graphics g) {
        if ((double)this.bkgndcolorval <= 0.5) {
            float v = this.bkgndcolorval * 2.0f;
            g.setColor(new Color(v, v, v));
        } else {
            float v = (this.bkgndcolorval - 0.5f) * 2.0f;
            if (v > 1.0f) {
                v = 1.0f;
            }
            g.setColor(Color.getHSBColor(v, 1.0f, 1.0f));
        }
    }

    public void drawVariationPLAIN(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        float basesc = (float)height / 1050.0f;
        this.ctm.push();
        this.ctm.translate((float)x + (float)width / 2.0f, (float)y + (float)height / 2.0f);
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        this.drawOrchid2(g, basesc * this.relorchscale * 2.0f, this.myshape);
        this.ctm.pop();
    }

    public void drawVariationROT(Graphics g, int inx, int iny, int width, int height, float s, boolean previewp) {
        float basesc = (float)height / 1050.0f;
        int ox = inx + width / 2;
        int oy = iny + height / 2;
        float hsc = basesc * this.frotscale;
        float rd = 360.0f * this.frotorient;
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(inx, iny, width, height);
        this.ctm.push();
        this.ctm.translate(ox, oy);
        int n = (int)Math.floor(this.frotcount * 9.0f) + 1;
        if (n >= 10) {
            n = 9;
        }
        int i = 0;
        while (i < n) {
            float v = (float)i * 360.0f / (float)n;
            this.ctm.push();
            float rr = rd + v;
            this.mydegoff = rd;
            this.ctm.rotate(rr);
            this.ctm.translate(height / 4, 0.0f);
            this.drawOrchid2stroke(g, hsc, this.myshape);
            this.ctm.pop();
            ++i;
        }
        this.ctm.pop();
        this.mydegoff = 0.0f;
    }

    public void drawVariationHEART(Graphics g, int inx, int iny, int width, int height, float s, boolean previewp) {
        float y1;
        float x1;
        float basesc = (float)height / 1050.0f;
        int ox = inx + width / 2;
        int oy = iny + height / 2 - height / 16;
        int r = (int)((float)height / 3.0f * this.heartbasescale);
        double theta = 0.7853981633974483;
        double theta2 = 0.19634954084936207;
        float st = (float)Math.sin(theta);
        float x = (float)r * st;
        float a = (float)r + x;
        float hsc = basesc * 0.1f * this.heartelementscale;
        float step = (float)r * (float)theta2 * 2.0f;
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(inx, iny, width, height);
        g.setColor(Color.red);
        this.drawOrchidAt(g, ox, oy + (int)(x / 2.0f + a), hsc, this.myshape, true);
        this.drawOrchidAt(g, (int)((float)ox - a), (int)((float)oy + x / 2.0f), hsc, this.myshape, true);
        this.drawOrchidAt(g, (int)((float)ox + a), (int)((float)oy + x / 2.0f), hsc, this.myshape, true);
        int i = -12;
        while (i < 8) {
            x1 = (float)((double)r * Math.sin((double)i * theta2));
            y1 = (float)((double)r * Math.cos((double)i * theta2));
            this.drawOrchidAt(g, (int)((float)(ox + r) - x1), (int)((float)oy - x / 2.0f - y1), hsc, this.myshape, true);
            i += 2;
        }
        i = -8;
        while (i < 12) {
            x1 = (float)((double)r * Math.sin((double)i * theta2));
            y1 = (float)((double)r * Math.cos((double)i * theta2));
            this.drawOrchidAt(g, (int)((float)(ox - r) - x1), (int)((float)oy - x / 2.0f - y1), hsc, this.myshape, true);
            i += 2;
        }
        float d = 0.0f;
        while (d < a) {
            this.drawOrchidAt(g, ox - (int)d, (int)((float)oy + a + x / 2.0f - d), hsc, this.myshape, true);
            this.drawOrchidAt(g, ox + (int)d, (int)((float)oy + a + x / 2.0f - d), hsc, this.myshape, true);
            d += step * st;
        }
    }

    public void drawVariationFREEHAND(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        int i;
        float basesc = (float)height / 1050.0f;
        float hsc = basesc * this.fhbasescale * 0.2f;
        this.ctm.push();
        this.ctm.translate(x, y);
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        if (this.fhdrawrecentp) {
            i = this.fhcount - 1;
        } else {
            g.fillRect(x, y, width, height);
            i = 0;
        }
        while (i < this.fhcount) {
            this.drawOrchidAt(g, (int)((float)width * this.fhxpts[i]), (int)((float)height * this.fhypts[i]), hsc, this.myshape, true);
            ++i;
        }
        this.fhdrawrecentp = false;
        this.ctm.pop();
    }

    private void getPentagon(Point Top, int size) {
        int hentmp;
        double a36 = 0.6283185307179586;
        double a54 = 0.9424777960769379;
        double a72 = 1.2566370614359172;
        int hen = (int)((double)size / (2.0 * Math.sin(a54)));
        this.PentaX[0] = Top.x;
        this.PentaY[0] = Top.y;
        int tmp = (int)((double)hen * Math.sin(a54));
        this.PentaX[2] = this.PentaX[0] - tmp;
        this.PentaY[2] = this.PentaY[0] + (int)((double)hen * Math.cos(a54));
        this.PentaX[8] = this.PentaX[0] + tmp;
        this.PentaY[8] = this.PentaY[2];
        tmp = hen / 2;
        this.PentaX[4] = this.PentaX[0] - tmp;
        this.PentaY[4] = this.PentaY[0] + (int)((double)(hen * 2) * Math.sin(a54) * Math.sin(a72));
        this.PentaX[6] = this.PentaX[0] + tmp;
        this.PentaY[6] = this.PentaY[4];
        tmp = (int)((double)(2 * hen) * Math.sin(a54) * Math.cos(a72) * Math.tan(a36));
        this.PentaX[5] = this.PentaX[0];
        this.PentaY[5] = this.PentaY[4] - tmp;
        hen = hentmp = (int)((double)size - 2.0 * Math.sqrt((double)(hen * hen / 4) + (double)(tmp * tmp)));
        tmp = (int)((double)hen * Math.sin(a54));
        this.PentaX[3] = this.PentaX[5] - tmp;
        this.PentaY[3] = this.PentaY[5] - (int)((double)hen * Math.cos(a54));
        this.PentaX[7] = this.PentaX[5] + tmp;
        this.PentaY[7] = this.PentaY[3];
        tmp = (int)((double)(2 * hen) * Math.sin(a54) * Math.cos(a72));
        this.PentaX[1] = this.PentaX[5] - tmp;
        this.PentaY[1] = this.PentaY[5] - (int)((double)(hen * 2) * Math.sin(a54) * Math.sin(a72));
        this.PentaX[9] = this.PentaX[5] + tmp;
        this.PentaY[9] = this.PentaY[1];
    }

    public void init() {
        this.TreeWidth = 0;
        this.TreeHeight = 0;
        this.starscale = 0.5f;
    }

    public void drawTree(Graphics g, int x, int y, int width, int height, Color BGColor) {
        Point Center = new Point(x + width / 2, y + height / 2);
        Point Top = new Point(Center.x, y + height / 20);
        float TreeHue = 0.3f;
        Color HachiColor = new Color(90, 30, 10);
        Color StarColor = new Color(255, 255, 0);
        int hw = width / 30 + this.TreeWidth / 20;
        g.setColor(HachiColor);
        g.fillRect(Center.x - hw / 2, y + height * 3 / 4, hw, height / 4);
        g.setColor(BGColor);
        g.fillArc(Center.x - this.TreeWidth / 2, y - this.TreeHeight / 2 + height / 10, this.TreeWidth, this.TreeHeight, 240, 60);
        int j = 0;
        while (j <= 5) {
            if (j == 5) {
                g.setColor(Color.getHSBColor(TreeHue, 1.0f, 0.8f));
            } else {
                g.setColor(Color.getHSBColor(TreeHue, 1.0f, 0.4f + 0.15f * (float)j));
            }
            int i = 1;
            while (i <= 20) {
                int tw = (int)((double)this.TreeWidth * 0.05 * (double)i);
                int th = (int)((double)this.TreeHeight * 0.05 * (double)i);
                g.drawArc(Center.x - tw / 2, y - th / 2 + height / 10, tw, th, 240 + 10 * j, 10);
                ++i;
            }
            ++j;
        }
        g.setColor(StarColor);
        this.getPentagon(Top, height / 8);
        Polygon Star = new Polygon(this.PentaX, this.PentaY, 10);
        g.fillPolygon(Star);
    }

    public void drawVariationTREE(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        int i;
        float basesc = (float)height / 1050.0f;
        float hsc = basesc * this.fhbasescale * 0.2f;
        Color BGColor = new Color(0, 0, 0);
        float OrignalScale = 0.7f;
        this.ctm.push();
        this.ctm.translate(x, y);
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        if (this.fhdrawrecentp) {
            i = this.fhcount - 1;
        } else {
            g.fillRect(x, y, width, height);
            i = 0;
        }
        BGColor = g.getColor();
        this.TreeWidth = (int)((float)width * (this.fhtreescale + OrignalScale));
        this.TreeHeight = (int)((double)height * 1.6);
        this.drawTree(g, x, y, width, height, BGColor);
        this.TreeWidthScale = this.fhtreescale * 0.9f + 0.55f;
        i = 0;
        while (i < this.fhcount) {
            this.drawOrchidAt(g, (int)((float)width * (0.5f + (this.fhxpts[i] - 0.5f) * this.TreeWidthScale)), (int)((float)height * this.fhypts[i]), hsc, this.myshape, true);
            ++i;
        }
        this.fhdrawrecentp = false;
        this.ctm.pop();
        if (this.fhcount == 0 && !previewp && height > 200) {
            String title = "Click anywhere ...";
            g.setColor(Color.white);
            Font f = new Font("System", 1, 12);
            g.setFont(f);
            g.drawString(title, x + width / 2 - g.getFontMetrics().stringWidth(title) / 2, y + height / 2 + 4);
        }
    }

    public void drawVariationARRAY(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        float basesc = (float)height / 1050.0f;
        int nx = (int)(this.maxorcharrx * 9.0f) + 1;
        int ny = (int)(this.maxorcharry * 9.0f) + 1;
        float marg = 0.05f;
        float sc = nx > ny ? 1.0f / (float)nx : 1.0f / (float)ny;
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        float w = ((float)width - (float)height * marg * 2.0f) * sc;
        float h = ((float)height - (float)height * marg * 2.0f) * sc;
        float ox = ((float)width - w * (float)nx) / 2.0f + (float)x;
        float oy = ((float)height - h * (float)ny) / 2.0f + (float)y;
        int j = 0;
        while (j < ny) {
            int i = 0;
            while (i < nx) {
                this.ctm.push();
                this.ctm.translate(ox + (float)i * w + w / 2.0f, oy + (float)j * h + h / 2.0f);
                this.drawOrchid2(g, basesc * sc, this.myshape);
                this.ctm.pop();
                ++i;
            }
            ++j;
        }
    }

    public void drawVariationSWIRL(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        int maxi = previewp ? 10 : 30;
        float basesc = (float)height / 1050.0f;
        float basesizesc = 0.2f;
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        float ystart = basesc * basesizesc * 95.0f + 0.5f * this.rotbasescale;
        int i = 0;
        while (i < maxi) {
            float ss = (float)(maxi - 1 - i) * this.rotmaxscale / (float)maxi * 2.0f + basesizesc + 0.5f * this.rotbasescale;
            this.ctm.push();
            this.ctm.translate(x + width / 2, y + height / 2);
            this.ctm.translate(0.0f, (float)height * 0.05f);
            this.gr = g;
            float yval = ss * basesc * 95.0f;
            this.ctm.translate(0.0f, ystart - yval);
            this.mydegoff = (float)(maxi - 1 - i) * 360.0f / (float)(maxi - 1);
            if (i == maxi - 1) {
                this.drawOrchid2(this.gr, basesc * ss, this.myshape);
            } else {
                this.brightscale = (float)i / (float)(maxi - 1);
                this.drawOrchid2stroke(this.gr, basesc * ss, this.myshape);
                this.brightscale = 1.0f;
            }
            this.ctm.pop();
            this.mydegoff = 0.0f;
            ++i;
        }
    }

    public void drawVariationBURST(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        int maxi = previewp ? 5 : 20;
        float basesc = (float)height / 1050.0f;
        float basesizesc = 0.2f;
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        float ystart = basesc * basesizesc * 95.0f + 0.5f * this.scbasescale;
        int i = 0;
        while (i < maxi) {
            float ss = (float)(maxi - 1 - i) * this.scmaxscale / (float)maxi * 2.0f + basesizesc + 0.5f * this.scbasescale;
            this.ctm.push();
            this.ctm.translate(x + width / 2, y + height / 2);
            this.gr = g;
            float yval = ss * basesc * 95.0f;
            this.ctm.translate(0.0f, ystart - yval);
            this.ctm.translate(0.0f, (float)height * 0.05f);
            this.brightscale = (float)i / (float)(maxi - 1);
            this.drawOrchid2(this.gr, basesc * ss, this.myshape);
            this.ctm.pop();
            this.mydegoff = 0.0f;
            ++i;
        }
        this.brightscale = 1.0f;
    }

    public void generateCLOUD(float v) {
        this.maxorchcloud = v;
        this.cloudlen = 10 + (int)(this.maxorchcloud * (float)(this.cloudxpts.length - 10));
        int i = 0;
        while (i < this.cloudlen) {
            this.cloudxpts[i] = this.ran.nextFloat();
            this.cloudypts[i] = this.ran.nextFloat();
            this.cloudsc[i] = this.ran.nextFloat();
            ++i;
        }
    }

    public void drawVariationCLOUD(Graphics g, int x, int y, int width, int height, float s, boolean previewp) {
        Random ran = new Random();
        float basesc = (float)height / 1050.0f;
        this.ctm.push();
        this.gr = g;
        if (previewp) {
            g.setColor(Color.black);
        } else {
            this.setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        int i = 0;
        while (i < this.cloudlen) {
            this.ctm.push();
            int ranx = (int)(this.cloudxpts[i] * (float)width);
            int rany = (int)(this.cloudypts[i] * (float)height);
            float sss = this.cloudsc[i] * 0.1f + 0.1f;
            this.ctm.translate(ranx + x, rany + y);
            this.drawOrchid2(this.gr, basesc * sss, this.myshape);
            this.ctm.pop();
            ++i;
        }
        this.ctm.pop();
    }

    public void drawOrchid2stroke(Graphics g, float sc, float shapesc) {
        this.drawOrchidInternal(g, sc, shapesc, false, true);
    }

    public void drawOrchid2(Graphics g, float sc, float shapesc) {
        this.drawOrchidInternal(g, sc, shapesc, true, true);
    }

    public void drawOrchidAt(Graphics g, int x, int y, float sc, float shapesc, boolean fillp) {
        this.ctm.push();
        this.ctm.translate(x, y);
        this.drawOrchidInternal(g, sc, shapesc, fillp, true);
        this.ctm.pop();
    }

    public void drawOrchidAtRot(Graphics g, int x, int y, float sc, float shapesc, boolean fillp, float rot) {
        this.ctm.push();
        this.ctm.translate(x, y);
        this.ctm.rotate(rot);
        this.drawOrchidInternal(g, sc, shapesc, fillp, true);
        this.ctm.pop();
    }

    public void orchidfocuspush(float deg, float sc, float shapesc) {
        this.ctm.push();
        this.ctm.translate(0.0f, sc * 95.0f);
        this.ctm.scale(sc, sc);
        this.ctm.rotate(deg + this.mydegoff);
        this.ctm.scale(shapesc, 1.0f);
        this.ctm.translate(-740.0f, -620.0f);
    }

    public void drawOrchidInternal(Graphics g, float sc, float shapesc, boolean fillp, boolean colorp) {
        this.gr = g;
        this.ctm.push();
        if (colorp) {
            this.gr.setColor(Color.getHSBColor(this.myhue, 1.0f, 0.8f * this.brightscale));
        }
        this.orchidfocuspush(138.4f, sc, shapesc);
        this.ctm.moveto(718.0f, 616.0f);
        this.ctm.curveto(649.0f, 570.0f, 563.0f, 446.0f, 573.0f, 329.0f);
        this.ctm.curveto(582.0f, 217.0f, 655.0f, 157.0f, 707.0f, 162.0f);
        this.ctm.curveto(741.0f, 165.0f, 814.0f, 216.0f, 834.0f, 322.0f);
        this.ctm.curveto(857.0f, 444.0f, 793.0f, 567.0f, 749.0f, 617.0f);
        this.ctm.lineto(718.0f, 616.0f);
        if (fillp) {
            this.ctm.fill(this.gr);
        } else {
            this.ctm.stroke(this.gr);
        }
        this.ctm.pop();
        this.orchidfocuspush(-138.4f, sc, shapesc);
        this.ctm.moveto(758.0f, 615.0f);
        this.ctm.curveto(827.0f, 569.0f, 913.0f, 445.0f, 904.0f, 328.0f);
        this.ctm.curveto(895.0f, 216.0f, 821.0f, 156.0f, 769.0f, 161.0f);
        this.ctm.curveto(735.0f, 164.0f, 662.0f, 215.0f, 642.0f, 321.0f);
        this.ctm.curveto(620.0f, 443.0f, 683.0f, 566.0f, 727.0f, 616.0f);
        this.ctm.lineto(758.0f, 615.0f);
        if (fillp) {
            this.ctm.fill(this.gr);
        } else {
            this.ctm.stroke(this.gr);
        }
        this.ctm.pop();
        this.orchidfocuspush(0.0f, sc, shapesc);
        this.ctm.moveto(768.0f, 608.0f);
        this.ctm.curveto(851.0f, 543.0f, 956.0f, 353.0f, 910.0f, 231.0f);
        this.ctm.curveto(873.0f, 131.0f, 799.0f, 96.0f, 737.0f, 96.0f);
        this.ctm.curveto(675.0f, 96.0f, 601.0f, 131.0f, 563.0f, 231.0f);
        this.ctm.curveto(517.0f, 353.0f, 622.0f, 543.0f, 706.0f, 608.0f);
        this.ctm.lineto(768.0f, 608.0f);
        if (fillp) {
            this.ctm.fill(this.gr);
        } else {
            this.ctm.stroke(this.gr);
        }
        this.ctm.pop();
        if (colorp) {
            this.gr.setColor(Color.getHSBColor(this.myhue, 1.0f, this.brightscale));
        }
        this.orchidfocuspush(-78.6f, sc, shapesc);
        this.ctm.moveto(749.0f, 596.0f);
        this.ctm.curveto(766.0f, 538.0f, 834.0f, 525.0f, 865.0f, 538.0f);
        this.ctm.curveto(918.0f, 559.0f, 1045.0f, 557.0f, 1059.0f, 437.0f);
        this.ctm.curveto(1081.0f, 235.0f, 875.0f, 78.0f, 723.0f, 91.0f);
        this.ctm.curveto(510.0f, 109.0f, 398.0f, 325.0f, 451.0f, 485.0f);
        this.ctm.curveto(480.0f, 575.0f, 551.0f, 585.0f, 613.0f, 552.0f);
        this.ctm.curveto(674.0f, 520.0f, 714.0f, 543.0f, 720.0f, 592.0f);
        this.ctm.lineto(749.0f, 596.0f);
        if (fillp) {
            this.ctm.fill(this.gr);
        } else {
            this.ctm.stroke(this.gr);
        }
        this.ctm.pop();
        this.orchidfocuspush(78.6f, sc, shapesc);
        this.ctm.moveto(725.0f, 598.0f);
        this.ctm.curveto(709.0f, 539.0f, 641.0f, 527.0f, 610.0f, 539.0f);
        this.ctm.curveto(557.0f, 561.0f, 430.0f, 558.0f, 416.0f, 438.0f);
        this.ctm.curveto(393.0f, 237.0f, 599.0f, 80.0f, 752.0f, 93.0f);
        this.ctm.curveto(965.0f, 111.0f, 1077.0f, 326.0f, 1024.0f, 487.0f);
        this.ctm.curveto(994.0f, 576.0f, 924.0f, 587.0f, 862.0f, 554.0f);
        this.ctm.curveto(801.0f, 522.0f, 761.0f, 544.0f, 754.0f, 594.0f);
        this.ctm.lineto(725.0f, 598.0f);
        if (fillp) {
            this.ctm.fill(this.gr);
        } else {
            this.ctm.stroke(this.gr);
        }
        this.ctm.pop();
        if (colorp) {
            this.gr.setColor(Color.getHSBColor(this.myhue, 1.0f, 0.6f * this.brightscale));
        }
        this.orchidfocuspush(180.0f, sc, shapesc);
        this.ctm.moveto(763.0f, 589.0f);
        this.ctm.lineto(712.0f, 589.0f);
        this.ctm.curveto(731.0f, 548.0f, 725.0f, 529.0f, 708.0f, 498.0f);
        this.ctm.curveto(666.0f, 426.0f, 654.0f, 310.0f, 738.0f, 310.0f);
        this.ctm.curveto(822.0f, 310.0f, 810.0f, 426.0f, 769.0f, 498.0f);
        this.ctm.curveto(751.0f, 529.0f, 746.0f, 548.0f, 764.0f, 589.0f);
        this.ctm.lineto(714.0f, 589.0f);
        if (fillp) {
            this.ctm.fill(this.gr);
        } else {
            this.ctm.stroke(this.gr);
        }
        this.ctm.pop();
        if (colorp) {
            this.gr.setColor(Color.getHSBColor(this.myhue, 1.0f, 0.5f * this.brightscale));
        }
        this.orchidfocuspush(0.0f, sc, 1.0f);
        this.ctm.moveto(740.0f, 669.0f);
        this.ctm.curveto(766.0f, 669.0f, 787.0f, 647.0f, 787.0f, 620.0f);
        this.ctm.curveto(787.0f, 593.0f, 766.0f, 571.0f, 740.0f, 571.0f);
        this.ctm.curveto(714.0f, 571.0f, 693.0f, 593.0f, 693.0f, 620.0f);
        this.ctm.curveto(693.0f, 647.0f, 714.0f, 669.0f, 740.0f, 669.0f);
        this.ctm.fill(this.gr);
        if (colorp) {
            this.gr.setColor(Color.getHSBColor(this.myhue, 0.25f, 0.75f * this.brightscale));
        }
        this.ctm.moveto(759.0f, 613.0f);
        this.ctm.curveto(763.0f, 613.0f, 766.0f, 610.0f, 766.0f, 606.0f);
        this.ctm.curveto(766.0f, 601.0f, 763.0f, 598.0f, 759.0f, 598.0f);
        this.ctm.curveto(755.0f, 598.0f, 751.0f, 601.0f, 751.0f, 606.0f);
        this.ctm.curveto(751.0f, 610.0f, 755.0f, 613.0f, 759.0f, 613.0f);
        this.ctm.fill(this.gr);
        this.ctm.pop();
        this.ctm.pop();
    }
}


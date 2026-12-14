import java.awt.Component;
import java.awt.image.ImageObserver;
import java.util.Date;
import java.util.StringTokenizer;
import java.applet.Applet;
import java.awt.Graphics;
import java.awt.Event;
import java.awt.Font;
import java.awt.Color;
import java.awt.Image;
import java.util.Random;
import java.applet.AudioClip;
import java.awt.Rectangle;

// 
// Decompiled by Procyon v0.6.0
// 

class game1panel extends IdlePanel3
{
    long curt;
    long tstart;
    Rectangle ra;
    Rectangle rb;
    Rectangle rc;
    Rectangle rd;
    Rectangle re;
    Rectangle rf;
    Rectangle rac;
    Rectangle rab;
    Rectangle rbc;
    AudioClip[] snds;
    Random ran;
    int maxlevel;
    int decrlevel;
    int minlevel;
    int curlevel;
    int levelc;
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    int shisw;
    int shish;
    Rectangle rstartb_orig;
    Image shisim;
    int shx;
    int cryptcode;
    Rectangle rstartb;
    AudioClip[] snds2;
    boolean soundp;
    boolean sndloadedp;
    boolean newsoundp;
    Color[] grys;
    int jmimw;
    int jmimh;
    boolean[] touchedp;
    int i;
    int j;
    int k;
    char[] jmarr;
    Image jmim;
    Image jmim2;
    Color[] flashc;
    Color colltblue;
    Color[] flashc2;
    int highlci;
    Color grayorange;
    String topgamelist;
    final int maxtgl = 10;
    int[] scores;
    int[] levels;
    String[] names;
    int hrs;
    int mins;
    int secs;
    int realsecs;
    String timestr;
    int th;
    Image secsim;
    final int st_startwait = 0;
    final int st_play = 1;
    final int st_play_end = 2;
    final int st_play_win = 3;
    final int st_play_cont = 4;
    int state;
    long t_stchange;
    long dt_start;
    final int nrs = 61;
    Rectangle[] rs;
    boolean rsinitp;
    int totalscore;
    int secstep;
    int x_gamestart;
    int x_gameend;
    int[] xvs;
    int lastyvalo;
    int yvalo;
    int lastmx;
    int lastmy;
    int orgx;
    int orgy;
    long t_playstart;
    long t_winstart;
    long t_stwinchange;
    boolean lastmbutton;
    int curtile;
    int lasttile;
    int scorex;
    int scorey;
    Color rgray;
    Color ggray;
    Color orgrnmix;
    Rectangle ru;
    int thisscore;
    int scoretx;
    int scorety;
    boolean victoryp;
    int maxlives;
    int nlives;
    int cdx;
    int cdy;
    long t_closedoor;
    boolean[] songf;
    long t_song;
    int[] song_done;
    int[] song_fail;
    int[] song_end;
    int[] song_sound;
    int[] mysong;
    long t_curtile;
    int sptile;
    Color highlc;
    Rectangle r2;
    long t_tile;
    long lastwaitt;
    long waitdur;
    boolean restartp;
    Font f;
    char[] ffchars;
    char[] shischars;
    final int ww = 215;
    final int hh = 7;
    
    public boolean keyDown(final Event ev, final int key) {
        this.getscore();
        return true;
    }
    
    public int getscore() {
        int res = 0;
        for (int i = 0; i < 16; ++i) {
            if ((this.totalscore & 1 << i) != 0x0) {
                res |= 1 << i * 2;
            }
            if ((this.cryptcode & 1 << 15 - i) != 0x0) {
                res |= 1 << i * 2 + 1;
            }
        }
        String s = "";
        for (int j = 0; j < 32; ++j) {
            if ((res & 1 << 31 - j) != 0x0) {
                s = "1" + s;
            }
            else {
                s = "0" + s;
            }
        }
        return res;
    }
    
    public int getticket() {
        return this.cryptcode;
    }
    
    public int getlevel() {
        return this.levelc;
    }
    
    public void setsoundp(final boolean fl) {
        this.soundp = fl;
    }
    
    public void togglesnd() {
        this.newsoundp = true;
        this.soundp = !this.soundp;
    }
    
    public AudioClip myloadsnd(final String s) {
        super.app.getAppletContext().showStatus("loading sound: " + s);
        return super.app.getAudioClip(super.app.getCodeBase(), s);
    }
    
    public void loadsnds(final Graphics g) {
        int i = 0;
        final Rectangle r = new Rectangle(super.cbw / 4, super.cby + 16, super.cbw / 2, 16);
        final String adir = "aunotes4/";
        g.setColor(Color.darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        for (int j = 0; i < 12; ++i, ++j) {
            this.snds[i] = this.myloadsnd(adir + (i + 1) + "a.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 12;
        for (int j = 0; i < 20; ++i, ++j) {
            this.snds[i] = this.myloadsnd(adir + (j + 1) + "b.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 24;
        for (int j = 0; i < 37; ++i, ++j) {
            this.snds[i] = this.myloadsnd(adir + "x" + (j + 1) + ".au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 0;
        int k = 0;
        while (i < 13) {
            this.snds2[k++] = this.snds[i];
            this.snds2[k++] = this.snds[i + 4];
            this.snds2[k++] = this.snds[i + 7];
            this.snds2[k++] = this.snds[24 + i];
            ++i;
        }
        for (i = 11; i >= 0; --i) {
            this.snds2[k++] = this.snds[24 + i];
        }
        this.soundp = true;
        this.sndloadedp = true;
        super.app.getAppletContext().showStatus("All sounds loaded.");
    }
    
    public void doinits(final Graphics g) {
        final int sides = 72;
        final int bot = 24;
        final float hshift = 0.66f;
        final float wt = 0.5f;
        for (int i = 0; i < this.grys.length; ++i) {
            this.grys[i] = this.blend(Color.gray, Color.darkGray, 1.0f - i / (float)(this.grys.length - 1));
        }
        for (int i = 0; i <= 5; ++i) {
            float hue = i / 10.0f + hshift;
            if (hue > 1.0f) {
                --hue;
            }
            final Color rbw = this.blend(Color.white, new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f)), wt);
            this.flashc2[i] = this.blend(rbw, this.grayorange, i / 5.0f);
            this.flashc[i] = this.blend(rbw, Color.white, i / 5.0f);
        }
        for (int i = 5; i <= 10; ++i) {
            float hue = i / 10.0f + hshift;
            if (hue > 1.0f) {
                --hue;
            }
            final Color rbw = this.blend(Color.white, new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f)), wt);
            this.flashc2[i] = this.blend(this.grayorange, rbw, (i - 5) / 5.0f);
            this.flashc[i] = this.blend(Color.white, rbw, (i - 5) / 5.0f);
        }
        final int left = sides;
        final int right = super.cbw - sides;
        this.ra = new Rectangle(0, 0, sides, super.cbh - bot);
        this.rb = new Rectangle(sides, 0, super.cbw - sides * 2, super.cbh - bot);
        this.rc = new Rectangle(super.cbw - sides, 0, sides, super.cbh - bot);
        this.rd = new Rectangle(0, super.cbh - bot, sides, bot);
        this.re = new Rectangle(sides, super.cbh - bot, super.cbw - sides * 2, bot);
        this.rf = new Rectangle(super.cbw - sides, super.cbh - bot, sides, bot);
        final int bw = 60;
        final int bh = 20;
        this.rstartb = new Rectangle((this.ra.width - bw) / 2, (this.ra.height - bh) / 2 + 3, bw + 1, bh + 1);
        this.rstartb_orig = new Rectangle((this.ra.width - bw) / 2, (this.ra.height - bh) / 2 + 3, bw + 1, bh + 1);
        this.rac = this.ra.union(this.rc).union(this.rb);
        this.rbc = this.rb.union(this.rc);
        this.rab = this.ra.union(this.rb);
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
        this.shisim = this.image_from_epsstr(this.convert_from_rlelikecompressed_eps(this.shischars), this.shisw, this.shish, Color.black);
        this.jmim = ((Component)this).createImage(this.jmimh, this.jmimw);
        Graphics go = this.jmim.getGraphics();
        go.setColor(Color.black);
        go.fillRect(0, 0, this.jmimh, this.jmimw);
        int k = 0;
        for (int j = 0; j < this.jmimh; ++j) {
            for (int i = 0; i < this.jmimw; ++i, ++k) {
                if (this.jmarr[k] == '\u0001') {
                    go.setColor(Color.white);
                }
                else {
                    go.setColor(Color.black);
                }
                go.drawLine(this.jmimh - j, i, this.jmimh - j, i);
            }
        }
        this.jmim2 = ((Component)this).createImage(this.jmimh, this.jmimw);
        go = this.jmim2.getGraphics();
        go.setColor(Color.darkGray);
        go.fillRect(0, 0, this.jmimh, this.jmimw);
        k = 0;
        for (int j = 0; j < this.jmimh; ++j) {
            for (int i = 0; i < this.jmimw; ++i, ++k) {
                if (this.jmarr[k] == '\u0001') {
                    go.setColor(Color.white);
                }
                else {
                    go.setColor(Color.darkGray);
                }
                go.drawLine(this.jmimh - j, i, this.jmimh - j, i);
            }
        }
        this.buildgame(24);
        this.sp(Integer.parseInt("0a", 16) + "");
    }
    
    public game1panel(final Applet a, final boolean loadsndsp, final int crypt) {
        super(a);
        this.snds = new AudioClip[37];
        this.ran = new Random();
        this.maxlevel = 51;
        this.decrlevel = 2;
        this.minlevel = 11;
        this.curlevel = this.maxlevel;
        this.levelc = 1;
        this.shisw = 65;
        this.shish = 12;
        this.snds2 = new AudioClip[64];
        this.soundp = false;
        this.sndloadedp = false;
        this.newsoundp = true;
        this.grys = new Color[12];
        this.jmimw = 52;
        this.jmimh = 10;
        this.touchedp = new boolean[62];
        this.jmarr = new char[] { '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0' };
        this.flashc = new Color[12];
        this.colltblue = this.blend(Color.blue, Color.white, 0.5f);
        this.flashc2 = new Color[12];
        this.grayorange = Color.orange;
        this.scores = new int[10];
        this.levels = new int[10];
        this.names = new String[10];
        this.th = 5;
        this.dt_start = 1000L;
        this.rs = new Rectangle[61];
        this.rsinitp = false;
        this.secstep = 28;
        this.xvs = new int[61];
        this.lastyvalo = -1;
        this.lastmx = -1;
        this.lastmy = -1;
        this.lastmbutton = false;
        this.lasttile = -1;
        this.rgray = this.blend(Color.red, Color.gray, 0.5f);
        this.ggray = this.blend(Color.green, Color.gray, 0.25f);
        this.orgrnmix = this.blend(this.ggray, Color.orange, 0.5f);
        this.ru = new Rectangle();
        this.scoretx = 8;
        this.scorety = 8;
        this.victoryp = false;
        this.maxlives = 3;
        this.nlives = this.maxlives;
        this.songf = new boolean[64];
        this.t_song = -1L;
        this.song_done = new int[] { 61, 61 };
        this.song_fail = new int[] { 2, 1, 0 };
        this.song_end = new int[] { 11, 7, 3 };
        this.song_sound = new int[] { 3, 7, 11 };
        this.waitdur = 3000L;
        this.restartp = false;
        this.f = new Font("System", 0, 12);
        this.ffchars = new char[] { 'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\0', '\0', '\u000e', 's', '¼', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '¼', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '¨', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\0', '\t', '\u00f2', '\u0007', '±', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '¢', '\0', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '£', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '¼', '\0', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '«', 'j', '$', '\u001c', '/', '¸', 'N', 'q', '\u001c', '\u00e0', '\0', '\0', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '¢', 'G', 'G', '\u00f1', '\u008b', ' ', '\u00f8', '¸', '\u008e', '$', 'b', 'O', '\u0080' };
        this.shischars = new char[] { '\n', '\u0001', 'O', '\u0001', '\u0086', '\u0001', 'v', '\u0001', '`', '\u0001', '!', ':', '\u0001', '\u0004', '\u0001', '\u0090', '\u0001', '\u00d0', '\u0001', 'U', '\u0001', '!', '\u0001', 'Y', '\u0001', 'x', '\u0001', '\r', '\u0003', '\u0001', '&', '\u0001', ';', '\u0001', '\u0006', '\u0001', '(', '\u0001', '9', '\u0001', '\u0003', '\u0006', '\u0001', '\u001f', '\u0001', 'd', '\u0001', ']', '\u0001', '\u001f', '\u0001', '7', '\u0001', 'P', '\u0001', 'R', '\u0001', 'R', '\u0001', 'S', '\u0001', 'V', '\u0001', '0', '\u0001', '\t', '\u0001', 'B', '\u0001', '\u0017', '\u0001', '\r', '\u0001', 'B', '\u0001', 'P', '\u0001', 'R', '\u0001', 'N', '\u0001', 'A', '\u0001', '\u0015', '\u0005', '\u0001', '\u001c', '\u0001', 'V', '\u0001', 'o', '\u0001', 'g', '\u0001', 'F', '\u0001', '\b', '\n', '\u0001', 'r', '\u0001', '\u00ee', '\u0001', '7', '\u0002', '\u0001', 'i', '\u0001', '\u00e1', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e0', '\u0001', '\u0013', '\u0001', '\u0097', '\u0001', '\u00cc', '\u0001', '\f', '\u0005', '\u0001', '?', '\u0001', '»', '\u0001', 'p', '\u0001', '<', '\u0001', '4', '\u0001', '\u00d6', '\u0001', '\u00c9', '\u0001', 'u', '\u0001', 'w', '\u0001', 'x', '\u0001', '~', '\u0001', 'D', '\u0001', '6', '\u0001', '\u00f5', '\u0001', 'T', '\u0001', '2', '\u0001', '\u00f6', '\u0001', '«', '\u0001', 's', '\u0001', '}', '\u0001', '\u0098', '\u0001', '¹', '\u0001', '`', '\u0003', '\u0001', 'M', '\u0001', '¹', '\u0001', '\u0087', '\u0001', 'Z', '\u0001', 'a', '\u0001', '\u009e', '\u0001', '\u00ad', '\u0001', '(', '\b', '\u0001', '\u001e', '\u0001', '\u00e7', '\u0001', '\u0093', '\u0003', '\u0001', 'u', '\u0001', '\u00f0', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e6', '\u0001', '\u0011', '\u0001', '\u009a', '\u0001', '\u00d4', '\u0001', '\f', '\u0004', '\u0001', '\u0013', '\u0001', '\u00ce', '\u0001', '\u007f', '\u0002', '\u0001', '\u001b', '\u0001', '\u00e7', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'X', '\u0001', '5', '\u0001', '\u00ff', '\u0001', 'X', '\u0002', '\u0001', '\u0002', '\u0001', 'W', '\u0001', '\u00ec', '\u0001', 'V', '\u0001', '\0', '\u0001', ';', '\u0001', '\u00e1', '\u0001', 'Z', '\u0003', '\u0001', '\u0007', '\u0001', '¢', '\u0001', '\u00cb', '\u0001', '\u0013', '\u0007', '\u0001', 'k', '\u0001', '\u00fa', '\u0001', '8', '\u0003', '\u0001', 'r', '\u0001', '\u00ea', '\u0001', '%', '\u0003', '\u0001', '\u0089', '\u0001', '\u00e2', '\u0001', '\u0011', '\u0001', '\u0096', '\u0001', '\u00d1', '\u0001', '\f', '\u0004', '\u0001', 'v', '\u0001', '\u00eb', '\u0001', '\u001e', '\u0002', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'V', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '§', '\u0001', '\u00c9', '\u0001', '\f', '\u0001', '°', '\u0001', '\u00c9', '\u0005', '\u0001', '\'', '\u0001', '\u00f4', '\u0001', 'i', '\u0007', '\u0001', '¦', '\u0001', '\u00d1', '\u0001', '\u000b', '\u0003', '\u0001', 'n', '\u0001', '\u00f9', '\u0001', '\u009c', '\u0001', '\u0080', '\u0001', '\u0084', '\u0001', '\u0082', '\u0001', '\u00cd', '\u0001', '\u00da', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '³', '\u0001', '\u0001', '\u0002', '\u0001', '\u001c', '\u0001', '\u00dc', '\u0001', '\u00cb', '\u0001', '\u0082', '\u0001', '\u0084', '\u0001', '\u008c', '\u0001', 'B', '\u0001', '\0', '\u0001', '4', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '3', '\u0001', '\u00fe', '\u0001', '[', '\u0004', '\u0001', '\u007f', '\u0001', '\u00ec', '\u0001', '/', '\u0001', '\u00d3', '\u0001', '\u009e', '\u0005', '\u0001', '\u0010', '\u0001', '\u00d9', '\u0001', '\u009c', '\u0006', '\u0001', '\u000f', '\u0001', '\u00db', '\u0001', '¥', '\u0004', '\u0001', 'o', '\u0001', '\u00f3', '\u0001', '}', '\u0001', 'a', '\u0001', 'c', '\u0001', 'a', '\u0001', '¸', '\u0001', '\u00dc', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '8', '\u0001', '\u00fd', '\u0001', 'l', '\u0003', '\u0001', '\u001d', '\u0001', '\u00de', '\u0001', '¹', '\u0001', 'a', '\u0001', 'c', '\u0001', 'h', '\u0001', '1', '\u0001', '\0', '\u0001', '8', '\u0001', '\u00f8', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '~', '\u0001', '\u00ed', '\u0001', '5', '\u0001', '\u00d2', '\u0001', '\u0098', '\u0005', '\u0001', '\u000f', '\u0001', '\u00d5', '\u0001', '¢', '\u0006', '\u0001', 'U', '\u0001', '\u00fe', '\u0001', 'P', '\u0004', '\u0001', 'r', '\u0001', '\u00e8', '\u0001', ' ', '\u0003', '\u0001', '\u0086', '\u0001', '\u00e1', '\u0001', '\u0011', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\u0083', '\u0001', '\u00e9', '\u0001', ' ', '\u0003', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0084', '\u0005', '\u0001', '6', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', ']', '\u0004', '\u0001', '©', '\u0001', '\u00ce', '\u0001', '\u0011', '\u0001', '¸', '\u0001', '½', '\u0005', '\u0001', ' ', '\u0001', '\u00ec', '\u0001', 'x', '\u0001', '\r', '\u0001', '\u0001', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '\u00c7', '\u0001', '\f', '\u0004', '\u0001', 's', '\u0001', '\u00ef', '\u0001', ',', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e9', '\u0001', '\u0011', '\u0001', '\u0098', '\u0001', '\u00d4', '\u0001', '\u000b', '\u0002', '\u0001', '\u0016', '\u0001', '\u00df', '\u0001', '\u0086', '\u0004', '\u0001', '\u001d', '\u0001', '\u00e5', '\u0001', '\u0088', '\u0005', '\u0001', ':', '\u0001', '\u00fb', '\u0001', 'X', '\u0001', '4', '\u0001', '\u00ff', '\u0001', 'X', '\u0003', '\u0001', 'I', '\u0001', '\u00f6', '\u0001', 'k', '\u0001', '\0', '\u0001', 'S', '\u0001', '\u00e9', '\u0001', 'F', '\u0004', '\u0001', '\u0088', '\u0001', '\u00de', '\u0001', '\u001a', '\u0001', 'J', '\u0001', 'o', '\u0001', '\u001e', '\u0001', '\f', '\u0001', '!', '\u0001', '¨', '\u0001', '\u00dd', '\u0001', '/', '\u0005', '\u0001', 's', '\u0001', '\u00ed', '\u0001', ',', '\u0003', '\u0001', '\u0092', '\u0001', '\u00e7', '\u0001', '\u000e', '\u0001', '\u0097', '\u0001', '\u00cd', '\u0001', '<', '\u0001', '@', '\u0001', '3', '\u0001', '©', '\u0001', '°', '\u0001', '\u000e', '\u0004', '\u0001', '\u001c', '\u0001', '\u00e0', '\u0001', '\u00c5', '\u0001', 'd', '\u0001', 'g', '\u0001', 'g', '\u0001', 'l', '\u0001', '8', '\u0001', '5', '\u0001', '\u00f9', '\u0001', 'X', '\u0001', '3', '\u0001', '\u00fa', '\u0001', '¢', '\u0001', 'b', '\u0001', 'e', '\u0001', '\u0086', '\u0001', '\u00c8', '\u0001', '\u007f', '\u0001', '\u0003', '\u0001', '\0', '\u0001', '\u0003', '\u0001', 'j', '\u0001', '½', '\u0001', 'k', '\u0001', '@', '\u0001', 'I', '\u0001', '\u0088', '\u0001', '³', '\u0001', '=', '\u0001', '\0', '\u0001', '\u000e', '\u0001', 'U', '\u0001', '\u007f', '\u0001', '\u0087', '\u0001', '®', '\u0001', '£', '\u0001', '+', '\u0006', '\u0001', ')', '\u0001', 'U', '\u0001', '\u000e', '\u0003', '\u0001', '3', '\u0001', 'Q', '\u0001', '\u0006', '\u0001', '6', '\u0001', 'E', '\u0001', '\u001f', '\u0001', 'W', '\u0001', 'x', '\u0001', 'j', '\u0001', '\u000e', '\u0005', '\u0001', '\t', '\u0001', 'I', '\u0001', 'd', '\u0001', 'e', '\u0001', 'e', '\u0001', 'f', '\u0001', 'j', '\u0001', ':', '\u0001', '\u0011', '\u0001', 'Y', '\u0001', '!', '\u0001', '\u0010', '\u0001', 'V', '\u0001', 'e', '\u0001', 'd', '\u0001', 'i', '\u0001', 'a', '\u0001', '0', '\u0005', '\u0001', ',', '\u0001', 'e', '\u0001', 'w', '\u0001', 'r', '\u0001', '^', '\u0001', '\u0016', '\u0004', '\u0001', '\u0010', '\u0001', '\"', '\u0001', '\u001e', '\u0015', '\u0001', '\u0002', '&' };
        this.topgamelist = super.app.getParameter("topgamers");
        if (this.topgamelist != null) {
            int i = 0;
            if (this.topgamelist.equals("")) {
                this.topgamelist = null;
            }
            else {
                final StringTokenizer st = new StringTokenizer(this.topgamelist, "*");
                while (st.hasMoreTokens()) {
                    final String s = st.nextToken();
                    final StringTokenizer st2 = new StringTokenizer(s, ",");
                    if (i >= 10) {
                        this.sp("gamer list overflow");
                        break;
                    }
                    this.names[i] = st2.nextToken();
                    this.scores[i] = Integer.parseInt(st2.nextToken().trim());
                    this.levels[i++] = Integer.parseInt(st2.nextToken().trim());
                }
            }
            while (i < 10) {
                this.scores[i] = 0;
                this.levels[i] = 0;
                this.names[i] = "open";
                ++i;
            }
        }
        this.cryptcode = crypt;
        this.tstart = System.currentTimeMillis();
        this.soundp = loadsndsp;
    }
    
    public void buildtimestr() {
        final Date d = new Date();
        this.hrs = d.getHours();
        this.mins = d.getMinutes();
        this.secs = d.getSeconds();
        final String c = (this.secs % 2 == 0) ? ":" : " ";
        this.curt = System.currentTimeMillis();
        if (this.hrs > 12) {
            this.hrs -= 12;
        }
        if (this.hrs == 0) {
            this.hrs = 12;
        }
        if (this.hrs < 10) {
            this.timestr = " " + this.hrs;
        }
        else {
            this.timestr = "" + this.hrs;
        }
        if (this.mins < 10) {
            this.timestr = this.timestr + c + "0" + this.mins + c;
        }
        else {
            this.timestr = this.timestr + c + this.mins + c;
        }
        this.realsecs = this.secs;
        if (this.state == 1) {
            this.secs = (int)((this.curt - this.t_playstart) / 1000L);
        }
    }
    
    public void drawdecals(final Graphics g) {
        this.fb(g);
        this.pr(g, this.rf);
        g.drawImage(this.shisim, this.rf.x + 3, this.rf.y + 6, (ImageObserver)this);
    }
    
    public void drawradar(final Graphics g) {
        final int dx = 2;
        if (this.secsim == null) {
            this.secsim = ((Component)this).createImage(this.re.width, this.re.height);
            final Graphics gv = this.secsim.getGraphics();
            this.fb(gv);
            gv.fillRect(0, 0, this.re.width, this.re.height);
            final int y = this.th;
            gv.setColor(Color.gray);
            for (int i = 0; i < 60; i += 5) {
                final int x = (this.re.width - dx) * i / 60 + dx;
                if (i < 10) {
                    this.zdraws(gv, "0" + i, x, y, 2);
                }
                else {
                    this.zdraws(gv, "" + i, x, y, 2);
                }
            }
        }
        final int critw = this.re.width - dx;
        final int y = this.re.y + this.th;
        g.drawImage(this.secsim, this.re.x, this.re.y, (ImageObserver)this);
        if (this.state == 1) {
            final long dt;
            if ((dt = this.curt - this.t_stchange) < this.dt_start) {
                g.setColor(Color.orange);
                final double v = this.calcval1(dt, this.dt_start, 1);
                final int j = (int)((1.0 - v) * this.realsecs + 0.5);
                final String secstr = (j < 10) ? ("0" + j) : ("" + j);
                this.zdraws(g, secstr, this.re.x + critw * j / 60 + dx, y, 2);
            }
            if (this.curtile >= 0) {
                g.setColor(Color.orange);
                final String secstr2 = (this.curtile < 10) ? ("0" + this.curtile) : ("" + this.curtile);
                this.zdraws(g, secstr2, this.re.x + critw * this.curtile / 60 + dx, y, 2);
            }
            if (this.secs >= 50) {
                g.setColor(Color.red);
            }
            else {
                g.setColor(Color.green);
            }
        }
        else {
            g.setColor(Color.orange);
        }
        if (this.secs <= 59) {
            final String secstr3 = (this.secs < 10) ? ("0" + this.secs) : ("" + this.secs);
            this.zdraws(g, secstr3, this.re.x + critw * this.secs / 60 + dx, y, 2);
            if (this.secs > 55) {
                this.zdraws(g, secstr3, this.re.x - critw * (60 - this.secs) / 60, y, 2);
            }
        }
    }
    
    public void buildgame(final int level) {
        this.secstep = level;
        int secdim = this.secstep;
        final int ydim = this.ra.height / this.secstep;
        int lastyval = -1;
        final float difficulty = 1.0f - (level - this.minlevel) / (float)(this.maxlevel - this.minlevel);
        if (!this.rsinitp) {
            this.rsinitp = true;
            for (int i = 0; i < 61; ++i) {
                this.rs[i] = new Rectangle();
            }
        }
        secdim = Math.max(this.ra.height / ydim, secdim);
        int x = this.ra.width;
        for (int i = 0; i < 61; i += 2) {
            this.xvs[i] = (int)(this.ran.nextFloat() * 4.0f + 0.5f) + 1;
            int yval = (int)(this.ran.nextFloat() * (ydim - 1) + 0.5f);
            if (i == 0) {
                yval = ydim / 2;
            }
            this.yvalo = yval;
            if (i == 2) {
                while (this.yvalo == this.lastyvalo) {
                    this.yvalo = (int)(this.ran.nextFloat() * (ydim - 1) + 0.5f);
                    yval = this.yvalo;
                }
            }
            else if (difficulty > 0.05f) {
                while (yval == lastyval) {
                    yval = (int)(this.ran.nextFloat() * (ydim - 1) + 0.5f);
                }
            }
            this.lastyvalo = this.yvalo;
            final int y = yval * this.ra.height / ydim;
            int w;
            if (difficulty < 0.15f) {
                w = secdim;
            }
            else {
                w = this.xvs[i] * secdim;
            }
            final int h = (yval + 1) * this.ra.height / ydim - y;
            this.rs[i].reshape(x, y, w, h);
            x += w + secdim;
            lastyval = yval;
        }
        this.rs[0].y = this.rstartb.y + this.rstartb.height / 2 - this.rs[0].height / 2;
        for (int i = 1; i < 60; i += 2) {
            final Rectangle r1 = this.rs[i - 1];
            final Rectangle r2 = this.rs[i + 1];
            x = r1.x + r1.width;
            final int w = r2.x - x;
            final int y = Math.min(r1.y, r2.y);
            int h = Math.max(r1.y + r1.height, r2.y + r2.height);
            h -= y;
            this.rs[i] = new Rectangle(x, y, w, h);
        }
        this.x_gamestart = this.ra.width;
        this.x_gameend = this.rs[60].x + this.rs[60].width;
    }
    
    public void drawmaze(final Graphics g) {
        g.getColor();
        g.translate(this.orgx, 0);
        for (int i = 0; i < this.rs.length; ++i) {
            final Rectangle r = this.rs[i];
            this.pr(g, r);
        }
        g.translate(-this.orgx, 0);
    }
    
    public boolean pressedbut(final Graphics g, final String s) {
        final long dt = this.curt - this.t_closedoor;
        if (dt < this.dt_start / 2L) {
            final double v = this.calcval1(dt, this.dt_start / 2L, 4);
            this.rstartb.x = this.rstartb_orig.x - (int)(this.ra.width * (1.0 - v));
        }
        else {
            this.rstartb.x = this.rstartb_orig.x;
        }
        if (this.rstartb.inside(super.mx, super.my)) {
            g.setColor(Color.gray);
            this.prr(g, this.rstartb);
            this.fw(g);
            this.zdraws(g, s, this.rstartb.x + 30, this.rstartb.y + 4, 2);
            g.setColor(Color.white);
            g.setColor(Color.darkGray);
            if (super.mbutton) {
                this.frr(g, this.rstartb);
                return true;
            }
        }
        else {
            if (this.curt % 1000L > 500L) {
                this.fgr(g);
            }
            else {
                g.setColor(Color.lightGray);
            }
            this.prr(g, this.rstartb);
            g.setColor(Color.darkGray);
            this.fw(g);
            this.zdraws(g, s, this.rstartb.x + 30, this.rstartb.y + 4, 2);
            g.setColor(Color.lightGray);
        }
        return false;
    }
    
    public void showstats(final Graphics g) {
        if (this.totalscore > 0) {
            this.fred(g);
            this.zdraws(g, "" + this.totalscore + " L" + this.levelc, this.scoretx, this.scorety, 2);
        }
    }
    
    public void closedoorfinal(final Graphics g, final String s) {
        this.zdraws(g, s, this.cdx - 2, this.cdy, 2);
    }
    
    public void drawmsg(final Graphics g, final String s) {
        this.zdraws(g, s, super.cbx - s.length() * 11 / 2 - 2, super.cby, 2);
    }
    
    public boolean closedoor(final Graphics g, final String s, final Color bgcol, final Color fgcol, final Color topcol, final boolean drawmazep) {
        final long dt;
        if ((dt = this.curt - this.t_stwinchange) < this.dt_start) {
            this.t_winstart = this.curt;
            final double v = this.calcval1(dt, this.dt_start, 4);
            g.setColor(bgcol);
            g.fillRect(0, 0, super.cbw, super.cbh);
            g.translate(this.orgx *= (int)(1.0 - v), 0);
            g.setColor(Color.darkGray);
            this.pr(g, this.ra);
            this.ru.y = this.rbc.y;
            this.ru.height = this.rbc.height;
            this.ru.x = this.ra.width;
            this.ru.width = this.x_gameend - this.ra.width;
            this.ru.x += this.ru.width;
            final int screenw = super.cbw - this.orgx;
            this.ru.width = screenw;
            g.setColor(fgcol);
            for (int i = 0; i < this.rs.length; ++i) {
                final Rectangle r = this.rs[i];
                this.pr(g, r);
            }
            g.translate(-this.orgx, 0);
            g.setColor(topcol);
            final int x = (int)((1.0 - v) * this.rbc.width + 0.5);
            g.fillRect(x + this.rb.x, this.rb.y, this.rbc.width, this.ra.height);
            this.cdx = x + super.cbx - s.length() * 11 / 2;
            this.cdy = super.cby;
            if (drawmazep) {
                this.fdkgr(g);
                this.drawmaze(g);
            }
            this.t_closedoor = this.curt;
            return false;
        }
        g.setColor(topcol);
        this.pr(g, this.rbc);
        this.cdx = super.cbx - s.length() * 11 / 2;
        this.cdy = super.cby;
        this.orgx = 0;
        if (drawmazep) {
            this.fdkgr(g);
            this.drawmaze(g);
        }
        return true;
    }
    
    public void newlevelready() {
        for (int i = 0; i < this.touchedp.length; ++i) {
            this.touchedp[i] = false;
        }
    }
    
    public void musicplay(final int[] song) {
        for (int i = 0; i < this.songf.length; ++i) {
            this.songf[i] = false;
        }
        this.t_song = this.curt;
        this.mysong = song;
    }
    
    public void musicservice() {
        final long dt = this.curt - this.t_song;
        if (this.t_song == -1L) {
            return;
        }
        if (dt < 500 * this.mysong.length) {
            final int n = (int)(dt / 500L);
            if (!this.songf[n]) {
                this.doplay(this.mysong[n]);
                this.songf[n] = true;
            }
        }
        else {
            this.t_song = -1L;
        }
    }
    
    public void doplay(final int c) {
        if (this.soundp) {
            this.snds2[c].play();
        }
    }
    
    public void drawgamefield(final Graphics g) {
        this.musicservice();
        switch (this.state) {
            case 0: {
                g.setColor(Color.darkGray);
                this.pr(g, this.ra);
                this.fb(g);
                this.pr(g, this.rbc);
                g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, (ImageObserver)this);
                if (this.pressedbut(g, "GO")) {
                    this.state = 1;
                    this.t_stchange = this.curt;
                    final int n = -1;
                    this.lasttile = n;
                    this.curtile = n;
                    this.fb(g);
                    this.newlevelready();
                    this.lastmbutton = false;
                    if (this.totalscore == 0) {
                        this.buildgame(this.curlevel);
                    }
                }
                else if (this.totalscore == 0) {
                    this.fb(g);
                    final long dwt = this.curt - this.lastwaitt;
                    if (dwt < this.waitdur) {
                        final int gr = (int)(128.0 * Math.sin(dwt * 3.141592653589793 / this.waitdur));
                        g.setColor(new Color(gr, gr, gr));
                    }
                    else {
                        this.buildgame((int)(this.ran.nextFloat() * (this.maxlevel - this.minlevel)) + this.minlevel);
                        this.lastwaitt = this.curt;
                    }
                    this.drawmaze(g);
                }
                else {
                    this.fdkgr(g);
                    this.drawmaze(g);
                }
                this.showstats(g);
                g.setColor(Color.orange);
                this.drawmsg(g, "START LEVEL " + this.levelc);
                return;
            }
            case 1: {
                boolean faultp = false;
                boolean draggingp = false;
                boolean losep = false;
                this.victoryp = false;
                if (super.mbutton) {
                    if (this.lastmbutton) {
                        this.orgx += super.mx - this.lastmx;
                    }
                    draggingp = true;
                }
                this.lastmx = super.mx;
                this.lastmy = super.my;
                this.lastmbutton = super.mbutton;
                this.fdkgr(g);
                int start = -1;
                int end = -1;
                final int left = -this.orgx;
                final int right = left + super.cbw;
                final int mx2 = super.mx - this.orgx;
                int i = 0;
                int hittile = -1;
                while (i < this.rs.length) {
                    final int x1 = this.rs[i].x;
                    final int x2 = x1 + this.rs[i].width;
                    final int y1 = this.rs[i].y;
                    final int y2 = y1 + this.rs[i].height;
                    if (start == -1 && (x1 >= left || x2 >= left)) {
                        start = i;
                    }
                    if (end == -1 && (x1 >= right || x2 >= right)) {
                        end = i + 1;
                    }
                    if (mx2 >= x1 && mx2 < x2 && super.my >= y1 && super.my < y2) {
                        hittile = i;
                    }
                    ++i;
                }
                if (start == -1) {
                    start = 0;
                }
                if (end == -1) {
                    end = this.rs.length;
                }
                if (end > this.rs.length) {
                    end = this.rs.length;
                }
                if (hittile == -1) {
                    if (this.ra.inside(super.mx - this.orgx, super.my)) {
                        this.curtile = -1;
                    }
                    else if (super.mx - this.orgx > this.x_gameend - this.curlevel) {
                        this.thisscore = 60 - this.secs;
                        this.victoryp = true;
                    }
                    else {
                        this.curtile = -1;
                        faultp = true;
                    }
                }
                else {
                    this.curtile = hittile;
                }
                if (Math.abs(this.curtile - this.lasttile) > 1) {
                    if (this.curtile >= this.lasttile) {
                        boolean okayp = false;
                        if (this.curtile >= 0) {
                            if (this.lasttile < 0) {
                                this.lasttile = 0;
                            }
                            this.r2 = this.rs[this.curtile];
                            if (this.curtile >= 1) {
                                for (i = this.curtile - 1; i >= this.lasttile; --i) {
                                    final Rectangle r = this.rs[i];
                                    if (r.y != this.r2.y) {
                                        okayp = this.touchedp[i];
                                        break;
                                    }
                                    if (this.touchedp[i]) {
                                        okayp = true;
                                        break;
                                    }
                                    this.touchedp[i] = true;
                                }
                                faultp = !okayp;
                            }
                        }
                    }
                }
                else if (this.curtile != this.lasttile) {
                    this.t_curtile = this.curt;
                    if (this.curtile >= 0) {
                        this.doplay(this.curtile);
                    }
                }
                if (this.secs >= 60) {
                    faultp = true;
                }
                if (this.victoryp) {
                    this.sp("You win " + this.curlevel);
                    faultp = false;
                    this.state = 3;
                    this.musicplay(this.song_done);
                    if (this.curlevel == this.minlevel) {
                        this.thisscore = 600;
                    }
                    this.totalscore += this.thisscore;
                    this.t_stwinchange = this.curt;
                }
                this.lasttile = this.curtile;
                g.translate(this.orgx, 0);
                this.fdkgr(g);
                g.fillRect(-this.orgx, 0, this.orgx + this.ra.width, this.ra.height);
                g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, (ImageObserver)this);
                this.ru.y = this.rbc.y;
                this.ru.height = this.rbc.height;
                this.ru.x = this.ra.width;
                this.ru.width = this.x_gameend - this.ra.width;
                if (faultp) {
                    if (draggingp) {
                        this.fgr(g);
                        g.setColor(this.rgray);
                        this.pr(g, this.ru);
                    }
                    else {
                        this.fred(g);
                        this.pr(g, this.ru);
                        losep = true;
                    }
                }
                else if (draggingp) {
                    this.fb(g);
                    this.pr(g, this.ru);
                }
                if (losep) {
                    if (this.nlives == 1) {
                        System.out.println("you lose");
                        this.thisscore = 0;
                        this.musicplay(this.song_end);
                        this.t_stwinchange = this.curt;
                        this.state = 2;
                    }
                    else {
                        this.state = 4;
                        this.t_stwinchange = this.curt;
                        this.musicplay(this.song_fail);
                        --this.nlives;
                    }
                }
                Rectangle r = this.ra;
                this.fdkgr(g);
                this.ru.x += this.ru.width;
                this.ru.width = this.ra.width;
                final int screenw = super.cbw - this.orgx;
                this.ru.width = screenw;
                if (this.highlc == null) {
                    g.setColor(this.grayorange);
                }
                else {
                    g.setColor(this.flashc2[this.highlci]);
                }
                this.pr(g, this.ru);
                this.fdkgr(g);
                for (i = start; i < end; ++i) {
                    r = this.rs[i];
                    if (i == this.curtile) {
                        if (i == this.secs) {
                            if (this.highlc == null) {
                                g.setColor(this.orgrnmix);
                            }
                            else {
                                g.setColor(this.flashc2[this.highlci]);
                            }
                        }
                        else {
                            this.touchedp[i] = true;
                            if (i > 51 && this.curtile <= i) {
                                if (this.highlc == null) {
                                    g.setColor(this.grayorange);
                                }
                                else {
                                    g.setColor(this.flashc2[this.highlci]);
                                }
                                this.t_tile = this.t_curtile;
                            }
                            else if (i % 4 == 3 && this.curtile <= i) {
                                if (this.highlc == null) {
                                    g.setColor(this.grayorange);
                                }
                                else {
                                    g.setColor(this.flashc2[this.highlci]);
                                }
                                this.sptile = this.curtile;
                                this.t_tile = this.t_curtile;
                            }
                            else {
                                g.setColor(Color.orange);
                            }
                        }
                        this.pr(g, r);
                        this.fltgr(g);
                        g.drawRect(r.x, r.y, r.width, r.height - 1);
                        this.fdkgr(g);
                    }
                    else if (i == this.secs) {
                        g.setColor(this.ggray);
                        this.pr(g, r);
                        this.fdkgr(g);
                    }
                    else {
                        if (i > 51) {
                            if (this.curtile < i) {
                                g.setColor(this.grys[i - 52]);
                            }
                            else {
                                this.fdkgr(g);
                            }
                            this.pr(g, r);
                        }
                        else if (i % 4 == 3 && this.curtile < i) {
                            g.setColor(Color.gray);
                            this.pr(g, r);
                        }
                        else {
                            this.pr(g, r);
                        }
                        this.fltgr(g);
                        g.drawRect(r.x, r.y, r.width, r.height - 1);
                        this.fdkgr(g);
                    }
                }
                this.fred(g);
                this.zdraws(g, "" + (60 - this.secs), this.scorex = r.x + r.width + 3, this.scorey = r.y + (this.secstep - 14) / 2, 2);
                g.translate(-this.orgx, 0);
                final long dt;
                if ((dt = this.curt - this.t_stchange) < this.dt_start) {
                    this.fb(g);
                    this.t_playstart = this.curt;
                    final double v = this.calcval1(dt, this.dt_start, 4);
                    final int w = (int)(this.rbc.width * (1.0 - v) + 0.5);
                    g.fillRect(this.rbc.x + this.rbc.width - w, this.rbc.y, w, this.rbc.height);
                    final int val = (int)((1.0 - v) * 64.0 + 64.0);
                    g.setColor(new Color(val, val, val));
                    final int xw = (int)(v * this.ra.width * 2.0);
                    this.prr(g, this.rstartb);
                    this.fw(g);
                    this.zdraws(g, "GO", this.rstartb.x + 30 - xw, this.rstartb.y + 4, 2);
                }
                else if (this.t_stchange > 0L) {
                    this.t_stchange = 0L;
                    this.t_playstart = this.curt;
                }
                this.showstats(g);
                return;
            }
            case 3: {
                String s = "CLEAR LEVEL " + this.levelc;
                this.musicservice();
                if (this.curlevel == this.minlevel) {
                    s = "FINISH ALL BONUS " + this.thisscore;
                }
                g.setColor(Color.darkGray);
                this.pr(g, this.rac);
                this.closedoor(g, s, Color.white, Color.darkGray, Color.black, false);
                this.fred(g);
                final long dt;
                if ((dt = this.curt - this.t_winstart) < this.dt_start * 3L) {
                    final double v2 = this.calcval1(dt, this.dt_start * 3L, 4);
                    final int dscore = (int)((1.0 - v2) * this.thisscore + 0.5);
                    this.zdraws(g, "" + (this.totalscore - dscore) + " L" + this.levelc, this.scoretx, this.scorety, 2);
                    g.setColor(this.blend(Color.red, Color.black, (float)(1.0 - v2)));
                    this.zdraws(g, "" + dscore, super.cbw - 48, this.scorey, 2);
                }
                else {
                    this.zdraws(g, "" + this.totalscore, this.scoretx, this.scorety, 2);
                    this.state = 0;
                    this.orgx = 0;
                    ++this.levelc;
                    this.t_closedoor = this.curt;
                    if (this.curlevel == this.minlevel) {
                        this.curlevel = this.maxlevel;
                        this.levelc = 1;
                    }
                    else {
                        this.curlevel -= this.decrlevel;
                    }
                    this.buildgame(this.curlevel);
                }
                g.setColor(Color.orange);
                this.closedoorfinal(g, s);
                return;
            }
            case 4: {
                final String s = "" + this.nlives + " MORE";
                g.setColor(Color.darkGray);
                this.pr(g, this.rac);
                g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, (ImageObserver)this);
                if (this.closedoor(g, s, Color.lightGray, Color.darkGray, Color.black, true)) {
                    this.fdkgr(g);
                    this.drawmaze(g);
                    if (this.pressedbut(g, "GO")) {
                        this.orgx = 0;
                        this.state = 1;
                        this.t_stchange = this.curt;
                        final int n2 = -1;
                        this.lasttile = n2;
                        this.curtile = n2;
                        this.newlevelready();
                        this.lastmbutton = false;
                    }
                }
                g.setColor(Color.orange);
                this.closedoorfinal(g, s);
                this.showstats(g);
                return;
            }
            case 2: {
                this.closedoor(g, "GAME OVER", Color.black, Color.darkGray, Color.black, false);
                this.fb(g);
                this.pr(g, this.ra);
                this.fred(g);
                g.drawImage(this.jmim, 3, this.ra.height - this.jmimw - 3, (ImageObserver)this);
                final long dt;
                if ((dt = this.curt - this.t_winstart) < this.dt_start * 3L) {
                    final double v3 = this.calcval1(dt, this.dt_start * 3L, 4);
                    this.zdraws(g, "" + this.totalscore + " L" + this.levelc, this.scoretx, this.scorety, 2);
                    g.setColor(this.blend(Color.black, Color.red, (float)(1.0 - v3)));
                }
                else {
                    this.fred(g);
                    this.zdraws(g, "" + this.totalscore + " L" + this.levelc, this.scoretx, this.scorety, 2);
                }
                g.setColor(Color.orange);
                this.closedoorfinal(g, "GAME OVER");
                return;
            }
            default: {
                this.fb(g);
                this.br(g, this.rac);
            }
        }
    }
    
    public void dorestart() {
        this.orgx = 0;
        this.restartp = true;
    }
    
    public void drawtime(final Graphics g) {
        this.fb(g);
        this.pr(g, this.rd);
        this.fred(g);
        g.setColor(Color.orange);
        this.zdraws(g, this.timestr, 2, this.rd.y + this.th, 2);
    }
    
    public void drawgamerlist(final Graphics g) {
        this.fdkgr(g);
        this.pr(g, super.cb);
        g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, (ImageObserver)this);
        this.fw(g);
        final int cr = super.cbh / 14;
        final int x = super.cbx;
        int y = (super.cbh - cr * 10) / 2;
        g.setFont(this.f);
        for (int i = 0; i < 10; ++i) {
            final int offx = (this.secs - (9 - i) * 6) * super.cbw / 60;
            this.fred(g);
            final String s = "L" + this.levels[i] + " " + this.scores[i];
            this.zdraws(g, s, offx + x, y - 7, 1);
            this.zdraws(g, s, offx + x - super.cbw, y - 7, 1);
            this.zdraws(g, s, offx + x + super.cbw, y - 7, 1);
            this.fw(g);
            final int dx = g.getFontMetrics().stringWidth(this.names[i]);
            g.drawString(this.names[i], offx + x - 8 - dx, y);
            g.drawString(this.names[i], offx + x - 8 - dx - super.cbw, y);
            g.drawString(this.names[i], offx + x - 8 - dx + super.cbw, y);
            g.setColor(Color.orange);
            this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16, y - 7, 2);
            this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 - super.cbw, y - 7, 2);
            this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 + super.cbw, y - 7, 2);
            y += cr;
        }
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        if (super.offg == null) {
            return;
        }
        if (this.newsoundp) {
            this.newsoundp = false;
            if (!this.soundp) {
                gv.setColor(Color.white);
                gv.fillRect(0, 0, super.cbw, super.cbh);
                return;
            }
            if (!this.sndloadedp) {
                gv.setColor(Color.white);
                gv.fillRect(0, 0, super.cbw, super.cbh);
                gv.setColor(Color.darkGray);
                gv.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
                final String s = "Loading sounds ...";
                gv.drawString(s, super.cbx - gv.getFontMetrics().stringWidth(s) / 2, super.cby);
                this.loadsnds(gv);
            }
            this.musicplay(this.song_sound);
        }
        if (this.restartp) {
            this.state = 0;
            this.totalscore = 0;
            this.thisscore = 0;
            this.levelc = 1;
            this.curlevel = this.maxlevel;
            this.restartp = false;
            this.nlives = this.maxlives;
        }
        this.buildtimestr();
        final long dt = this.curt - this.t_tile;
        if (dt <= 250L) {
            final Color[] flashc = this.flashc;
            final int highlci = (int)(dt / 25L);
            this.highlci = highlci;
            this.highlc = flashc[highlci];
            this.fw(g);
        }
        else {
            this.highlc = null;
            this.fw(g);
        }
        this.pr(g, super.cb);
        if (this.topgamelist != null) {
            this.drawgamerlist(g);
        }
        else {
            this.drawgamefield(g);
        }
        this.drawradar(g);
        this.drawtime(g);
        this.drawdecals(g);
        g.setColor(Color.gray);
        g.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
        gv.drawImage(super.im, 0, 0, (ImageObserver)this);
    }
    
    public int posbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public String convert_from_rlelikecompressed_eps(final char[] c) {
        final int len = c.length;
        String s = "";
        int i = 0;
        while (i != len) {
            final int nk = this.posbyte((byte)c[i++]);
            if (nk == 1) {
                final int v = this.posbyte((byte)c[i++]);
                if (v < 16) {
                    s += "0";
                }
                s += Integer.toHexString(v);
            }
            else {
                for (int k = 0; k < nk; ++k) {
                    s += "00";
                }
            }
        }
        return s;
    }
    
    public Image image_from_epsstr(final String shisstr, final int shisw, final int shish, final Color c) {
        final Image im = ((Component)this).createImage(shisw, shish);
        final Graphics sg = im.getGraphics();
        sg.setColor(c);
        sg.fillRect(0, 0, shisw, shish);
        for (int k = 0; k < shisw * shish; ++k) {
            final int i = k % shisw;
            final int j = k / shisw;
            final int val = Integer.parseInt(shisstr.substring(k * 2, (k + 1) * 2), 16);
            sg.setColor(new Color(val, val, val));
            sg.drawLine(i, j, i, j);
        }
        return im;
    }
    
    public int[] convert_from_compressedbitschars(final char[] c, final int ilen) {
        final byte[] b = new byte[c.length];
        for (int i = 0; i < c.length; ++i) {
            b[i] = (byte)c[i];
        }
        return this.convert_from_compressedbits(b, ilen);
    }
    
    public int[] convert_from_compressedbits(final byte[] b, final int ilen) {
        final int[] s = new int[ilen];
        final int blen = b.length;
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < blen) {
            final byte curb = b[i];
            for (k = 7; k >= 0; --k) {
                if ((curb & 1 << k) != 0x0) {
                    s[j] = 1;
                }
                else {
                    s[j] = 0;
                }
                if (++j >= ilen) {
                    break;
                }
            }
            ++i;
        }
        for (i = 0; i < ilen; ++i) {}
        return s;
    }
    
    public void zdraws(final Graphics g, final String s, final int x, final int y, final int b) {
        for (int len = s.length(), i = 0; i < len; ++i) {
            this.zdrawc(g, x + 6 * b * i, y, s.charAt(i), b);
        }
    }
    
    public void zdrawc(final Graphics g, final int x, final int y, final char c, final int b) {
        int ss;
        int s = ss = (c - '0') * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        for (int j = 0; j < 7; ++j) {
            int xx = x;
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx + 1, yy);
                }
                xx += b;
                ++s;
            }
            yy += b;
            ss += 215;
        }
    }
}

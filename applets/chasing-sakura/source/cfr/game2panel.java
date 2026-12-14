/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  IdlePanel3
 */
import java.applet.Applet;
import java.applet.AudioClip;
import java.awt.Color;
import java.awt.Component;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.ImageObserver;
import java.util.Date;
import java.util.Random;
import java.util.StringTokenizer;

class game2panel
extends IdlePanel3 {
    long curt;
    long tstart;
    Random ran = new Random();
    final int startgranularity = 18;
    int maxspeed = 10;
    int[] dxtable;
    int[] dytable;
    int totalscore;
    int maxlives;
    int nlives = this.maxlives = 3;
    int thisscore;
    int levelc = 1;
    boolean nigorop = false;
    boolean sndmixp = false;
    int winstep = 2;
    Image backim;
    Image backimcp;
    Graphics backimcpg;
    Color[] pinks = new Color[24];
    final int sw = 5;
    final int sh = 7;
    int posc;
    int[] posarrx = new int[120];
    int[] posarry = new int[120];
    int[] postargx = new int[120];
    int[] postargy = new int[120];
    int[] posarrdeg = new int[120];
    int[] postargdeg = new int[120];
    Color[] posarrcol = new Color[120];
    Color[] postargcol = new Color[120];
    int possz;
    Color curscol;
    Color dkbabyblue;
    Color ltbabyblue;
    Color babyblue;
    boolean[] poshitp = new boolean[120];
    long[] poshitt = new long[120];
    Color[] poshitcol = new Color[120];
    boolean[] posdonep = new boolean[120];
    int catchrad;
    long lastupdatet;
    int[] dx = new int[120];
    int[] dy = new int[120];
    int keyd;
    int[] sakurarr = new int[]{0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 1, 0, 1, 0};
    float[] srs = new float[35];
    double[] sang = new double[35];
    float[] cos = new float[360];
    float[] sin = new float[360];
    boolean csinitp = false;
    Graphics backimg;
    int[] xs = new int[5];
    int[] ys = new int[5];
    String sakura = "c1 c1 d1 c1 c1 d1 c1 d1 d1# d1 c1 d1 c1 g0# g0 d0# g0 g0# g0 g0 d0# d0 c1 d1 d1# d1 c1 d1 c1 g0# g0 d0# g0 g0# g0 g0 d0# d0 c1 c1 d1 c1 c1 d1 d0 d0# g0 g0# c1 d1 c1 g0# g0";
    int[] sakurasong;
    int sakurasonglen;
    int[][] qsx = new int[360][4];
    int[][] qsy = new int[360][4];
    long gamestartt;
    int nhit;
    int scoreindx = -100;
    int scoreindy = -100;
    int scoreindtexty = -100;
    final long timestep = 100L;
    AudioClip sp2snd;
    long sp2sndt;
    int granularity = 18;
    int[] backrads;
    Color[] backcols;
    int[] webcolhexarr = new int[]{0xFFFFFF, 0xFFFFCE, 0xFFFF9C, 0xFFFF63, 0xFFFF31, 0xFFFF00, 0xFFCEFF, 0xFFCECE, 16764572, 16764515, 16764465, 16764416, 0xFF9CFF, 16751822, 0xFF9C9C, 16751715, 16751665, 16751616, 0xFF63FF, 16737230, 16737180, 0xFF6363, 16737073, 16737024, 0xFF31FF, 16724430, 16724380, 16724323, 0xFF3131, 16724224, 0xFF00FF, 16711886, 16711836, 16711779, 16711729, 0xFF0000, 0xCEFFFF, 0xCEFFCE, 13565852, 13565795, 13565745, 13565696, 0xCECEFF, 0xCECECE, 0xCECE9C, 13553251, 13553201, 0xCECE00, 13540607, 0xCE9CCE, 0xCE9C9C, 13540451, 13540401, 13540352, 13526015, 13525966, 13525916, 13525859, 13525809, 13525760, 13513215, 13513166, 13513116, 13513059, 13513009, 13512960, 13500671, 0xCE00CE, 13500572, 13500515, 13500465, 0xCE0000, 0x9CFFFF, 10289102, 0x9CFF9C, 10288995, 10288945, 10288896, 10276607, 0x9CCECE, 0x9CCE9C, 10276451, 10276401, 10276352, 0x9C9CFF, 0x9C9CCE, 0x9C9C9C, 10263651, 10263601, 0x9C9C00, 10249215, 10249166, 10249116, 10249059, 10249009, 10248960, 10236415, 10236366, 10236316, 10236259, 10236209, 10236160, 10223871, 10223822, 0x9C009C, 10223715, 10223665, 0x9C0000, 0x63FFFF, 6553550, 6553500, 0x63FF63, 6553393, 6553344, 6541055, 6541006, 6540956, 6540899, 6540849, 6540800, 6528255, 6528206, 6528156, 6528099, 6528049, 6528000, 0x6363FF, 6513614, 6513564, 0x636363, 0x636331, 0x636300, 6500863, 6500814, 6500764, 0x633163, 0x633131, 6500608, 6488319, 6488270, 6488220, 0x630063, 6488113, 0x630000, 0x31FFFF, 3276750, 3276700, 3276643, 0x31FF31, 3276544, 3264255, 3264206, 3264156, 3264099, 3264049, 3264000, 3251455, 3251406, 3251356, 3251299, 3251249, 3251200, 3236863, 3236814, 3236764, 0x316363, 0x316331, 3236608, 0x3131FF, 3224014, 3223964, 0x313163, 0x313131, 0x313100, 3211519, 3211470, 3211420, 3211363, 0x310031, 0x310000, 65535, 65486, 65436, 65379, 65329, 65280, 52991, 52942, 52892, 52835, 52785, 52736, 40191, 40142, 40092, 40035, 39985, 39936, 25599, 25550, 25500, 25443, 25393, 25344, 12799, 12750, 12700, 12643, 12593, 12544, 255, 206, 156, 99, 49, 0};
    Color[] webcol = new Color[216];
    int[] webpinks = new int[]{6, 12, 30, 24, 18, 19, 20, 32, 33, 13, 14, 25, 26, 7};
    int[] webblues = new int[]{162, 163, 198, 199};
    final int st_IDLE = 0;
    final int st_PLAY = 1;
    final int st_CONT = 2;
    final int st_GAMEOVER = 3;
    final int st_TIMEOUT = 4;
    final int st_WIN = 5;
    final int st_SHOWSCORES = 6;
    int state;
    Rectangle butr = new Rectangle();
    long statecht;
    boolean statejustchangedp = false;
    String scorestr = "";
    int scoreposx;
    Font f = new Font("System", 0, 12);
    String topgamelist;
    final int maxtgl = 10;
    int[] scores = new int[10];
    int[] levels = new int[10];
    String[] names = new String[10];
    int shisw = 65;
    int shish = 12;
    Image shisim;
    int jmimw = 52;
    int jmimh = 10;
    char[] jmarr = new char[]{'\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000'};
    Image jmim;
    Image jmim2;
    char[] shischars = new char[]{'\n', '\u0001', 'O', '\u0001', '\u0086', '\u0001', 'v', '\u0001', '`', '\u0001', '!', ':', '\u0001', '\u0004', '\u0001', '\u0090', '\u0001', '\u00d0', '\u0001', 'U', '\u0001', '!', '\u0001', 'Y', '\u0001', 'x', '\u0001', '\r', '\u0003', '\u0001', '&', '\u0001', ';', '\u0001', '\u0006', '\u0001', '(', '\u0001', '9', '\u0001', '\u0003', '\u0006', '\u0001', '\u001f', '\u0001', 'd', '\u0001', ']', '\u0001', '\u001f', '\u0001', '7', '\u0001', 'P', '\u0001', 'R', '\u0001', 'R', '\u0001', 'S', '\u0001', 'V', '\u0001', '0', '\u0001', '\t', '\u0001', 'B', '\u0001', '\u0017', '\u0001', '\r', '\u0001', 'B', '\u0001', 'P', '\u0001', 'R', '\u0001', 'N', '\u0001', 'A', '\u0001', '\u0015', '\u0005', '\u0001', '\u001c', '\u0001', 'V', '\u0001', 'o', '\u0001', 'g', '\u0001', 'F', '\u0001', '\b', '\n', '\u0001', 'r', '\u0001', '\u00ee', '\u0001', '7', '\u0002', '\u0001', 'i', '\u0001', '\u00e1', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e0', '\u0001', '\u0013', '\u0001', '\u0097', '\u0001', '\u00cc', '\u0001', '\f', '\u0005', '\u0001', '?', '\u0001', '\u00bb', '\u0001', 'p', '\u0001', '<', '\u0001', '4', '\u0001', '\u00d6', '\u0001', '\u00c9', '\u0001', 'u', '\u0001', 'w', '\u0001', 'x', '\u0001', '~', '\u0001', 'D', '\u0001', '6', '\u0001', '\u00f5', '\u0001', 'T', '\u0001', '2', '\u0001', '\u00f6', '\u0001', '\u00ab', '\u0001', 's', '\u0001', '}', '\u0001', '\u0098', '\u0001', '\u00b9', '\u0001', '`', '\u0003', '\u0001', 'M', '\u0001', '\u00b9', '\u0001', '\u0087', '\u0001', 'Z', '\u0001', 'a', '\u0001', '\u009e', '\u0001', '\u00ad', '\u0001', '(', '\b', '\u0001', '\u001e', '\u0001', '\u00e7', '\u0001', '\u0093', '\u0003', '\u0001', 'u', '\u0001', '\u00f0', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e6', '\u0001', '\u0011', '\u0001', '\u009a', '\u0001', '\u00d4', '\u0001', '\f', '\u0004', '\u0001', '\u0013', '\u0001', '\u00ce', '\u0001', '\u007f', '\u0002', '\u0001', '\u001b', '\u0001', '\u00e7', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'X', '\u0001', '5', '\u0001', '\u00ff', '\u0001', 'X', '\u0002', '\u0001', '\u0002', '\u0001', 'W', '\u0001', '\u00ec', '\u0001', 'V', '\u0001', '\u0000', '\u0001', ';', '\u0001', '\u00e1', '\u0001', 'Z', '\u0003', '\u0001', '\u0007', '\u0001', '\u00a2', '\u0001', '\u00cb', '\u0001', '\u0013', '\u0007', '\u0001', 'k', '\u0001', '\u00fa', '\u0001', '8', '\u0003', '\u0001', 'r', '\u0001', '\u00ea', '\u0001', '%', '\u0003', '\u0001', '\u0089', '\u0001', '\u00e2', '\u0001', '\u0011', '\u0001', '\u0096', '\u0001', '\u00d1', '\u0001', '\f', '\u0004', '\u0001', 'v', '\u0001', '\u00eb', '\u0001', '\u001e', '\u0002', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'V', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '\u00a7', '\u0001', '\u00c9', '\u0001', '\f', '\u0001', '\u00b0', '\u0001', '\u00c9', '\u0005', '\u0001', '\'', '\u0001', '\u00f4', '\u0001', 'i', '\u0007', '\u0001', '\u00a6', '\u0001', '\u00d1', '\u0001', '\u000b', '\u0003', '\u0001', 'n', '\u0001', '\u00f9', '\u0001', '\u009c', '\u0001', '\u0080', '\u0001', '\u0084', '\u0001', '\u0082', '\u0001', '\u00cd', '\u0001', '\u00da', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '\u00b3', '\u0001', '\u0001', '\u0002', '\u0001', '\u001c', '\u0001', '\u00dc', '\u0001', '\u00cb', '\u0001', '\u0082', '\u0001', '\u0084', '\u0001', '\u008c', '\u0001', 'B', '\u0001', '\u0000', '\u0001', '4', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '3', '\u0001', '\u00fe', '\u0001', '[', '\u0004', '\u0001', '\u007f', '\u0001', '\u00ec', '\u0001', '/', '\u0001', '\u00d3', '\u0001', '\u009e', '\u0005', '\u0001', '\u0010', '\u0001', '\u00d9', '\u0001', '\u009c', '\u0006', '\u0001', '\u000f', '\u0001', '\u00db', '\u0001', '\u00a5', '\u0004', '\u0001', 'o', '\u0001', '\u00f3', '\u0001', '}', '\u0001', 'a', '\u0001', 'c', '\u0001', 'a', '\u0001', '\u00b8', '\u0001', '\u00dc', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '8', '\u0001', '\u00fd', '\u0001', 'l', '\u0003', '\u0001', '\u001d', '\u0001', '\u00de', '\u0001', '\u00b9', '\u0001', 'a', '\u0001', 'c', '\u0001', 'h', '\u0001', '1', '\u0001', '\u0000', '\u0001', '8', '\u0001', '\u00f8', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '~', '\u0001', '\u00ed', '\u0001', '5', '\u0001', '\u00d2', '\u0001', '\u0098', '\u0005', '\u0001', '\u000f', '\u0001', '\u00d5', '\u0001', '\u00a2', '\u0006', '\u0001', 'U', '\u0001', '\u00fe', '\u0001', 'P', '\u0004', '\u0001', 'r', '\u0001', '\u00e8', '\u0001', ' ', '\u0003', '\u0001', '\u0086', '\u0001', '\u00e1', '\u0001', '\u0011', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\u0083', '\u0001', '\u00e9', '\u0001', ' ', '\u0003', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0084', '\u0005', '\u0001', '6', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', ']', '\u0004', '\u0001', '\u00a9', '\u0001', '\u00ce', '\u0001', '\u0011', '\u0001', '\u00b8', '\u0001', '\u00bd', '\u0005', '\u0001', ' ', '\u0001', '\u00ec', '\u0001', 'x', '\u0001', '\r', '\u0001', '\u0001', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '\u00c7', '\u0001', '\f', '\u0004', '\u0001', 's', '\u0001', '\u00ef', '\u0001', ',', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e9', '\u0001', '\u0011', '\u0001', '\u0098', '\u0001', '\u00d4', '\u0001', '\u000b', '\u0002', '\u0001', '\u0016', '\u0001', '\u00df', '\u0001', '\u0086', '\u0004', '\u0001', '\u001d', '\u0001', '\u00e5', '\u0001', '\u0088', '\u0005', '\u0001', ':', '\u0001', '\u00fb', '\u0001', 'X', '\u0001', '4', '\u0001', '\u00ff', '\u0001', 'X', '\u0003', '\u0001', 'I', '\u0001', '\u00f6', '\u0001', 'k', '\u0001', '\u0000', '\u0001', 'S', '\u0001', '\u00e9', '\u0001', 'F', '\u0004', '\u0001', '\u0088', '\u0001', '\u00de', '\u0001', '\u001a', '\u0001', 'J', '\u0001', 'o', '\u0001', '\u001e', '\u0001', '\f', '\u0001', '!', '\u0001', '\u00a8', '\u0001', '\u00dd', '\u0001', '/', '\u0005', '\u0001', 's', '\u0001', '\u00ed', '\u0001', ',', '\u0003', '\u0001', '\u0092', '\u0001', '\u00e7', '\u0001', '\u000e', '\u0001', '\u0097', '\u0001', '\u00cd', '\u0001', '<', '\u0001', '@', '\u0001', '3', '\u0001', '\u00a9', '\u0001', '\u00b0', '\u0001', '\u000e', '\u0004', '\u0001', '\u001c', '\u0001', '\u00e0', '\u0001', '\u00c5', '\u0001', 'd', '\u0001', 'g', '\u0001', 'g', '\u0001', 'l', '\u0001', '8', '\u0001', '5', '\u0001', '\u00f9', '\u0001', 'X', '\u0001', '3', '\u0001', '\u00fa', '\u0001', '\u00a2', '\u0001', 'b', '\u0001', 'e', '\u0001', '\u0086', '\u0001', '\u00c8', '\u0001', '\u007f', '\u0001', '\u0003', '\u0001', '\u0000', '\u0001', '\u0003', '\u0001', 'j', '\u0001', '\u00bd', '\u0001', 'k', '\u0001', '@', '\u0001', 'I', '\u0001', '\u0088', '\u0001', '\u00b3', '\u0001', '=', '\u0001', '\u0000', '\u0001', '\u000e', '\u0001', 'U', '\u0001', '\u007f', '\u0001', '\u0087', '\u0001', '\u00ae', '\u0001', '\u00a3', '\u0001', '+', '\u0006', '\u0001', ')', '\u0001', 'U', '\u0001', '\u000e', '\u0003', '\u0001', '3', '\u0001', 'Q', '\u0001', '\u0006', '\u0001', '6', '\u0001', 'E', '\u0001', '\u001f', '\u0001', 'W', '\u0001', 'x', '\u0001', 'j', '\u0001', '\u000e', '\u0005', '\u0001', '\t', '\u0001', 'I', '\u0001', 'd', '\u0001', 'e', '\u0001', 'e', '\u0001', 'f', '\u0001', 'j', '\u0001', ':', '\u0001', '\u0011', '\u0001', 'Y', '\u0001', '!', '\u0001', '\u0010', '\u0001', 'V', '\u0001', 'e', '\u0001', 'd', '\u0001', 'i', '\u0001', 'a', '\u0001', '0', '\u0005', '\u0001', ',', '\u0001', 'e', '\u0001', 'w', '\u0001', 'r', '\u0001', '^', '\u0001', '\u0016', '\u0004', '\u0001', '\u0010', '\u0001', '\"', '\u0001', '\u001e', '\u0015', '\u0001', '\u0002', '&'};
    int cryptcode;
    int hrs;
    int mins;
    int secs;
    int realsecs;
    String timestr;
    AudioClip[] snds = new AudioClip[37];
    AudioClip[] snds2 = new AudioClip[64];
    boolean soundp = false;
    boolean sndloadedp = false;
    boolean newsoundp = true;
    int[] sndsubset = new int[]{18, 20, 21, 14, 13, 9, 8};
    boolean sndsubsetp = true;
    int th = 5;
    boolean[] songf = new boolean[64];
    long t_song = -1L;
    int[] song_done = new int[]{61, 61};
    int[] song_fail = new int[]{2, 1, 0};
    int[] song_end = new int[]{11, 7, 3};
    int[] song_sound = new int[]{13, 9, 8};
    int[] mysong;
    boolean restartp = false;
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    char[] ffchars = new char[]{'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\u0000', '\u0000', '\u000e', 's', '\u00bc', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '\u00bc', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '\u00a8', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\u0000', '\t', '\u00f2', '\u0007', '\u00b1', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '\u00a2', '\u0000', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '\u00a3', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '\u00bc', '\u0000', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '\u00ab', 'j', '$', '\u001c', '/', '\u00b8', 'N', 'q', '\u001c', '\u00e0', '\u0000', '\u0000', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '\u00a2', 'G', 'G', '\u00f1', '\u008b', '\u00a0', '\u00f8', '\u00b8', '\u008e', '$', 'b', 'O', '\u0080'};
    final int ww = 215;
    final int hh = 7;

    public boolean keyDown(Event ev, int key) {
        return true;
    }

    public void parsesong() {
        int cnt = 0;
        int[] v = new int[]{0, 2, 3, 5, 7, 8, 10};
        StringTokenizer st = new StringTokenizer(this.sakura, " ");
        while (st.hasMoreTokens()) {
            st.nextToken();
            ++cnt;
        }
        st = new StringTokenizer(this.sakura, " ");
        int[] arr = new int[cnt];
        this.sakurasonglen = cnt;
        int i = 0;
        while (st.hasMoreTokens()) {
            String s = st.nextToken();
            int lev = Integer.parseInt("" + s.charAt(1));
            int num = v[s.charAt(0) - 97] + lev * 12;
            if (s.length() > 2) {
                ++num;
            }
            arr[i++] = num + 3;
        }
        this.sakurasong = arr;
    }

    public void sp(String s) {
        System.out.println(s);
    }

    public void foo(int[] a) {
        int i = 0;
        while (i < a.length) {
            this.sp(i + ":" + " " + a[i]);
            ++i;
        }
    }

    public void dolevelinits() {
        int cutoff = 5;
        this.maxspeed = this.levelc < cutoff ? 10 : 10 + (int)((float)(this.levelc + 1 - cutoff) * 1.5f + 0.5f);
        int spd = this.maxspeed;
        this.dxtable = new int[this.maxspeed * 2 + 2];
        this.dytable = new int[this.maxspeed * 2 + 2];
        int lospd = (int)((float)spd * 0.25f + 0.5f);
        int i = 0;
        while (i < 120) {
            int dxi = (int)(this.ran.nextFloat() * (float)(spd - 1 - lospd) + 1.0f + (float)lospd) * (this.ran.nextFloat() > 0.5f ? 1 : -1);
            int dyi = (int)(this.ran.nextFloat() * (float)(spd - 1 - lospd) + 1.0f + (float)lospd) * (this.ran.nextFloat() > 0.5f ? 1 : -1);
            this.dx[i] = dxi;
            this.dy[i] = dyi;
            ++i;
        }
    }

    public Color gray(float val) {
        int g = (int)(val * 255.0f);
        Color c = new Color(g, g, g);
        return c;
    }

    public void dogameinits() {
        double y;
        double x;
        double[] angs = new double[]{0.7853981633974483, 2.356194490192345, 3.9269908169872414, 5.497787143782138};
        int dim = 50;
        this.parsesong();
        double rdim = Math.sqrt(2.0) * (double)dim;
        int i = 0;
        while (i < 360) {
            double off = Math.PI * 2 * (double)i / 360.0;
            int j = 0;
            while (j < 4) {
                double a = off + angs[j];
                x = rdim * Math.cos(a);
                y = rdim * Math.sin(a);
                this.qsx[i][j] = (int)(0.5 + x);
                this.qsy[i][j] = (int)(0.5 + y);
                ++j;
            }
            ++i;
        }
        i = 0;
        while (i < 24) {
            this.pinks[i] = this.nigorop ? this.webcol[this.webpinks[i % this.webpinks.length]] : this.blend(this.blend(Color.red, Color.pink, 0.25f), Color.white, this.ran.nextFloat() * 0.4f + 0.6f);
            ++i;
        }
        x = -2.0;
        y = 2.0;
        i = 0;
        while (i < 35) {
            if (this.sakurarr[i] == 1) {
                this.srs[i] = (float)Math.sqrt(x * x + y * y);
                this.sang[i] = Math.atan2(y, x);
            }
            x += 1.0;
            if (++i % 5 != 0) continue;
            y += 1.0;
            x = -2.0;
        }
    }

    public void drawrotrect(Graphics g, int x, int y, int sz, int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        int i = 0;
        while (i < 4) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
            ++i;
        }
        g.fillPolygon(this.xs, this.ys, 4);
    }

    public void drawrotrectoutline(Graphics g, int x, int y, int sz, int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        int i = 0;
        while (i < 4) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
            ++i;
        }
        this.xs[i] = this.xs[0];
        this.ys[i] = this.ys[0];
        g.drawPolygon(this.xs, this.ys, 5);
    }

    public void drawcurs2(Graphics g, int x, int y, int sz, int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        int i = 0;
        while (i < 4) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
            ++i;
        }
        g.drawLine(this.xs[0], this.ys[0], this.xs[2], this.ys[2]);
        g.drawLine(this.xs[1], this.ys[1], this.xs[3], this.ys[3]);
    }

    public void drawcurs(Graphics g, int x, int y, int sz, int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        int i = 0;
        while (i < 4) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
            g.drawLine(this.xs[i], this.ys[i], this.xs[i], this.ys[i]);
            ++i;
        }
    }

    public void sndplay2(int n) {
        if (!this.sndloadedp) {
            return;
        }
        if (!this.soundp) {
            return;
        }
        if (this.sndmixp) {
            this.snds[n].play();
            return;
        }
        if (this.sp2snd != null && this.curt - this.sp2sndt < 500L) {
            this.sp2snd.stop();
        }
        this.sp2snd = this.snds[n];
        this.sp2snd.play();
        this.sp2sndt = this.curt;
    }

    public void drawpets(Graphics g, int sz) {
        long dt;
        long gamedt = this.curt - this.gamestartt;
        boolean hitp = false;
        int hitrot = 0;
        long stepdt = this.curt - this.lastupdatet;
        float sc = (float)stepdt / 100.0f;
        int i = 0;
        while (i < this.maxspeed * 2 + 2) {
            long sp = i - this.maxspeed;
            this.dxtable[i] = (int)(sp * stepdt / 100L);
            this.dytable[i] = (int)(sp * stepdt / 100L);
            ++i;
        }
        i = 0;
        while (i < 120) {
            if (this.poshitp[i]) {
                dt = this.curt - this.poshitt[i];
                if (dt < 500L) {
                    this.backimg.setColor(this.blend(this.poshitcol[i], this.curscol, (float)dt / 500.0f));
                    this.drawrotrect(this.backimg, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
                    this.posdonep[i] = false;
                } else if (!this.posdonep[i]) {
                    this.backimg.setColor(this.poshitcol[i]);
                    this.drawrotrect(this.backimg, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
                    this.posdonep[i] = true;
                }
            } else {
                this.posarrdeg[i] = (this.posarrdeg[i] + 4) % 360;
                int px = this.posarrx[i];
                int py = this.posarry[i];
                if ((px += (int)((float)this.dx[i] * sc)) < 0) {
                    px += this.cbw;
                }
                if (px > this.cbw) {
                    px -= this.cbw;
                }
                if ((py += (int)((float)this.dy[i] * sc)) < 0) {
                    py += this.cbh;
                }
                if (py > this.cbh) {
                    py -= this.cbh;
                }
                if (stepdt >= 100L) {
                    this.posarrx[i] = px;
                    this.posarry[i] = py;
                }
                if (px > this.mx - this.catchrad && px < this.mx + this.catchrad && py > this.my - this.catchrad && py < this.my + this.catchrad) {
                    this.poshitp[i] = true;
                    this.poshitt[i] = this.curt;
                    ++this.nhit;
                    hitrot = this.posarrdeg[i];
                    this.posarrx[i] = px;
                    this.posarry[i] = py;
                    hitp = true;
                    this.sndplay2(this.sakurasong[this.keyd++]);
                    if (this.keyd >= this.sakurasonglen) {
                        this.keyd = 0;
                    }
                    if (this.nigorop) {
                        this.poshitcol[i] = this.babyblue;
                        this.backimg.setColor(this.poshitcol[i]);
                    } else {
                        this.poshitcol[i] = this.blend(this.babyblue, this.pinks[i % 24], 0.66f);
                        this.backimg.setColor(this.poshitcol[i]);
                    }
                    this.drawrotrect(this.backimg, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
                }
                g.setColor(this.pinks[i % 24]);
                this.drawrotrect(g, px, py, this.possz, this.posarrdeg[i]);
            }
            ++i;
        }
        if (stepdt >= 100L) {
            this.lastupdatet = this.curt;
        }
        if (hitp) {
            g.setColor(Color.white);
            this.drawrotrect(g, this.mx, this.my, this.possz, (int)(this.curt % 1000L * 360L / 1000L));
        } else {
            g.setColor(this.curscol);
            this.drawrotrect(g, this.mx, this.my, this.possz, (int)(this.curt % 1000L * 360L / 1000L));
        }
        g.setColor(Color.yellow);
        dt = this.curt - this.gamestartt;
        g.fillRect(this.scoreindx, this.scoreindy, 72 * this.nhit / 120, 8);
        if (dt < 500L) {
            g.setColor(this.blend(this.babyblue, Color.red, 1.0f - (float)dt / 500.0f));
            g.drawRect(this.scoreindx, this.scoreindy, 72, 8);
        } else {
            g.setColor(Color.red);
            g.drawRect(this.scoreindx, this.scoreindy, 72, 8);
        }
        int x = this.cbw - 90 + (int)(72L * gamedt / 60000L);
        this.zdraws(g, "" + (60L - gamedt / 1000L), x + 3, this.scoreindtexty, 2);
        g.drawLine(x, 10, x, 32);
    }

    public void buildpetalrot(int x0, int y0, int sz, int deg) {
        int xstart = -sz * 2;
        double shift = (double)deg * Math.PI / 180.0;
        this.catchrad = (int)((double)(sz + 1) * 1.41 * 0.8 + 0.5);
        if (this.catchrad < 1) {
            this.catchrad = 1;
        }
        if (this.possz < 1) {
            this.possz = 0;
        }
        this.possz = (sz *= 2) + 2;
        int i = 0;
        boolean j = false;
        while (i < 35) {
            if (this.sakurarr[i] == 1) {
                int xn = (int)(this.srs[i] * (float)Math.cos(this.sang[i] + shift) * (float)sz + 0.5f);
                int yn = (int)(this.srs[i] * (float)Math.sin(this.sang[i] + shift) * (float)sz + 0.5f);
                this.posarrx[this.posc] = xn + x0;
                this.posarry[this.posc] = yn + y0;
                this.poshitp[this.posc] = false;
                this.posarrdeg[this.posc++] = deg;
            }
            ++i;
        }
    }

    public void drawpetals(Graphics g) {
        int i = 0;
        while (i < 120) {
            g.setColor(this.pinks[i % 24]);
            this.drawrotrect(g, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
            ++i;
        }
    }

    public void servicebackim(Graphics g) {
        g.setColor(this.babyblue);
        g.fillRect(0, 0, this.cbw, this.cbh);
        if (this.backimcp == null) {
            this.backimcp = ((Component)((Object)this)).createImage(this.cbw, this.cbh);
            this.backimcpg = this.backimcp.getGraphics();
        }
        this.backimcpg.drawImage(this.backim, 0, 0, (ImageObserver)((Object)this));
    }

    public void buildwebcols() {
        int i = 0;
        while (i < 216) {
            this.webcol[i] = new Color(this.webcolhexarr[i]);
            ++i;
        }
    }

    public void drawwebcols(Graphics g) {
        int n = 16;
        int dim = this.cbw / n;
        new Font("System", 9, 0);
        int k = 0;
        while (k < 216) {
            int i = k % n;
            int j = k / n;
            g.setColor(this.webcol[k]);
            g.fillRect(i * dim, j * dim, dim, dim);
            g.setColor(Color.black);
            g.drawString("" + k, i * dim - 1, j * dim + dim - 2 - 1);
            g.setColor(Color.white);
            g.drawString("" + k, i * dim, j * dim + dim - 2);
            ++k;
        }
    }

    public void buildbackimsetup() {
        int n = this.cbw / 2 / this.granularity + 1;
        int div = this.cbh / 2 / this.granularity + 1;
        n = this.cbh / 2 / (div * 2);
        int startr = div + (n - 1) * div * 2;
        this.backrads = new int[n];
        this.backcols = new Color[n];
        int j = n - 1;
        while (j >= 0) {
            this.backcols[j] = this.nigorop ? this.webcol[this.webblues[j % this.webblues.length]] : this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, this.ran.nextFloat() * 0.3f + 0.3f);
            this.backrads[j] = startr;
            startr -= div * 2;
            --j;
        }
        this.backcols[0] = this.babyblue;
    }

    public void renderbackim(Graphics g) {
        this.buildbackimsetup();
        int n = this.backrads.length;
        g.setColor(this.babyblue);
        g.fillRect(0, 0, this.cbw, this.cbh);
        int j = n - 1;
        while (j >= 0) {
            g.setColor(this.backcols[j]);
            int startr = this.backrads[j];
            g.fillOval(this.cbx - startr, this.cby - startr, startr * 2, startr * 2);
            --j;
        }
        if (this.backimcp == null) {
            this.backimcp = ((Component)((Object)this)).createImage(this.cbw, this.cbh);
            this.backimcpg = this.backimcp.getGraphics();
        }
        g.drawImage(this.jmim, this.cbw - 16, this.cbh - 56, (ImageObserver)((Object)this));
        this.backimcpg.drawImage(this.backim, 0, 0, (ImageObserver)((Object)this));
    }

    public void statechange(int st) {
        this.statecht = this.curt;
        this.state = st;
        this.statejustchangedp = true;
        this.lastupdatet = this.curt;
    }

    public void buildpetalpositions(int cbx, int cby, int sz, float radoff) {
        int i = 0;
        while (i < 5) {
            int deg = 360 * i / 5 + (int)(45.0 * Math.cos(radoff));
            this.buildpetalrot(cbx, cby, sz, deg %= 360);
            ++i;
        }
    }

    public void warppetals(Graphics g, long dt, long warpdt) {
        dt = warpdt - dt;
        long val1 = dt * dt;
        long val2 = warpdt * warpdt;
        float sc = 1.0f - (float)(dt * dt) / (float)(warpdt * warpdt);
        int i = 0;
        while (i < 120) {
            g.setColor(this.blend(this.postargcol[i], this.posarrcol[i], sc));
            this.drawrotrect(g, this.posarrx[i] + (int)((long)(-this.posarrx[i] + this.postargx[i]) * val1 / val2), this.posarry[i] + (int)((long)(-this.posarry[i] + this.postargy[i]) * val1 / val2), this.possz, this.posarrdeg[i] + (int)((long)(-this.posarrdeg[i] + this.postargdeg[i]) * val1 / val2));
            ++i;
        }
    }

    public void setscore(int newscore) {
        this.totalscore = newscore;
        this.scorestr = this.totalscore + " L" + this.levelc;
        this.scoreposx = this.scoreindx - this.scorestr.length() * 12 - 5;
    }

    public void drawscore(Graphics g) {
        g.setColor(Color.red);
        this.zdraws(g, this.scorestr, this.scoreposx, this.scoreindtexty, 2);
    }

    public void drawlives(Graphics g) {
        String s = this.nlives + " MORE";
        g.setColor(Color.green);
        this.zdraws(g, s, this.scoreindx + 8, this.scoreindtexty, 2);
    }

    public void drawgamefield(Graphics g) {
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        float radoff = (float)Math.cos((double)(this.curt % 3000L) * Math.PI / 3000.0);
        int sz = this.cbw / this.granularity / 2 + 1;
        int ow = 50;
        int oh = 21;
        if (sz < 1) {
            sz = 1;
        }
        if (this.offg == null) {
            return;
        }
        this.curt = System.currentTimeMillis();
        this.buildtimestr();
        if (this.backim == null) {
            this.backim = ((Component)((Object)this)).createImage(this.cbw, this.cbh);
            this.dovanityinits(g);
            this.backimg = this.backim.getGraphics();
            this.renderbackim(this.backimg);
            this.scoreindx = this.cbw - 90;
            this.scoreindy = 10;
            this.scoreindtexty = this.scoreindy + 14;
        }
        g.drawImage(this.backim, 0, 0, (ImageObserver)((Object)this));
        g.drawImage(this.shisim, 8, 9, (ImageObserver)((Object)this));
        if (this.topgamelist != null) {
            this.state = 6;
        }
        this.posc = 0;
        long warpdt = 1000L;
        int dist = this.cbh / 2 + this.possz * 4;
        switch (this.state) {
            case 5: {
                long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    int i = 0;
                    while (i < 120) {
                        this.postargx[i] = this.posarrx[i];
                        this.postargy[i] = this.posarry[i];
                        this.postargdeg[i] = this.posarrdeg[i];
                        double th = Math.atan2(this.posarry[i] - this.cby, this.posarrx[i] - this.cbx);
                        this.posarrx[i] = this.cbx + (int)((double)dist * Math.cos(th));
                        this.posarry[i] = this.cby + (int)((double)dist * Math.sin(th));
                        this.posarrdeg[i] = 0;
                        this.posarrcol[i] = this.poshitcol[i];
                        this.postargcol[i] = this.pinks[i % 24];
                        ++i;
                    }
                    this.backimg.drawImage(this.backimcp, 0, 0, (ImageObserver)((Object)this));
                }
                if (dt < warpdt) {
                    long warpdt2 = warpdt / 2L;
                    if (dt < warpdt2) {
                        long dt2 = warpdt2 - dt;
                        float sc = 1.0f - (float)(dt2 * dt2) / (float)(warpdt2 * warpdt2);
                        int startr = (int)((float)this.backrads[this.backrads.length - 1] * sc + 0.5f);
                        this.backimg.setColor(this.babyblue);
                        this.backimg.fillOval(this.cbx - startr, this.cby - startr, startr * 2, startr * 2);
                    } else {
                        this.backimg.setColor(this.babyblue);
                        int startr = this.backrads[this.backrads.length - 1];
                        this.backimg.fillOval(this.cbx - startr, this.cby - startr, startr * 2, startr * 2);
                    }
                    this.warppetals(g, dt, warpdt);
                } else {
                    this.drawpetals(g);
                    this.granularity += this.winstep;
                    this.renderbackim(this.backimg);
                    this.statechange(4);
                }
                this.drawscore(g);
                break;
            }
            case 4: {
                long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    int i = 0;
                    while (i < 120) {
                        this.postargx[i] = this.posarrx[i];
                        this.postargy[i] = this.posarry[i];
                        this.postargdeg[i] = this.posarrdeg[i];
                        this.posarrcol[i] = this.poshitp[i] ? this.poshitcol[i] : this.pinks[i % 24];
                        this.postargcol[i] = this.pinks[i % 24];
                        ++i;
                    }
                    this.buildpetalpositions(this.cbx, this.cby, sz, (float)(Math.cos((this.statecht + warpdt) % 3000L) * Math.PI / 3000.0));
                    this.backimg.drawImage(this.backimcp, 0, 0, (ImageObserver)((Object)this));
                }
                if (dt < warpdt) {
                    this.warppetals(g, dt, warpdt);
                } else if (this.nlives == 0) {
                    this.statechange(3);
                } else {
                    this.drawpetals(g);
                    this.statechange(2);
                }
                this.drawscore(g);
                break;
            }
            case 1: {
                this.drawpets(g, sz);
                this.statejustchangedp = false;
                if (this.nhit == 120) {
                    this.statechange(5);
                    this.thisscore = 60 - (int)((this.curt - this.gamestartt) / 1000L);
                    ++this.levelc;
                    this.setscore(this.totalscore + this.thisscore);
                } else if (this.curt - this.gamestartt >= 60000L) {
                    --this.nlives;
                    this.backimg.drawImage(this.backimcp, 0, 0, (ImageObserver)((Object)this));
                    this.statechange(4);
                }
                this.drawscore(g);
                break;
            }
            case 0: {
                this.statejustchangedp = false;
                this.buildpetalpositions(this.cbx, this.cby, sz, radoff);
                this.drawpetals(g);
                float amt = (float)(this.curt % 1000L) / 1000.0f;
                if (amt > 0.3f) {
                    g.setColor(this.dkbabyblue);
                } else {
                    g.setColor(this.babyblue);
                }
                this.butr.x = 13;
                this.butr.y = this.cbh - oh - 10;
                this.butr.width = ow;
                this.butr.height = oh - 1;
                g.fillRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
                if (this.butr.inside(this.mx, this.my)) {
                    if (this.nigorop) {
                        g.setColor(Color.white);
                    } else {
                        g.setColor(Color.red);
                    }
                    g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
                    if (this.mbutton) {
                        this.statechange(1);
                        this.nhit = 0;
                        this.gamestartt = this.curt;
                        this.levelc = 1;
                        this.setscore(0);
                        this.nlives = 3;
                        this.dolevelinits();
                    }
                } else {
                    g.setColor(Color.white);
                }
                this.zdraws2(g, "START", this.butr.x + 11, this.butr.y + 6, 1);
                break;
            }
            case 2: {
                this.statejustchangedp = false;
                this.buildpetalpositions(this.cbx, this.cby, sz, radoff);
                this.drawpetals(g);
                float amt = (float)(this.curt % 1000L) / 1000.0f;
                if (amt > 0.3f) {
                    g.setColor(this.dkbabyblue);
                } else {
                    g.setColor(this.babyblue);
                }
                g.fillRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
                if (this.butr.inside(this.mx, this.my)) {
                    if (this.nigorop) {
                        g.setColor(Color.white);
                    } else {
                        g.setColor(Color.red);
                    }
                    g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
                    if (this.mbutton) {
                        this.nhit = 0;
                        this.dolevelinits();
                        this.statechange(1);
                        this.gamestartt = this.curt;
                    }
                } else {
                    g.setColor(Color.white);
                }
                this.zdraws2(g, "CONT", this.butr.x + 11 + 2, this.butr.y + 6, 1);
                if (this.levelc > 1) {
                    this.drawscore(g);
                }
                this.drawlives(g);
                break;
            }
            case 3: {
                this.statejustchangedp = false;
                this.buildpetalpositions(this.cbx, this.cby, sz, radoff);
                this.drawpetals(g);
                this.drawscore(g);
                g.setColor(Color.red);
                if (this.curt % 1000L <= 300L) break;
                this.zdraws(g, "GAME OVER", this.cbx - 55 + 2, this.cby - 5, 2);
                break;
            }
            case 6: {
                int cr = this.cbh / 14;
                int x = this.cbx;
                int y = (this.cbh - cr * 10) / 2;
                g.setFont(this.f);
                int i = 0;
                while (i < 10) {
                    int offx = (this.secs - (9 - i) * 6) * this.cbw / 60;
                    this.fred(g);
                    String s = "L" + this.levels[i] + " " + this.scores[i];
                    this.zdraws(g, s, offx + x, y - 7, 1);
                    this.zdraws(g, s, offx + x - this.cbw, y - 7, 1);
                    this.zdraws(g, s, offx + x + this.cbw, y - 7, 1);
                    g.setColor(Color.blue);
                    int dx = g.getFontMetrics().stringWidth(this.names[i]);
                    g.drawString(this.names[i], offx + x - 8 - dx, y);
                    g.drawString(this.names[i], offx + x - 8 - dx - this.cbw, y);
                    g.drawString(this.names[i], offx + x - 8 - dx + this.cbw, y);
                    g.setColor(this.curscol);
                    this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16, y - 7, 2);
                    this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 - this.cbw, y - 7, 2);
                    this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 + this.cbw, y - 7, 2);
                    y += cr;
                    ++i;
                }
                break;
            }
        }
        if (this.state == 0 || this.state == 2 || this.state == 5 || this.state == 4 || this.state == 6) {
            g.setColor(Color.white);
            this.zdrawsV(g, this.timestr, this.cbw - 40, this.cbh / 2, 4);
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        if (this.newsoundp) {
            this.newsoundp = false;
            if (this.soundp) {
                if (!this.sndloadedp) {
                    gv.setColor(Color.white);
                    gv.fillRect(0, 0, this.cbw, this.cbh);
                    gv.setColor(Color.darkGray);
                    gv.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
                    String s = "Loading sounds ...";
                    gv.drawString(s, this.cbx - gv.getFontMetrics().stringWidth(s) / 2, this.cby);
                    this.loadsnds(gv);
                }
                this.sp("sounds loaded");
                this.musicplay(this.song_sound);
            } else {
                gv.setColor(Color.white);
                gv.fillRect(0, 0, this.cbw, this.cbh);
                return;
            }
        }
        this.musicservice2();
        if (this.restartp) {
            this.state = 0;
            this.totalscore = 0;
            this.thisscore = 0;
            this.levelc = 1;
            this.restartp = false;
            this.nlives = this.maxlives;
            this.renderbackim(this.backimg);
        }
        gv.drawImage(this.im, 0, 0, (ImageObserver)((Object)this));
    }

    public game2panel(Applet a, boolean loadsndsp, int crypt, boolean col256p, boolean hqsoundp) {
        super(a);
        this.nigorop = col256p;
        this.sndmixp = hqsoundp;
        this.sp("flags set: 256colors is " + this.nigorop);
        this.sp("           hqsound is " + hqsoundp);
        if (this.nigorop) {
            this.buildwebcols();
            this.dkbabyblue = this.webcol[176];
            this.ltbabyblue = this.webcol[78];
            this.babyblue = this.webcol[162];
            this.curscol = this.webcol[11];
        } else {
            this.dkbabyblue = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, 0.6f);
            this.ltbabyblue = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, 0.4f);
            this.babyblue = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, 0.45f);
            this.curscol = Color.orange;
        }
        this.dogameinits();
        this.topgamelist = this.app.getParameter("topgamers");
        if (this.topgamelist != null) {
            int i = 0;
            if (this.topgamelist.equals("")) {
                this.topgamelist = null;
            } else {
                StringTokenizer st = new StringTokenizer(this.topgamelist, "*");
                while (st.hasMoreTokens()) {
                    String s = st.nextToken();
                    StringTokenizer st2 = new StringTokenizer(s, ",");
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

    public void dovanityinits(Graphics g) {
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
        this.shisim = this.image_from_epsstr(this.convert_from_rlelikecompressed_eps(this.shischars), this.shisw, this.shish, this.babyblue, Color.white);
        this.jmim = this.makeimV(this.jmarr, this.jmimw, this.jmimh, this.blend(Color.white, this.babyblue, 0.33f), this.babyblue);
    }

    public int getscore() {
        int res = 0;
        int i = 0;
        while (i < 16) {
            if ((this.totalscore & 1 << i) != 0) {
                res |= 1 << i * 2;
            }
            if ((this.cryptcode & 1 << 15 - i) != 0) {
                res |= 1 << i * 2 + 1;
            }
            ++i;
        }
        String s = "";
        int j = 0;
        while (j < 32) {
            s = (res & 1 << 31 - j) != 0 ? "1" + s : "0" + s;
            ++j;
        }
        return res;
    }

    public int getticket() {
        return this.cryptcode;
    }

    public int getlevel() {
        return this.levelc;
    }

    public void buildtimestr() {
        Date d = new Date();
        this.hrs = d.getHours();
        this.mins = d.getMinutes();
        this.secs = d.getSeconds();
        String c = this.secs % 2 == 0 ? ":" : " ";
        this.curt = System.currentTimeMillis();
        if (this.hrs > 12) {
            this.hrs -= 12;
        }
        if (this.hrs == 0) {
            this.hrs = 12;
        }
        this.timestr = this.hrs < 10 ? " " + this.hrs : "" + this.hrs;
        this.timestr = this.mins < 10 ? this.timestr + c + "0" + this.mins + c : this.timestr + c + this.mins + c;
        this.timestr = this.secs < 10 ? this.timestr + "0" + this.secs : this.timestr + this.secs;
        this.realsecs = this.secs;
    }

    public void setsoundp(boolean fl) {
        this.soundp = fl;
    }

    public void togglesnd() {
        this.newsoundp = true;
        this.soundp = !this.soundp;
    }

    public AudioClip myloadsnd(String s) {
        this.app.getAppletContext().showStatus("loading sound: " + s);
        return this.app.getAudioClip(this.app.getCodeBase(), s);
    }

    public boolean insndsubset(int n) {
        int i = 0;
        while (i < this.sndsubset.length) {
            if (this.sndsubset[i] == n) {
                return true;
            }
            ++i;
        }
        return false;
    }

    public void loadsndsubset(Graphics g) {
        int i = 0;
        Rectangle r = new Rectangle(this.cbw / 4, this.cby + 16, this.cbw / 2, 16);
        String adir = "aunotes4sm/";
        g.setColor(Color.darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        int j = 0;
        while (i < 12) {
            if (this.insndsubset(i)) {
                this.snds[i] = this.myloadsnd(adir + (i + 1) + "a.au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 12;
        j = 0;
        while (i < 24) {
            if (this.insndsubset(i)) {
                this.snds[i] = this.myloadsnd(adir + (j + 1) + "b.au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 24;
        j = 0;
        while (i < 37) {
            if (this.insndsubset(i)) {
                this.snds[i] = this.myloadsnd(adir + "x" + (j + 1) + ".au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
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
        i = 11;
        while (i >= 0) {
            this.snds2[k++] = this.snds[24 + i];
            --i;
        }
        this.soundp = true;
        this.sndloadedp = true;
        this.app.getAppletContext().showStatus("All sounds loaded.");
    }

    public void loadsnds(Graphics g) {
        if (this.sndsubsetp) {
            this.loadsndsubset(g);
            return;
        }
        int i = 0;
        Rectangle r = new Rectangle(this.cbw / 4, this.cby + 16, this.cbw / 2, 16);
        String adir = "aunotes4/";
        g.setColor(Color.darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        int j = 0;
        while (i < 12) {
            this.snds[i] = this.myloadsnd(adir + (i + 1) + "a.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 12;
        j = 0;
        while (i < 24) {
            this.snds[i] = this.myloadsnd(adir + (j + 1) + "b.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 24;
        j = 0;
        while (i < 37) {
            this.snds[i] = this.myloadsnd(adir + "x" + (j + 1) + ".au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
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
        i = 11;
        while (i >= 0) {
            this.snds2[k++] = this.snds[24 + i];
            --i;
        }
        this.soundp = true;
        this.sndloadedp = true;
        this.app.getAppletContext().showStatus("All sounds loaded.");
    }

    public Image makeim(char[] arr, int w, int h, Color fore, Color back) {
        Image im = ((Component)((Object)this)).createImage(w, h);
        Graphics g = im.getGraphics();
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        int j = 0;
        while (j < this.jmimh) {
            int i = 0;
            while (i < this.jmimw) {
                if (arr[k] == '\u0001') {
                    g.drawLine(i, j, i, j);
                }
                ++i;
                ++k;
            }
            ++j;
        }
        return im;
    }

    public Image makeimV(char[] arr, int w, int h, Color fore, Color back) {
        Image im = ((Component)((Object)this)).createImage(h, w);
        Graphics g = im.getGraphics();
        int dum = w;
        w = h;
        h = dum;
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        int j = 0;
        while (j < this.jmimh) {
            int i = 0;
            while (i < this.jmimw) {
                if (arr[k] == '\u0001') {
                    g.drawLine(w - j, i, w - j, i);
                }
                ++i;
                ++k;
            }
            ++j;
        }
        return im;
    }

    public void drawdecals(Graphics g) {
    }

    public void musicplay(int[] song) {
        this.sp("playing music");
        int i = 0;
        while (i < this.songf.length) {
            this.songf[i] = false;
            ++i;
        }
        this.t_song = this.curt;
        this.mysong = song;
    }

    public void musicservice2() {
        long dt = this.curt - this.t_song;
        if (this.t_song == -1L) {
            return;
        }
        if (dt < (long)(500 * this.mysong.length)) {
            int n = (int)(dt / 500L);
            if (!this.songf[n] && this.soundp) {
                this.snds[this.mysong[n]].play();
                this.songf[n] = true;
                return;
            }
        } else {
            this.t_song = -1L;
        }
    }

    public void musicservice() {
        long dt = this.curt - this.t_song;
        if (this.t_song == -1L) {
            return;
        }
        if (dt < (long)(500 * this.mysong.length)) {
            int n = (int)(dt / 500L);
            if (!this.songf[n]) {
                this.doplay(this.mysong[n]);
                this.songf[n] = true;
                return;
            }
        } else {
            this.t_song = -1L;
        }
    }

    public void doplay(int c) {
        if (this.soundp) {
            this.snds2[c].play();
        }
    }

    public void dorestart() {
        this.restartp = true;
    }

    public void drawgamerlist(Graphics g) {
    }

    public int posbyte(byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }

    public String convert_from_rlelikecompressed_eps(char[] c) {
        int len = c.length;
        String s = "";
        int i = 0;
        while (i != len) {
            int nk;
            if ((nk = this.posbyte((byte)c[i++])) == 1) {
                int v;
                if ((v = this.posbyte((byte)c[i++])) < 16) {
                    s = s + "0";
                }
                s = s + Integer.toHexString(v);
                continue;
            }
            int k = 0;
            while (k < nk) {
                s = s + "00";
                ++k;
            }
        }
        return s;
    }

    public Image image_from_epsstr(String shisstr, int shisw, int shish, Color bc, Color fc) {
        Image im = ((Component)((Object)this)).createImage(shisw, shish);
        Graphics sg = im.getGraphics();
        sg.setColor(bc);
        sg.fillRect(0, 0, shisw, shish);
        int k = 0;
        while (k < shisw * shish) {
            int i = k % shisw;
            int j = k / shisw;
            int val = Integer.parseInt(shisstr.substring(k * 2, (k + 1) * 2), 16);
            sg.setColor(this.blend(fc, bc, (float)val / 255.0f));
            sg.drawLine(i, j, i, j);
            ++k;
        }
        return im;
    }

    public int[] convert_from_compressedbitschars(char[] c, int ilen) {
        byte[] b = new byte[c.length];
        int i = 0;
        while (i < c.length) {
            b[i] = (byte)c[i];
            ++i;
        }
        return this.convert_from_compressedbits(b, ilen);
    }

    public int[] convert_from_compressedbits(byte[] b, int ilen) {
        int[] s = new int[ilen];
        int blen = b.length;
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < blen) {
            byte curb = b[i];
            k = 7;
            while (k >= 0) {
                s[j] = (curb & 1 << k) != 0 ? 1 : 0;
                if (++j >= ilen) break;
                --k;
            }
            ++i;
        }
        i = 0;
        while (i < ilen) {
            ++i;
        }
        return s;
    }

    public void zdraws(Graphics g, String s, int x, int y, int b) {
        int len = s.length();
        int i = 0;
        while (i < len) {
            this.zdrawc(g, x + 6 * b * i, y, s.charAt(i), b);
            ++i;
        }
    }

    public void zdraws2(Graphics g, String s, int x, int y, int b) {
        int len = s.length();
        int i = 0;
        while (i < len) {
            this.zdrawc2(g, x + 6 * b * i, y, s.charAt(i), b);
            ++i;
        }
    }

    public void zdrawsV(Graphics g, String s, int x, int y, int b) {
        int len = s.length();
        int i = 0;
        while (i < len) {
            this.zdrawcV(g, x, y - 6 * b * i, s.charAt(i), b);
            ++i;
        }
    }

    public void zdrawc2(Graphics g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            int xx = x;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy);
                }
                xx += b;
                ++s;
                ++i;
            }
            yy += b;
            ss += 215;
            ++j;
        }
    }

    public void zdrawc(Graphics g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            int xx = x;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx + 1, yy);
                }
                xx += b;
                ++s;
                ++i;
            }
            yy += b;
            ss += 215;
            ++j;
        }
    }

    public void zdrawcV(Graphics g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int xx = x;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            yy = y;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy - 1);
                }
                yy -= b;
                ++s;
                ++i;
            }
            xx += b;
            ss += 215;
            ++j;
        }
    }
}

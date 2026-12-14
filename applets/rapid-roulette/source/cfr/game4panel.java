/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.applet.AudioClip;
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.Date;
import java.util.Random;
import java.util.StringTokenizer;

class game4panel
extends IdlePanel5 {
    long curt;
    long tstart;
    Random ran = new Random();
    int totalscore;
    int maxlives;
    int nlives = this.maxlives = 3;
    int thisscore;
    int levelc = 1;
    int curscore;
    boolean gameenabledp = false;
    boolean nigorop = false;
    boolean sndmixp = false;
    Color fgcol = Color.white;
    Color bgcol = Color.gray;
    int winstep = 2;
    Graphics backimg;
    long gamestartt;
    int nhit;
    int scoreindx = -100;
    int scoreindy = -100;
    int scoreindtexty = -100;
    final long timestep = 100L;
    AudioClip sp2snd;
    long sp2sndt;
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
    long statecht;
    boolean statejustchangedp = false;
    long lastupdatet;
    String scorestr = "";
    int scoreposx;
    int klev = 1;
    int kdegshift;
    int[] shrad;
    int[] shgat;
    int[] shgw;
    int[] shcx;
    int[] shdth;
    int[] shcy;
    int[] shmx;
    int[] shmy;
    int[] shmd;
    int shnlayers = 16;
    int shdim = 14;
    int crad = 100;
    int cth = 45;
    int radoff;
    int hm;
    long tlevel;
    boolean tlevdirp = false;
    int mbc;
    Color dkorange = this.blend(Color.gray, Color.orange, 0.5f);
    Font f = new Font("System", 0, 12);
    Rectangle butr = new Rectangle();
    long countdownt = 1500L;
    int playsecs;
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
    boolean restartp = false;
    int[][] acs = new int[][]{{1, 1, -1, 0, 1, 2, 1, -1, 0, 1, 2, 1, -1, 0, 1, 2, 1, -1, 1, 1, -1}, {0, 2, -1, 1, 1, -1, 1, 1, -1, 1, 1, -1, 1, 1, -1}, {0, 2, -1, 2, 1, -1, 1, 1, -1, 0, 1, -1, 0, 3, -1}, {0, 3, -1, 2, 1, -1, 1, 1, -1, 2, 1, -1, 0, 2, -1}, {2, 1, -1, 0, 1, 2, 1, -1, 0, 3, -1, 2, 1, -1, 2, 1, -1}, {0, 3, -1, 0, 1, -1, 0, 3, -1, 2, 1, -1, 0, 2, -1}, {1, 2, -1, 0, 1, -1, 0, 3, -1, 0, 1, 2, 1, -1, 0, 3, -1}, {0, 3, -1, 2, 1, -1, 1, 1, -1, 1, 1, -1, 1, 1, -1}, {1, 1, -1, 0, 1, 2, 1, -1, 1, 1, -1, 0, 1, 2, 1, -1, 1, 1, -1}, {0, 3, -1, 0, 1, 2, 1, -1, 0, 3, -1, 2, 1, -1, 0, 2, -1}};
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    char[] ffchars = new char[]{'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\u0000', '\u0000', '\u000e', 's', '\u00bc', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '\u00bc', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '\u00a8', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\u0000', '\t', '\u00f2', '\u0007', '\u00b1', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '\u00a2', '\u0000', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '\u00a3', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '\u00bc', '\u0000', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '\u00ab', 'j', '$', '\u001c', '/', '\u00b8', 'N', 'q', '\u001c', '\u00e0', '\u0000', '\u0000', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '\u00a2', 'G', 'G', '\u00f1', '\u008b', '\u00a0', '\u00f8', '\u00b8', '\u008e', '$', 'b', 'O', '\u0080'};
    final int ww = 215;
    final int hh = 7;

    public void sp(String s) {
        System.out.println(s);
    }

    public void dolevelinits(boolean newracep) {
        if (this.shrad == null) {
            this.sp("initted");
            this.shrad = new int[this.shnlayers];
            this.shgat = new int[this.shnlayers];
            this.shcx = new int[this.shnlayers];
            this.shcy = new int[this.shnlayers];
            this.shmx = new int[this.shnlayers];
            this.shmy = new int[this.shnlayers];
            this.shmd = new int[this.shnlayers];
            this.shgw = new int[this.shnlayers];
            this.shdth = new int[this.shnlayers];
        }
        this.nhit = 0;
        this.klev = 1;
        this.tlevel = this.curt;
        this.tlevdirp = true;
        if (newracep) {
            int i = 0;
            while (i < this.shnlayers) {
                this.shdim = 14;
                this.shcx[i] = 0;
                this.shcy[i] = (int)((float)(this.shdim * (this.levelc / 10)) * this.ran.nextFloat());
                this.shrad[i] = this.shdim * 3 + i * this.shdim;
                this.shgat[i] = i * 360 / this.shnlayers;
                this.shgw[i] = 60 - this.levelc * 2;
                this.shdth[i] = i;
                this.shdth[i] = 1 + (int)(this.ran.nextFloat() * (float)this.shdim / 2.0f) + this.levelc / 2;
                if (this.ran.nextFloat() > 0.5f) {
                    this.shdth[i] = -this.shdth[i];
                }
                ++i;
            }
        }
    }

    public Color gray(float val) {
        int g = (int)(val * 255.0f);
        Color c = new Color(g, g, g);
        return c;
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

    public void statechange(int st) {
        this.statecht = this.curt;
        this.state = st;
        this.statejustchangedp = true;
        this.lastupdatet = this.curt;
    }

    public void setscore(int newscore) {
        this.totalscore = newscore;
        this.scorestr = this.totalscore + " L" + this.levelc;
        this.scoreposx = this.scoreindx - this.scorestr.length() * 12 - 5;
    }

    public void drawscore(Graphics g) {
        g.setColor(Color.white);
        this.zdraws2(g, this.scorestr, this.scoreposx, this.scoreindtexty, 2);
    }

    public void drawlives(Graphics g) {
        String s = this.nlives + " MORE";
        g.setColor(Color.green);
        this.zdraws2(g, s, this.scoreindx + 8, this.scoreindtexty, 2);
    }

    public void drawdecals(Graphics g) {
        g.drawImage(this.shisim, 8, 9, this);
        g.drawImage(this.jmim, this.cbw - 14, this.cbh - 60, this);
    }

    public void dogameinits() {
        this.dolevelinits(true);
    }

    final int ccwarea2(int x0, int y0, int x1, int y1, int x2, int y2) {
        return x0 * y1 - y0 * x1 + x1 * y2 - y1 * x2 + x2 * y0 - y2 * x0;
    }

    public boolean ptintri(int px, int py, int x0, int y0, int x1, int y1, int x2, int y2) {
        return this.ccwarea2(x0, y0, x1, y1, px, py) <= 0 && this.ccwarea2(x1, y1, x2, y2, px, py) <= 0 && this.ccwarea2(x2, y2, x0, y0, px, py) <= 0;
    }

    public boolean sectarcs(Graphics g, int cx0, int cy0, int crad0, int cang0, int cdang0, int cx1, int cy1, int crad1, int cang1, int cdang1) {
        boolean hitp = false;
        crad0 -= crad1 - crad0;
        cang0 = 360 - cang0;
        cang1 = 360 - cang1;
        g.setColor(Color.white);
        int x01 = cx0 + (int)((double)crad0 * Math.cos((double)cang0 * Math.PI / 180.0));
        int y01 = cy0 + (int)((double)crad0 * Math.sin((double)cang0 * Math.PI / 180.0));
        int x02 = cx0 + (int)((double)crad0 * Math.cos((double)(cang0 -= cdang0) * Math.PI / 180.0));
        int y02 = cy0 + (int)((double)crad0 * Math.sin((double)cang0 * Math.PI / 180.0));
        int x11 = cx1 + (int)((double)crad1 * Math.cos((double)cang1 * Math.PI / 180.0));
        int y11 = cy1 + (int)((double)crad1 * Math.sin((double)cang1 * Math.PI / 180.0));
        int x12 = cx1 + (int)((double)crad1 * Math.cos((double)(cang1 -= cdang1) * Math.PI / 180.0));
        int y12 = cy1 + (int)((double)crad1 * Math.sin((double)cang1 * Math.PI / 180.0));
        if (this.ptintri(x01, y01, cx1, cy1, x11, y11, x12, y12)) {
            hitp = true;
        }
        return hitp;
    }

    public void klevup() {
        if (this.klev < this.shnlayers - 1) {
            ++this.klev;
            this.kdegshift = 0;
            this.tlevel = this.curt;
            this.tlevdirp = true;
            this.shgat[this.klev] = this.shgat[this.klev - 1];
        }
    }

    public void klevdown() {
        if (this.klev > 1) {
            --this.klev;
            if (this.klev < 1) {
                this.klev = 1;
            }
            this.shgat[this.klev] = this.shgat[this.klev + 1];
            this.kdegshift = 0;
            this.tlevel = this.curt;
            this.tlevdirp = false;
        }
    }

    public boolean keyDown(Event ev, int key) {
        switch (key) {
            case 74: 
            case 106: {
                this.kdegshift -= 5;
                if (this.kdegshift >= -360) break;
                this.kdegshift += 360;
                break;
            }
            case 76: 
            case 108: {
                this.kdegshift += 5;
                if (this.kdegshift <= 360) break;
                this.kdegshift -= 360;
                break;
            }
            case 73: 
            case 105: {
                this.klevup();
                break;
            }
        }
        return true;
    }

    public synchronized boolean mouseDown(Event ev, int x, int y) {
        super.mouseDown(ev, x, y);
        return true;
    }

    public synchronized void drawgamefield(Graphics g) {
        boolean mb = this.mbutton;
        System.currentTimeMillis();
        this.radoff = 0;
        long stepdt = this.curt - this.lastupdatet;
        float sc = (float)stepdt / 100.0f;
        g.setColor(this.bgcol);
        g.fillRect(0, 0, this.cbw, this.cbh);
        this.drawdecals(g);
        this.crad = this.mx - this.cbx;
        int ind = (Math.abs(this.crad * 2) - 10) / 50;
        if (ind > this.shnlayers - 1) {
            ind = this.shnlayers - 1;
        }
        int shellpos = 0;
        ind = this.klev;
        int mouseshift = this.mx - this.cbx;
        if (mouseshift > this.cbw / 2) {
            mouseshift = this.cbw / 2;
        }
        if (mouseshift < -this.cbw / 2) {
            mouseshift = -this.cbw / 2;
        }
        int mousespeed = mouseshift * (35 * (this.shnlayers - this.klev) / this.shnlayers) / this.cbw;
        int n = ind;
        this.shgat[n] = this.shgat[n] + mousespeed;
        shellpos += mousespeed;
        this.crad = this.shrad[ind] - this.shdim / 2;
        this.cth = -this.kdegshift + 180 - (this.shgat[ind] + this.radoff) - this.shgw[ind] / 2;
        int cx = this.cbx;
        int cy = this.cby;
        double sval = Math.sin(Math.PI * (double)this.cth / 180.0);
        double cval = Math.cos(Math.PI * (double)this.cth / 180.0);
        cx -= (int)((double)this.crad * cval + 0.5);
        cy += (int)((double)this.crad * sval + 0.5);
        int i = this.shnlayers - 1;
        while (i >= 0) {
            int myd;
            g.setColor(i % 2 == 0 ? Color.gray : Color.darkGray);
            int myx = (int)((double)this.shcx[i] * cval) + cx;
            int myy = (int)((double)this.shcy[i] * cval) + cy;
            this.shmx[i] = myx;
            this.shmy[i] = myy;
            myx -= this.shrad[i];
            myy -= this.shrad[i];
            if (i == this.klev && this.curt - this.tlevel < 200L) {
                g.setColor(this.tlevdirp ? Color.green : Color.red);
            }
            g.fillOval(myx, myy, this.shrad[i] * 2, this.shrad[i] * 2);
            this.radoff = 0;
            if (this.klev != i) {
                myd = 180 - (this.shgat[i] + this.radoff) - this.shgw[i] / 2;
                int dd = (int)((double)(sc * (float)this.shdth[i]) + 0.5);
                myd -= dd;
                if (sc >= 1.0f) {
                    int n2 = i;
                    this.shgat[n2] = this.shgat[n2] + dd;
                }
                this.shmd[i] = myd;
                if (i > this.klev) {
                    g.setColor(i % 2 == 0 ? Color.white : Color.lightGray);
                    g.fillArc(myx, myy, this.shrad[i] * 2, this.shrad[i] * 2, myd, this.shgw[i]);
                }
                if (this.gameenabledp && i == 0) {
                    int tleft = (int)((this.curt - this.gamestartt) * 360L / 60000L);
                    g.setColor(Color.white);
                    g.fillArc(myx, myy, this.shrad[i] * 2, this.shrad[i] * 2, 88, 5);
                    g.setColor(this.dkorange);
                    g.fillArc(myx, myy, this.shrad[i] * 2, this.shrad[i] * 2, 360 - tleft - 270 - 2, 5);
                }
            } else {
                this.shmd[i] = myd = -this.kdegshift + 180 - (this.shgat[i] + this.radoff) - this.shgw[i] / 2;
                g.setColor(Color.orange);
                g.setColor(Color.orange);
                if (this.playsecs > 50) {
                    g.setColor(this.curt % 500L > 250L ? Color.red : Color.black);
                }
                this.drawarcNum(g, this.playsecs % 10, myx, myy, this.shrad[i] * 2, this.shrad[i] * 2, myd);
            }
            --i;
        }
        boolean levup = false;
        if (this.gameenabledp) {
            if (!mb) {
                this.mbc = 0;
            }
            if (mb && this.mbc == 0 && this.sectarcs(g, this.shmx[this.klev], this.shmy[this.klev], this.shrad[this.klev], this.shmd[this.klev] - 12, 12, this.shmx[this.klev + 1], this.shmy[this.klev + 1], this.shrad[this.klev + 1], this.shmd[this.klev + 1], this.shgw[this.klev + 1])) {
                levup = true;
                this.klevup();
                ++this.mbc;
            }
            if (!levup && mb && this.mbc == 0) {
                this.klevdown();
                ++this.mbc;
            }
        }
        i = 0;
        while (i < this.shnlayers) {
            if (i != this.klev) {
                this.shgat[i] = this.shgat[i] % 360;
            }
            ++i;
        }
        if (stepdt >= 100L) {
            this.lastupdatet = this.curt;
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
    }

    public boolean dobut(Graphics g, String s, boolean mb, long curt) {
        int slen = 6 * s.length();
        int oh = 24;
        int ow = 16 + slen;
        boolean val = false;
        this.butr.x = this.cbx - ow / 2;
        this.butr.y = this.cbh - 3 * oh * 2;
        this.butr.width = ow;
        this.butr.height = oh - 1;
        if (curt % 500L > 250L) {
            g.setColor(Color.darkGray);
        } else {
            g.setColor(Color.white);
        }
        if (this.butr.inside(this.mx, this.my)) {
            g.setColor(Color.orange);
            if (mb) {
                g.setColor(Color.red);
                val = true;
            }
        }
        g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
        this.zdraws(g, s, this.butr.x + ow / 2 - slen / 2 + 1, this.butr.y + 8, 1);
        return val;
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        long warpdt = 1500L;
        if (this.offg == null) {
            return;
        }
        this.curt = System.currentTimeMillis();
        this.buildtimestr();
        if (this.shisim == null) {
            this.dovanityinits(g);
            this.scoreindx = this.cbw - 95;
            this.scoreindy = 10;
            this.scoreindtexty = this.scoreindy + 14;
        }
        if (this.topgamelist != null) {
            this.state = 6;
        }
        switch (this.state) {
            case 5: {
                long dt = this.curt - this.statecht;
                this.gameenabledp = false;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    ++this.levelc;
                    this.thisscore = this.curscore = 60 - this.playsecs;
                    this.setscore(this.totalscore + this.thisscore);
                }
                this.drawgamefield(this.offg);
                if (dt < warpdt) {
                    if (this.curt % 200L > 100L) {
                        g.setColor(Color.gray);
                    } else {
                        this.offg.setColor(Color.white);
                    }
                    this.zdraws(this.offg, "WIN", this.cbx - 41 + 2, this.cby - 5 - 32, 4);
                    int v = (int)((long)this.thisscore * dt * 2L / warpdt);
                    if (v < 0) {
                        v = 0;
                    }
                    if (v > this.thisscore) {
                        v = this.thisscore;
                    }
                    if (v < 10) {
                        this.zdraws(this.offg, "" + v, this.cbx - 13 + 2, this.cby - 5 + 32, 4);
                    } else {
                        this.zdraws(this.offg, "" + v, this.cbx - 27 + 2, this.cby - 5 + 32, 4);
                    }
                } else {
                    this.statechange(2);
                }
                this.drawscore(this.offg);
                break;
            }
            case 4: {
                long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    --this.nlives;
                    if (this.nlives == 0) {
                        this.statechange(3);
                        return;
                    }
                }
                this.gameenabledp = false;
                this.drawgamefield(this.offg);
                if (this.dobut(g, "AGAIN", this.mbutton, this.curt)) {
                    this.dolevelinits(false);
                    this.klev = 1;
                    this.gamestartt = this.curt - this.countdownt;
                    this.nhit = 0;
                    this.playsecs = 0;
                    this.statechange(1);
                }
                if (this.levelc > 1) {
                    this.drawscore(this.offg);
                }
                this.drawlives(this.offg);
                break;
            }
            case 1: {
                this.statejustchangedp = false;
                float val = this.curt - this.statecht;
                if (this.curt - this.statecht < this.countdownt) {
                    int n = (int)(3.0f - val / 500.0f);
                    int rad = (int)(((float)this.countdownt - val) * 60.0f / (float)this.countdownt + 10.0f);
                    this.tstart = this.curt;
                    this.gameenabledp = false;
                    this.drawgamefield(this.offg);
                    float sc = val / (float)this.countdownt;
                    g.setColor(this.blend(Color.black, Color.gray, 1.0f - sc));
                    g.fillOval(this.shmx[1] - rad, this.shmy[1] - rad, rad * 2, rad * 2);
                    int i = 0;
                    while (i < 4) {
                        if (i == n) {
                            switch (n) {
                                case 3: {
                                    g.setColor(Color.red);
                                    break;
                                }
                                case 2: {
                                    g.setColor(Color.orange);
                                    break;
                                }
                                case 1: {
                                    g.setColor(Color.green);
                                    break;
                                }
                                default: {
                                    g.setColor(Color.white);
                                    break;
                                }
                            }
                        } else {
                            g.setColor(Color.gray);
                        }
                        if (sc < 0.6f) {
                            this.drawarcNum(g, i, this.shmx[1] - rad + 10, this.shmy[1] - rad + 10, rad * 2 - 20, rad * 2 - 20, (int)((float)(i * 30) + 120.0f * val / (float)this.countdownt) - 6);
                        }
                        ++i;
                    }
                } else {
                    if (!this.gameenabledp) {
                        this.tlevel = this.curt;
                        this.playsecs = 0;
                        this.gamestartt = this.curt;
                    }
                    this.playsecs = (int)((this.curt - this.gamestartt) / 1000L);
                    this.gameenabledp = true;
                    this.drawgamefield(this.offg);
                }
                this.drawscore(this.offg);
                if (this.klev >= this.shnlayers - 1) {
                    this.statechange(5);
                    this.sp("this score is: " + this.thisscore);
                    this.setscore(this.totalscore + this.thisscore);
                    break;
                }
                if (this.playsecs < 60) break;
                System.out.println("new life count is: " + this.nlives);
                this.statechange(4);
                break;
            }
            case 0: {
                this.statejustchangedp = false;
                this.gameenabledp = false;
                this.drawgamefield(this.offg);
                if (!this.dobut(g, "START", this.mbutton, this.curt)) break;
                this.statechange(1);
                this.playsecs = 0;
                this.nhit = 0;
                this.gamestartt = this.curt - this.countdownt;
                this.levelc = 1;
                this.setscore(0);
                this.nlives = 3;
                this.dolevelinits(true);
                break;
            }
            case 2: {
                this.statejustchangedp = false;
                this.tstart = this.curt;
                this.gameenabledp = false;
                this.drawgamefield(this.offg);
                if (this.dobut(g, "NEXT", this.mbutton, this.curt)) {
                    this.dolevelinits(true);
                    this.gamestartt = this.curt - this.countdownt;
                    this.playsecs = 0;
                    this.nhit = 0;
                    this.statechange(1);
                }
                if (this.levelc > 1) {
                    this.drawscore(this.offg);
                }
                this.drawlives(this.offg);
                break;
            }
            case 3: {
                this.statejustchangedp = false;
                this.gameenabledp = false;
                this.drawscore(g);
                if (this.curt % 1000L > 300L) {
                    g.setColor(Color.red);
                } else {
                    g.setColor(Color.orange);
                }
                this.zdraws(g, "GAME OVER", this.cbx - 55 + 2, this.cby - 5, 2);
                break;
            }
            case 6: {
                int cr = this.cbh / 14;
                int x = this.cbx;
                int y = (this.cbh - cr * 10) / 2;
                g.setFont(this.f);
                this.gameenabledp = false;
                this.drawgamefield(this.offg);
                int i = 0;
                while (i < 10) {
                    int offx = (this.secs - (9 - i) * 6) * this.cbw / 60;
                    g.setColor(Color.gray);
                    String s = "L" + this.levels[i] + " " + this.scores[i];
                    this.zdraws(g, s, offx + x, y - 7, 1);
                    this.zdraws(g, s, offx + x - this.cbw, y - 7, 1);
                    this.zdraws(g, s, offx + x + this.cbw, y - 7, 1);
                    g.setColor(Color.white);
                    int dx = g.getFontMetrics().stringWidth(this.names[i]);
                    g.drawString(this.names[i], offx + x - 8 - dx, y);
                    g.drawString(this.names[i], offx + x - 8 - dx - this.cbw, y);
                    g.drawString(this.names[i], offx + x - 8 - dx + this.cbw, y);
                    g.setColor(Color.magenta);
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
            g.setColor(Color.lightGray);
            this.zdraws2(g, this.timestr, 16, this.cbh - 48, 2);
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        if (this.restartp) {
            this.state = 0;
            this.totalscore = 0;
            this.thisscore = 0;
            this.levelc = 1;
            this.offg.setColor(Color.black);
            this.offg.fillRect(0, 0, this.cbw, this.cbh);
            this.restartp = false;
            this.nlives = this.maxlives;
        }
        gv.drawImage(this.im, 0, 0, this);
    }

    public game4panel(Applet a, boolean loadsndsp, int crypt, boolean col256p, boolean hqsoundp) {
        super(a);
        this.nigorop = col256p;
        this.sndmixp = hqsoundp;
        this.sp("flags set: 256colors is " + this.nigorop);
        this.sp("           hqsound is " + hqsoundp);
        if (this.nigorop) {
            this.buildwebcols();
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
        this.initfonts();
        this.shisim = this.image_from_epsstr(this.convert_from_rlelikecompressed_eps(this.shischars), this.shisw, this.shish, this.bgcol, this.fgcol);
        this.jmim = this.makeimV(this.jmarr, this.jmimw, this.jmimh, this.blend(this.fgcol, this.bgcol, 0.25f), this.bgcol);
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
        Image im = this.createImage(w, h);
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
        Image im = this.createImage(h, w);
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

    public void dorestart() {
        this.restartp = true;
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
        Image im = this.createImage(shisw, shish);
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

    public void drawarcNum(Graphics g, int c, int x, int y, int w, int h, int degstart) {
        int shdim = 3;
        int degdim = 4;
        int diff = 0;
        int[] ac = this.acs[c];
        int j = 0;
        int k = 0;
        while (j < 5) {
            int diff2 = diff * 2;
            while (ac[k] != -1) {
                int dstart = degstart - ac[k++] * degdim;
                int dend = -ac[k++] * degdim;
                g.drawArc(x + diff, y + diff, w - diff2, h - diff2, dstart, dend);
                g.drawArc(x + diff + 1, y + diff + 1, w - diff2 - 2, h - diff2 - 2, dstart, dend);
                g.drawArc(x + diff + 2, y + diff + 2, w - diff2 - 4, h - diff2 - 4, dstart, dend);
            }
            diff += shdim;
            ++k;
            ++j;
        }
    }

    public void initfonts() {
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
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
                    g.fillRect(xx, yy, b, b);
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

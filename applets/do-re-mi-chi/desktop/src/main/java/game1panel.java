/*
 * Desktop adaptation of CFR 0.152 output; original bytecode is in archive/classes.
 * Geometry, bitmap tables and game rules retained. See evidence/restoration.md.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.Date;
import java.util.Random;
import java.util.StringTokenizer;

class game1panel
extends IdlePanel3 {
    final GameAudio audio;
    final GameClock clock;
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
    GameAudio.Sound[] snds = new GameAudio.Sound[37];
    Random ran = new Random();
    int maxlevel = 51;
    int decrlevel = 2;
    int minlevel = 11;
    int curlevel = this.maxlevel;
    int levelc = 1;
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    int shisw = 65;
    int shish = 12;
    Rectangle rstartb_orig;
    Image shisim;
    int shx;
    int cryptcode;
    Rectangle rstartb;
    GameAudio.Sound[] snds2 = new GameAudio.Sound[64];
    boolean soundp = false;
    boolean sndloadedp = false;
    boolean newsoundp = true;
    Color[] grys = new Color[12];
    int jmimw = 52;
    int jmimh = 10;
    boolean[] touchedp = new boolean[62];
    int i;
    int j;
    int k;
    char[] jmarr = new char[]{'\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000'};
    Image jmim;
    Image jmim2;
    Color[] flashc = new Color[12];
    Color colltblue = this.blend(Color.blue, Color.white, 0.5f);
    Color[] flashc2 = new Color[12];
    int highlci;
    Color grayorange = Color.orange;
    String topgamelist;
    final int maxtgl = 10;
    int[] scores = new int[10];
    int[] levels = new int[10];
    String[] names = new String[10];
    int hrs;
    int mins;
    int secs;
    int realsecs;
    String timestr;
    int th = 5;
    Image secsim;
    final int st_startwait = 0;
    final int st_play = 1;
    final int st_play_end = 2;
    final int st_play_win = 3;
    final int st_play_cont = 4;
    int state;
    long t_stchange;
    long dt_start = 1000L;
    final int nrs = 61;
    Rectangle[] rs = new Rectangle[61];
    boolean rsinitp = false;
    int totalscore;
    int secstep = 28;
    int x_gamestart;
    int x_gameend;
    int[] xvs = new int[61];
    int lastyvalo = -1;
    int yvalo;
    int lastmx = -1;
    int lastmy = -1;
    int orgx;
    int orgy;
    long t_playstart;
    long t_winstart;
    long t_stwinchange;
    boolean lastmbutton = false;
    int curtile;
    int lasttile = -1;
    int scorex;
    int scorey;
    Color rgray = this.blend(Color.red, Color.gray, 0.5f);
    Color ggray = this.blend(Color.green, Color.gray, 0.25f);
    Color orgrnmix = this.blend(this.ggray, Color.orange, 0.5f);
    Rectangle ru = new Rectangle();
    int thisscore;
    int scoretx = 8;
    int scorety = 8;
    boolean victoryp = false;
    int maxlives;
    int nlives = this.maxlives = 3;
    int cdx;
    int cdy;
    long t_closedoor;
    boolean[] songf = new boolean[64];
    long t_song = -1L;
    int[] song_done = new int[]{61, 61};
    int[] song_fail = new int[]{2, 1, 0};
    int[] song_end = new int[]{11, 7, 3};
    int[] song_sound = new int[]{3, 7, 11};
    int[] mysong;
    long t_curtile;
    int sptile;
    Color highlc;
    Rectangle r2;
    long t_tile;
    long lastwaitt;
    long waitdur = 3000L;
    boolean restartp = false;
    Font f = new Font("System", 0, 12);
    char[] ffchars = new char[]{'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\u0000', '\u0000', '\u000e', 's', '\u00bc', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '\u00bc', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '\u00a8', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\u0000', '\t', '\u00f2', '\u0007', '\u00b1', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '\u00a2', '\u0000', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '\u00a3', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '\u00bc', '\u0000', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '\u00ab', 'j', '$', '\u001c', '/', '\u00b8', 'N', 'q', '\u001c', '\u00e0', '\u0000', '\u0000', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '\u00a2', 'G', 'G', '\u00f1', '\u008b', '\u00a0', '\u00f8', '\u00b8', '\u008e', '$', 'b', 'O', '\u0080'};
    char[] shischars = new char[]{'\n', '\u0001', 'O', '\u0001', '\u0086', '\u0001', 'v', '\u0001', '`', '\u0001', '!', ':', '\u0001', '\u0004', '\u0001', '\u0090', '\u0001', '\u00d0', '\u0001', 'U', '\u0001', '!', '\u0001', 'Y', '\u0001', 'x', '\u0001', '\r', '\u0003', '\u0001', '&', '\u0001', ';', '\u0001', '\u0006', '\u0001', '(', '\u0001', '9', '\u0001', '\u0003', '\u0006', '\u0001', '\u001f', '\u0001', 'd', '\u0001', ']', '\u0001', '\u001f', '\u0001', '7', '\u0001', 'P', '\u0001', 'R', '\u0001', 'R', '\u0001', 'S', '\u0001', 'V', '\u0001', '0', '\u0001', '\t', '\u0001', 'B', '\u0001', '\u0017', '\u0001', '\r', '\u0001', 'B', '\u0001', 'P', '\u0001', 'R', '\u0001', 'N', '\u0001', 'A', '\u0001', '\u0015', '\u0005', '\u0001', '\u001c', '\u0001', 'V', '\u0001', 'o', '\u0001', 'g', '\u0001', 'F', '\u0001', '\b', '\n', '\u0001', 'r', '\u0001', '\u00ee', '\u0001', '7', '\u0002', '\u0001', 'i', '\u0001', '\u00e1', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e0', '\u0001', '\u0013', '\u0001', '\u0097', '\u0001', '\u00cc', '\u0001', '\f', '\u0005', '\u0001', '?', '\u0001', '\u00bb', '\u0001', 'p', '\u0001', '<', '\u0001', '4', '\u0001', '\u00d6', '\u0001', '\u00c9', '\u0001', 'u', '\u0001', 'w', '\u0001', 'x', '\u0001', '~', '\u0001', 'D', '\u0001', '6', '\u0001', '\u00f5', '\u0001', 'T', '\u0001', '2', '\u0001', '\u00f6', '\u0001', '\u00ab', '\u0001', 's', '\u0001', '}', '\u0001', '\u0098', '\u0001', '\u00b9', '\u0001', '`', '\u0003', '\u0001', 'M', '\u0001', '\u00b9', '\u0001', '\u0087', '\u0001', 'Z', '\u0001', 'a', '\u0001', '\u009e', '\u0001', '\u00ad', '\u0001', '(', '\b', '\u0001', '\u001e', '\u0001', '\u00e7', '\u0001', '\u0093', '\u0003', '\u0001', 'u', '\u0001', '\u00f0', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e6', '\u0001', '\u0011', '\u0001', '\u009a', '\u0001', '\u00d4', '\u0001', '\f', '\u0004', '\u0001', '\u0013', '\u0001', '\u00ce', '\u0001', '\u007f', '\u0002', '\u0001', '\u001b', '\u0001', '\u00e7', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'X', '\u0001', '5', '\u0001', '\u00ff', '\u0001', 'X', '\u0002', '\u0001', '\u0002', '\u0001', 'W', '\u0001', '\u00ec', '\u0001', 'V', '\u0001', '\u0000', '\u0001', ';', '\u0001', '\u00e1', '\u0001', 'Z', '\u0003', '\u0001', '\u0007', '\u0001', '\u00a2', '\u0001', '\u00cb', '\u0001', '\u0013', '\u0007', '\u0001', 'k', '\u0001', '\u00fa', '\u0001', '8', '\u0003', '\u0001', 'r', '\u0001', '\u00ea', '\u0001', '%', '\u0003', '\u0001', '\u0089', '\u0001', '\u00e2', '\u0001', '\u0011', '\u0001', '\u0096', '\u0001', '\u00d1', '\u0001', '\f', '\u0004', '\u0001', 'v', '\u0001', '\u00eb', '\u0001', '\u001e', '\u0002', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'V', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '\u00a7', '\u0001', '\u00c9', '\u0001', '\f', '\u0001', '\u00b0', '\u0001', '\u00c9', '\u0005', '\u0001', '\'', '\u0001', '\u00f4', '\u0001', 'i', '\u0007', '\u0001', '\u00a6', '\u0001', '\u00d1', '\u0001', '\u000b', '\u0003', '\u0001', 'n', '\u0001', '\u00f9', '\u0001', '\u009c', '\u0001', '\u0080', '\u0001', '\u0084', '\u0001', '\u0082', '\u0001', '\u00cd', '\u0001', '\u00da', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '\u00b3', '\u0001', '\u0001', '\u0002', '\u0001', '\u001c', '\u0001', '\u00dc', '\u0001', '\u00cb', '\u0001', '\u0082', '\u0001', '\u0084', '\u0001', '\u008c', '\u0001', 'B', '\u0001', '\u0000', '\u0001', '4', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '3', '\u0001', '\u00fe', '\u0001', '[', '\u0004', '\u0001', '\u007f', '\u0001', '\u00ec', '\u0001', '/', '\u0001', '\u00d3', '\u0001', '\u009e', '\u0005', '\u0001', '\u0010', '\u0001', '\u00d9', '\u0001', '\u009c', '\u0006', '\u0001', '\u000f', '\u0001', '\u00db', '\u0001', '\u00a5', '\u0004', '\u0001', 'o', '\u0001', '\u00f3', '\u0001', '}', '\u0001', 'a', '\u0001', 'c', '\u0001', 'a', '\u0001', '\u00b8', '\u0001', '\u00dc', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '8', '\u0001', '\u00fd', '\u0001', 'l', '\u0003', '\u0001', '\u001d', '\u0001', '\u00de', '\u0001', '\u00b9', '\u0001', 'a', '\u0001', 'c', '\u0001', 'h', '\u0001', '1', '\u0001', '\u0000', '\u0001', '8', '\u0001', '\u00f8', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '~', '\u0001', '\u00ed', '\u0001', '5', '\u0001', '\u00d2', '\u0001', '\u0098', '\u0005', '\u0001', '\u000f', '\u0001', '\u00d5', '\u0001', '\u00a2', '\u0006', '\u0001', 'U', '\u0001', '\u00fe', '\u0001', 'P', '\u0004', '\u0001', 'r', '\u0001', '\u00e8', '\u0001', ' ', '\u0003', '\u0001', '\u0086', '\u0001', '\u00e1', '\u0001', '\u0011', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\u0083', '\u0001', '\u00e9', '\u0001', ' ', '\u0003', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0084', '\u0005', '\u0001', '6', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', ']', '\u0004', '\u0001', '\u00a9', '\u0001', '\u00ce', '\u0001', '\u0011', '\u0001', '\u00b8', '\u0001', '\u00bd', '\u0005', '\u0001', ' ', '\u0001', '\u00ec', '\u0001', 'x', '\u0001', '\r', '\u0001', '\u0001', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '\u00c7', '\u0001', '\f', '\u0004', '\u0001', 's', '\u0001', '\u00ef', '\u0001', ',', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e9', '\u0001', '\u0011', '\u0001', '\u0098', '\u0001', '\u00d4', '\u0001', '\u000b', '\u0002', '\u0001', '\u0016', '\u0001', '\u00df', '\u0001', '\u0086', '\u0004', '\u0001', '\u001d', '\u0001', '\u00e5', '\u0001', '\u0088', '\u0005', '\u0001', ':', '\u0001', '\u00fb', '\u0001', 'X', '\u0001', '4', '\u0001', '\u00ff', '\u0001', 'X', '\u0003', '\u0001', 'I', '\u0001', '\u00f6', '\u0001', 'k', '\u0001', '\u0000', '\u0001', 'S', '\u0001', '\u00e9', '\u0001', 'F', '\u0004', '\u0001', '\u0088', '\u0001', '\u00de', '\u0001', '\u001a', '\u0001', 'J', '\u0001', 'o', '\u0001', '\u001e', '\u0001', '\f', '\u0001', '!', '\u0001', '\u00a8', '\u0001', '\u00dd', '\u0001', '/', '\u0005', '\u0001', 's', '\u0001', '\u00ed', '\u0001', ',', '\u0003', '\u0001', '\u0092', '\u0001', '\u00e7', '\u0001', '\u000e', '\u0001', '\u0097', '\u0001', '\u00cd', '\u0001', '<', '\u0001', '@', '\u0001', '3', '\u0001', '\u00a9', '\u0001', '\u00b0', '\u0001', '\u000e', '\u0004', '\u0001', '\u001c', '\u0001', '\u00e0', '\u0001', '\u00c5', '\u0001', 'd', '\u0001', 'g', '\u0001', 'g', '\u0001', 'l', '\u0001', '8', '\u0001', '5', '\u0001', '\u00f9', '\u0001', 'X', '\u0001', '3', '\u0001', '\u00fa', '\u0001', '\u00a2', '\u0001', 'b', '\u0001', 'e', '\u0001', '\u0086', '\u0001', '\u00c8', '\u0001', '\u007f', '\u0001', '\u0003', '\u0001', '\u0000', '\u0001', '\u0003', '\u0001', 'j', '\u0001', '\u00bd', '\u0001', 'k', '\u0001', '@', '\u0001', 'I', '\u0001', '\u0088', '\u0001', '\u00b3', '\u0001', '=', '\u0001', '\u0000', '\u0001', '\u000e', '\u0001', 'U', '\u0001', '\u007f', '\u0001', '\u0087', '\u0001', '\u00ae', '\u0001', '\u00a3', '\u0001', '+', '\u0006', '\u0001', ')', '\u0001', 'U', '\u0001', '\u000e', '\u0003', '\u0001', '3', '\u0001', 'Q', '\u0001', '\u0006', '\u0001', '6', '\u0001', 'E', '\u0001', '\u001f', '\u0001', 'W', '\u0001', 'x', '\u0001', 'j', '\u0001', '\u000e', '\u0005', '\u0001', '\t', '\u0001', 'I', '\u0001', 'd', '\u0001', 'e', '\u0001', 'e', '\u0001', 'f', '\u0001', 'j', '\u0001', ':', '\u0001', '\u0011', '\u0001', 'Y', '\u0001', '!', '\u0001', '\u0010', '\u0001', 'V', '\u0001', 'e', '\u0001', 'd', '\u0001', 'i', '\u0001', 'a', '\u0001', '0', '\u0005', '\u0001', ',', '\u0001', 'e', '\u0001', 'w', '\u0001', 'r', '\u0001', '^', '\u0001', '\u0016', '\u0004', '\u0001', '\u0010', '\u0001', '\"', '\u0001', '\u001e', '\u0015', '\u0001', '\u0002', '&'};
    final int ww = 215;
    final int hh = 7;

    public boolean keyDown(Event ev, int key) {
        this.getscore();
        return true;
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

    public void setsoundp(boolean fl) {
        this.soundp = fl;
    }

    public void togglesnd() {
        this.newsoundp = true;
        this.soundp = !this.soundp;
        if (!this.soundp) this.audio.stopAll();
    }

    public GameAudio.Sound myloadsnd(String s) {
        return this.audio.sound(s);
    }

    public void loadsnds(Graphics g) {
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
        while (i < 20) {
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
        // Resources decoded before the window opens; no browser status API.
    }

    public void doinits(Graphics g) {
        Color rbw;
        float hue;
        int sides = 72;
        int bot = 24;
        float hshift = 0.66f;
        float wt = 0.5f;
        int i = 0;
        while (i < this.grys.length) {
            this.grys[i] = this.blend(Color.gray, Color.darkGray, 1.0f - (float)i / (float)(this.grys.length - 1));
            ++i;
        }
        i = 0;
        while (i <= 5) {
            hue = (float)i / 10.0f + hshift;
            if (hue > 1.0f) {
                hue -= 1.0f;
            }
            rbw = this.blend(Color.white, new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f)), wt);
            this.flashc2[i] = this.blend(rbw, this.grayorange, (float)i / 5.0f);
            this.flashc[i] = this.blend(rbw, Color.white, (float)i / 5.0f);
            ++i;
        }
        i = 5;
        while (i <= 10) {
            hue = (float)i / 10.0f + hshift;
            if (hue > 1.0f) {
                hue -= 1.0f;
            }
            rbw = this.blend(Color.white, new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f)), wt);
            this.flashc2[i] = this.blend(this.grayorange, rbw, (float)(i - 5) / 5.0f);
            this.flashc[i] = this.blend(Color.white, rbw, (float)(i - 5) / 5.0f);
            ++i;
        }
        int left = sides;
        int right = this.cbw - sides;
        this.ra = new Rectangle(0, 0, sides, this.cbh - bot);
        this.rb = new Rectangle(sides, 0, this.cbw - sides * 2, this.cbh - bot);
        this.rc = new Rectangle(this.cbw - sides, 0, sides, this.cbh - bot);
        this.rd = new Rectangle(0, this.cbh - bot, sides, bot);
        this.re = new Rectangle(sides, this.cbh - bot, this.cbw - sides * 2, bot);
        this.rf = new Rectangle(this.cbw - sides, this.cbh - bot, sides, bot);
        int bw = 60;
        int bh = 20;
        this.rstartb = new Rectangle((this.ra.width - bw) / 2, (this.ra.height - bh) / 2 + 3, bw + 1, bh + 1);
        this.rstartb_orig = new Rectangle((this.ra.width - bw) / 2, (this.ra.height - bh) / 2 + 3, bw + 1, bh + 1);
        this.rac = this.ra.union(this.rc).union(this.rb);
        this.rbc = this.rb.union(this.rc);
        this.rab = this.ra.union(this.rb);
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
        this.shisim = this.image_from_epsstr(this.convert_from_rlelikecompressed_eps(this.shischars), this.shisw, this.shish, Color.black);
        this.jmim = this.createImage(this.jmimh, this.jmimw);
        Graphics go = this.jmim.getGraphics();
        go.setColor(Color.black);
        go.fillRect(0, 0, this.jmimh, this.jmimw);
        int k = 0;
        int j = 0;
        while (j < this.jmimh) {
            i = 0;
            while (i < this.jmimw) {
                if (this.jmarr[k] == '\u0001') {
                    go.setColor(Color.white);
                } else {
                    go.setColor(Color.black);
                }
                go.drawLine(this.jmimh - j, i, this.jmimh - j, i);
                ++i;
                ++k;
            }
            ++j;
        }
        this.jmim2 = this.createImage(this.jmimh, this.jmimw);
        go = this.jmim2.getGraphics();
        go.setColor(Color.darkGray);
        go.fillRect(0, 0, this.jmimh, this.jmimw);
        k = 0;
        j = 0;
        while (j < this.jmimh) {
            i = 0;
            while (i < this.jmimw) {
                if (this.jmarr[k] == '\u0001') {
                    go.setColor(Color.white);
                } else {
                    go.setColor(Color.darkGray);
                }
                go.drawLine(this.jmimh - j, i, this.jmimh - j, i);
                ++i;
                ++k;
            }
            ++j;
        }
        this.buildgame(24);
        this.sp(Integer.parseInt("0a", 16) + "");
    }

    public game1panel(GameAudio audio, GameClock clock, boolean loadsndsp, int crypt) {
        super();
        this.audio = audio;
        this.clock = clock;
        this.topgamelist = null; // The recovered HTML supplies no topgamers parameter.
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
        this.tstart = clock.millis();
        this.soundp = loadsndsp;
    }

    public void buildtimestr() {
        Date d = new Date(this.clock.wallMillis());
        this.hrs = d.getHours();
        this.mins = d.getMinutes();
        this.secs = d.getSeconds();
        String c = this.secs % 2 == 0 ? ":" : " ";
        this.curt = this.clock.millis();
        if (this.hrs > 12) {
            this.hrs -= 12;
        }
        if (this.hrs == 0) {
            this.hrs = 12;
        }
        this.timestr = this.hrs < 10 ? " " + this.hrs : "" + this.hrs;
        this.timestr = this.mins < 10 ? this.timestr + c + "0" + this.mins + c : this.timestr + c + this.mins + c;
        this.realsecs = this.secs;
        if (this.state == 1) {
            this.secs = (int)((this.curt - this.t_playstart) / 1000L);
        }
    }

    public void drawdecals(Graphics g) {
        this.fb(g);
        this.pr(g, this.rf);
        g.drawImage(this.shisim, this.rf.x + 3, this.rf.y + 6, this);
    }

    public void drawradar(Graphics g) {
        int y;
        int dx = 2;
        if (this.secsim == null) {
            this.secsim = this.createImage(this.re.width, this.re.height);
            Graphics gv = this.secsim.getGraphics();
            this.fb(gv);
            gv.fillRect(0, 0, this.re.width, this.re.height);
            y = this.th;
            gv.setColor(Color.gray);
            int i = 0;
            while (i < 60) {
                int x = (this.re.width - dx) * i / 60 + dx;
                if (i < 10) {
                    this.zdraws(gv, "0" + i, x, y, 2);
                } else {
                    this.zdraws(gv, "" + i, x, y, 2);
                }
                i += 5;
            }
        }
        int critw = this.re.width - dx;
        y = this.re.y + this.th;
        g.drawImage(this.secsim, this.re.x, this.re.y, this);
        if (this.state == 1) {
            long dt = this.curt - this.t_stchange;
            if (dt < this.dt_start) {
                g.setColor(Color.orange);
                double v = this.calcval1(dt, this.dt_start, 1);
                int j = (int)((1.0 - v) * (double)this.realsecs + 0.5);
                String secstr = j < 10 ? "0" + j : "" + j;
                this.zdraws(g, secstr, this.re.x + critw * j / 60 + dx, y, 2);
            }
            if (this.curtile >= 0) {
                g.setColor(Color.orange);
                String secstr = this.curtile < 10 ? "0" + this.curtile : "" + this.curtile;
                this.zdraws(g, secstr, this.re.x + critw * this.curtile / 60 + dx, y, 2);
            }
            if (this.secs >= 50) {
                g.setColor(Color.red);
            } else {
                g.setColor(Color.green);
            }
        } else {
            g.setColor(Color.orange);
        }
        if (this.secs <= 59) {
            String secstr = this.secs < 10 ? "0" + this.secs : "" + this.secs;
            this.zdraws(g, secstr, this.re.x + critw * this.secs / 60 + dx, y, 2);
            if (this.secs > 55) {
                this.zdraws(g, secstr, this.re.x - critw * (60 - this.secs) / 60, y, 2);
            }
        }
    }

    public void buildgame(int level) {
        int h;
        int w;
        int y;
        int i;
        int secdim = this.secstep = level;
        int ydim = this.ra.height / this.secstep;
        int lastyval = -1;
        float difficulty = 1.0f - (float)(level - this.minlevel) / (float)(this.maxlevel - this.minlevel);
        if (!this.rsinitp) {
            this.rsinitp = true;
            i = 0;
            while (i < 61) {
                this.rs[i] = new Rectangle();
                ++i;
            }
        }
        secdim = Math.max(this.ra.height / ydim, secdim);
        int x = this.ra.width;
        i = 0;
        while (i < 61) {
            this.xvs[i] = (int)(this.ran.nextFloat() * 4.0f + 0.5f) + 1;
            int yval = (int)(this.ran.nextFloat() * (float)(ydim - 1) + 0.5f);
            if (i == 0) {
                yval = ydim / 2;
            }
            this.yvalo = yval;
            if (i == 2) {
                while (this.yvalo == this.lastyvalo) {
                    yval = this.yvalo = (int)(this.ran.nextFloat() * (float)(ydim - 1) + 0.5f);
                }
            } else if (difficulty > 0.05f) {
                while (yval == lastyval) {
                    yval = (int)(this.ran.nextFloat() * (float)(ydim - 1) + 0.5f);
                }
            }
            this.lastyvalo = this.yvalo;
            y = yval * this.ra.height / ydim;
            w = difficulty < 0.15f ? secdim : this.xvs[i] * secdim;
            h = (yval + 1) * this.ra.height / ydim - y;
            this.rs[i].reshape(x, y, w, h);
            x += w + secdim;
            lastyval = yval;
            i += 2;
        }
        this.rs[0].y = this.rstartb.y + this.rstartb.height / 2 - this.rs[0].height / 2;
        i = 1;
        while (i < 60) {
            Rectangle r1 = this.rs[i - 1];
            Rectangle r2 = this.rs[i + 1];
            x = r1.x + r1.width;
            w = r2.x - x;
            y = Math.min(r1.y, r2.y);
            h = Math.max(r1.y + r1.height, r2.y + r2.height);
            this.rs[i] = new Rectangle(x, y, w, h -= y);
            i += 2;
        }
        this.x_gamestart = this.ra.width;
        this.x_gameend = this.rs[60].x + this.rs[60].width;
    }

    public void drawmaze(Graphics g) {
        g.getColor();
        g.translate(this.orgx, 0);
        int i = 0;
        while (i < this.rs.length) {
            Rectangle r = this.rs[i];
            this.pr(g, r);
            ++i;
        }
        g.translate(-this.orgx, 0);
    }

    public boolean pressedbut(Graphics g, String s) {
        long dt = this.curt - this.t_closedoor;
        if (dt < this.dt_start / 2L) {
            double v = this.calcval1(dt, this.dt_start / 2L, 4);
            this.rstartb.x = this.rstartb_orig.x - (int)((double)this.ra.width * (1.0 - v));
        } else {
            this.rstartb.x = this.rstartb_orig.x;
        }
        if (this.rstartb.inside(this.mx, this.my)) {
            g.setColor(Color.gray);
            this.prr(g, this.rstartb);
            this.fw(g);
            this.zdraws(g, s, this.rstartb.x + 30, this.rstartb.y + 4, 2);
            g.setColor(Color.white);
            g.setColor(Color.darkGray);
            if (this.mbutton) {
                this.frr(g, this.rstartb);
                return true;
            }
        } else {
            if (this.curt % 1000L > 500L) {
                this.fgr(g);
            } else {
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

    public void showstats(Graphics g) {
        if (this.totalscore > 0) {
            this.fred(g);
            this.zdraws(g, "" + this.totalscore + " L" + this.levelc, this.scoretx, this.scorety, 2);
        }
    }

    public void closedoorfinal(Graphics g, String s) {
        this.zdraws(g, s, this.cdx - 2, this.cdy, 2);
    }

    public void drawmsg(Graphics g, String s) {
        this.zdraws(g, s, this.cbx - s.length() * 11 / 2 - 2, this.cby, 2);
    }

    public boolean closedoor(Graphics g, String s, Color bgcol, Color fgcol, Color topcol, boolean drawmazep) {
        long dt = this.curt - this.t_stwinchange;
        if (dt < this.dt_start) {
            int screenw;
            this.t_winstart = this.curt;
            double v = this.calcval1(dt, this.dt_start, 4);
            g.setColor(bgcol);
            g.fillRect(0, 0, this.cbw, this.cbh);
            this.orgx = (int)((1.0 - v) * (double)this.orgx);
            g.translate(this.orgx, 0);
            g.setColor(Color.darkGray);
            this.pr(g, this.ra);
            this.ru.y = this.rbc.y;
            this.ru.height = this.rbc.height;
            this.ru.x = this.ra.width;
            this.ru.width = this.x_gameend - this.ra.width;
            this.ru.x += this.ru.width;
            this.ru.width = screenw = this.cbw - this.orgx;
            g.setColor(fgcol);
            int i = 0;
            while (i < this.rs.length) {
                Rectangle r = this.rs[i];
                this.pr(g, r);
                ++i;
            }
            g.translate(-this.orgx, 0);
            g.setColor(topcol);
            int x = (int)((1.0 - v) * (double)this.rbc.width + 0.5);
            g.fillRect(x + this.rb.x, this.rb.y, this.rbc.width, this.ra.height);
            this.cdx = x + this.cbx - s.length() * 11 / 2;
            this.cdy = this.cby;
            if (drawmazep) {
                this.fdkgr(g);
                this.drawmaze(g);
            }
            this.t_closedoor = this.curt;
            return false;
        }
        g.setColor(topcol);
        this.pr(g, this.rbc);
        this.cdx = this.cbx - s.length() * 11 / 2;
        this.cdy = this.cby;
        this.orgx = 0;
        if (drawmazep) {
            this.fdkgr(g);
            this.drawmaze(g);
        }
        return true;
    }

    public void newlevelready() {
        int i = 0;
        while (i < this.touchedp.length) {
            this.touchedp[i] = false;
            ++i;
        }
    }

    public void musicplay(int[] song) {
        int i = 0;
        while (i < this.songf.length) {
            this.songf[i] = false;
            ++i;
        }
        this.t_song = this.curt;
        this.mysong = song;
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

    public void drawgamefield(Graphics g) {
        this.musicservice();
        switch (this.state) {
            case 0: {
                g.setColor(Color.darkGray);
                this.pr(g, this.ra);
                this.fb(g);
                this.pr(g, this.rbc);
                g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, this);
                if (this.pressedbut(g, "GO")) {
                    this.state = 1;
                    this.t_stchange = this.curt;
                    // The original leaves this at zero on the very first GO,
                    // immediately triggering the 60-second timeout on modern dates.
                    this.t_playstart = this.curt;
                    this.lasttile = -1;
                    this.curtile = -1;
                    this.fb(g);
                    this.newlevelready();
                    this.lastmbutton = false;
                    if (this.totalscore == 0) {
                        this.buildgame(this.curlevel);
                    }
                } else if (this.totalscore == 0) {
                    this.fb(g);
                    long dwt = this.curt - this.lastwaitt;
                    if (dwt < this.waitdur) {
                        int gr = (int)(128.0 * Math.sin((double)dwt * Math.PI / (double)this.waitdur));
                        g.setColor(new Color(gr, gr, gr));
                    } else {
                        this.buildgame((int)(this.ran.nextFloat() * (float)(this.maxlevel - this.minlevel)) + this.minlevel);
                        this.lastwaitt = this.curt;
                    }
                    this.drawmaze(g);
                } else {
                    this.fdkgr(g);
                    this.drawmaze(g);
                }
                this.showstats(g);
                g.setColor(Color.orange);
                this.drawmsg(g, "START LEVEL " + this.levelc);
                return;
            }
            case 1: {
                int screenw;
                Rectangle r;
                boolean faultp = false;
                boolean draggingp = false;
                boolean losep = false;
                this.victoryp = false;
                if (this.mbutton) {
                    if (this.lastmbutton) {
                        this.orgx += this.mx - this.lastmx;
                    }
                    draggingp = true;
                }
                this.lastmx = this.mx;
                this.lastmy = this.my;
                this.lastmbutton = this.mbutton;
                this.fdkgr(g);
                int start = -1;
                int end = -1;
                int left = -this.orgx;
                int right = left + this.cbw;
                int mx2 = this.mx - this.orgx;
                int i = 0;
                int hittile = -1;
                while (i < this.rs.length) {
                    int x1 = this.rs[i].x;
                    int x2 = x1 + this.rs[i].width;
                    int y1 = this.rs[i].y;
                    int y2 = y1 + this.rs[i].height;
                    if (start == -1 && (x1 >= left || x2 >= left)) {
                        start = i;
                    }
                    if (end == -1 && (x1 >= right || x2 >= right)) {
                        end = i + 1;
                    }
                    if (mx2 >= x1 && mx2 < x2 && this.my >= y1 && this.my < y2) {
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
                    if (this.ra.inside(this.mx - this.orgx, this.my)) {
                        this.curtile = -1;
                    } else if (this.mx - this.orgx > this.x_gameend - this.curlevel) {
                        this.thisscore = 60 - this.secs;
                        this.victoryp = true;
                    } else {
                        this.curtile = -1;
                        faultp = true;
                    }
                } else {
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
                                i = this.curtile - 1;
                                while (i >= this.lasttile) {
                                    r = this.rs[i];
                                    if (r.y == this.r2.y) {
                                        if (this.touchedp[i]) {
                                            okayp = true;
                                            break;
                                        }
                                    } else {
                                        okayp = this.touchedp[i];
                                        break;
                                    }
                                    this.touchedp[i] = true;
                                    --i;
                                }
                                faultp = !okayp;
                            }
                        }
                    }
                } else if (this.curtile != this.lasttile) {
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
                    this.totalscore = this.thisscore + this.totalscore;
                    this.t_stwinchange = this.curt;
                }
                this.lasttile = this.curtile;
                g.translate(this.orgx, 0);
                this.fdkgr(g);
                g.fillRect(-this.orgx, 0, this.orgx + this.ra.width, this.ra.height);
                g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, this);
                this.ru.y = this.rbc.y;
                this.ru.height = this.rbc.height;
                this.ru.x = this.ra.width;
                this.ru.width = this.x_gameend - this.ra.width;
                if (faultp) {
                    if (draggingp) {
                        this.fgr(g);
                        g.setColor(this.rgray);
                        this.pr(g, this.ru);
                    } else {
                        this.fred(g);
                        this.pr(g, this.ru);
                        losep = true;
                    }
                } else if (draggingp) {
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
                    } else {
                        this.state = 4;
                        this.t_stwinchange = this.curt;
                        this.musicplay(this.song_fail);
                        --this.nlives;
                    }
                }
                r = this.ra;
                this.fdkgr(g);
                this.ru.x += this.ru.width;
                this.ru.width = this.ra.width;
                this.ru.width = screenw = this.cbw - this.orgx;
                if (this.highlc == null) {
                    g.setColor(this.grayorange);
                } else {
                    g.setColor(this.flashc2[this.highlci]);
                }
                this.pr(g, this.ru);
                this.fdkgr(g);
                i = start;
                while (i < end) {
                    r = this.rs[i];
                    if (i == this.curtile) {
                        if (i == this.secs) {
                            if (this.highlc == null) {
                                g.setColor(this.orgrnmix);
                            } else {
                                g.setColor(this.flashc2[this.highlci]);
                            }
                        } else {
                            this.touchedp[i] = true;
                            if (i > 51 && this.curtile <= i) {
                                if (this.highlc == null) {
                                    g.setColor(this.grayorange);
                                } else {
                                    g.setColor(this.flashc2[this.highlci]);
                                }
                                this.t_tile = this.t_curtile;
                            } else if (i % 4 == 3 && this.curtile <= i) {
                                if (this.highlc == null) {
                                    g.setColor(this.grayorange);
                                } else {
                                    g.setColor(this.flashc2[this.highlci]);
                                }
                                this.sptile = this.curtile;
                                this.t_tile = this.t_curtile;
                            } else {
                                g.setColor(Color.orange);
                            }
                        }
                        this.pr(g, r);
                        this.fltgr(g);
                        g.drawRect(r.x, r.y, r.width, r.height - 1);
                        this.fdkgr(g);
                    } else if (i == this.secs) {
                        g.setColor(this.ggray);
                        this.pr(g, r);
                        this.fdkgr(g);
                    } else {
                        if (i > 51) {
                            if (this.curtile < i) {
                                g.setColor(this.grys[i - 52]);
                            } else {
                                this.fdkgr(g);
                            }
                            this.pr(g, r);
                        } else if (i % 4 == 3 && this.curtile < i) {
                            g.setColor(Color.gray);
                            this.pr(g, r);
                        } else {
                            this.pr(g, r);
                        }
                        this.fltgr(g);
                        g.drawRect(r.x, r.y, r.width, r.height - 1);
                        this.fdkgr(g);
                    }
                    ++i;
                }
                this.fred(g);
                this.scorex = r.x + r.width + 3;
                this.scorey = r.y + (this.secstep - 14) / 2;
                this.zdraws(g, "" + (60 - this.secs), this.scorex, this.scorey, 2);
                g.translate(-this.orgx, 0);
                long dt = this.curt - this.t_stchange;
                if (dt < this.dt_start) {
                    this.fb(g);
                    this.t_playstart = this.curt;
                    double v = this.calcval1(dt, this.dt_start, 4);
                    int w = (int)((double)this.rbc.width * (1.0 - v) + 0.5);
                    g.fillRect(this.rbc.x + this.rbc.width - w, this.rbc.y, w, this.rbc.height);
                    int val = (int)((1.0 - v) * 64.0 + 64.0);
                    g.setColor(new Color(val, val, val));
                    int xw = (int)(v * (double)this.ra.width * 2.0);
                    this.prr(g, this.rstartb);
                    this.fw(g);
                    this.zdraws(g, "GO", this.rstartb.x + 30 - xw, this.rstartb.y + 4, 2);
                } else if (this.t_stchange > 0L) {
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
                long dt = this.curt - this.t_winstart;
                if (dt < this.dt_start * 3L) {
                    double v = this.calcval1(dt, this.dt_start * 3L, 4);
                    int dscore = (int)((1.0 - v) * (double)this.thisscore + 0.5);
                    this.zdraws(g, "" + (this.totalscore - dscore) + " L" + this.levelc, this.scoretx, this.scorety, 2);
                    g.setColor(this.blend(Color.red, Color.black, (float)(1.0 - v)));
                    this.zdraws(g, "" + dscore, this.cbw - 48, this.scorey, 2);
                } else {
                    this.zdraws(g, "" + this.totalscore, this.scoretx, this.scorety, 2);
                    this.state = 0;
                    this.orgx = 0;
                    ++this.levelc;
                    this.t_closedoor = this.curt;
                    if (this.curlevel == this.minlevel) {
                        this.curlevel = this.maxlevel;
                        this.levelc = 1;
                    } else {
                        this.curlevel -= this.decrlevel;
                    }
                    this.buildgame(this.curlevel);
                }
                g.setColor(Color.orange);
                this.closedoorfinal(g, s);
                return;
            }
            case 4: {
                String s = "" + this.nlives + " MORE";
                g.setColor(Color.darkGray);
                this.pr(g, this.rac);
                g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, this);
                if (this.closedoor(g, s, Color.lightGray, Color.darkGray, Color.black, true)) {
                    this.fdkgr(g);
                    this.drawmaze(g);
                    if (this.pressedbut(g, "GO")) {
                        this.orgx = 0;
                        this.state = 1;
                        this.t_stchange = this.curt;
                        this.lasttile = -1;
                        this.curtile = -1;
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
                g.drawImage(this.jmim, 3, this.ra.height - this.jmimw - 3, this);
                long dt = this.curt - this.t_winstart;
                if (dt < this.dt_start * 3L) {
                    double v = this.calcval1(dt, this.dt_start * 3L, 4);
                    this.zdraws(g, "" + this.totalscore + " L" + this.levelc, this.scoretx, this.scorety, 2);
                    g.setColor(this.blend(Color.black, Color.red, (float)(1.0 - v)));
                } else {
                    this.fred(g);
                    this.zdraws(g, "" + this.totalscore + " L" + this.levelc, this.scoretx, this.scorety, 2);
                }
                g.setColor(Color.orange);
                this.closedoorfinal(g, "GAME OVER");
                return;
            }
        }
        this.fb(g);
        this.br(g, this.rac);
    }

    public void dorestart() {
        this.orgx = 0;
        this.restartp = true;
    }

    public void drawtime(Graphics g) {
        this.fb(g);
        this.pr(g, this.rd);
        this.fred(g);
        g.setColor(Color.orange);
        this.zdraws(g, this.timestr, 2, this.rd.y + this.th, 2);
    }

    public void drawgamerlist(Graphics g) {
        this.fdkgr(g);
        this.pr(g, this.cb);
        g.drawImage(this.jmim2, 3, this.ra.height - this.jmimw - 3, this);
        this.fw(g);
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
            this.fw(g);
            int dx = g.getFontMetrics().stringWidth(this.names[i]);
            g.drawString(this.names[i], offx + x - 8 - dx, y);
            g.drawString(this.names[i], offx + x - 8 - dx - this.cbw, y);
            g.drawString(this.names[i], offx + x - 8 - dx + this.cbw, y);
            g.setColor(Color.orange);
            this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16, y - 7, 2);
            this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 - this.cbw, y - 7, 2);
            this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 + this.cbw, y - 7, 2);
            y += cr;
            ++i;
        }
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        if (this.offg == null) {
            return;
        }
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
                this.musicplay(this.song_sound);
            } else {
                gv.setColor(Color.white);
                gv.fillRect(0, 0, this.cbw, this.cbh);
                return;
            }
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
        long dt = this.curt - this.t_tile;
        if (dt <= 250L) {
            this.highlci = (int)(dt / 25L);
            this.highlc = this.flashc[this.highlci];
            this.fw(g);
        } else {
            this.highlc = null;
            this.fw(g);
        }
        this.pr(g, this.cb);
        if (this.topgamelist != null) {
            this.drawgamerlist(g);
        } else {
            this.drawgamefield(g);
        }
        this.drawradar(g);
        this.drawtime(g);
        this.drawdecals(g);
        g.setColor(Color.gray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        gv.drawImage(this.im, 0, 0, this);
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

    public Image image_from_epsstr(String shisstr, int shisw, int shish, Color c) {
        Image im = this.createImage(shisw, shish);
        Graphics sg = im.getGraphics();
        sg.setColor(c);
        sg.fillRect(0, 0, shisw, shish);
        int k = 0;
        while (k < shisw * shish) {
            int i = k % shisw;
            int j = k / shisw;
            int val = Integer.parseInt(shisstr.substring(k * 2, (k + 1) * 2), 16);
            sg.setColor(new Color(val, val, val));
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
}

import java.util.Random;

// 
// Decompiled by Procyon v0.6.0
// 

public final class perlinnoise
{
    private static final int P = 8;
    private static final int B = 256;
    private static final int M = 255;
    private static final int NP = 8;
    private static final int N = 256;
    private static final int NM = 255;
    private static int[] p;
    private static float[][] g2;
    private static float[] g1;
    private static int start;
    static float[][] points;
    static boolean initPoints;
    public static int seed;
    
    static {
        perlinnoise.p = new int[514];
        perlinnoise.g2 = new float[514][2];
        perlinnoise.g1 = new float[514];
        perlinnoise.start = 1;
        init();
        perlinnoise.points = new float[32][3];
        perlinnoise.initPoints = initPoints();
        perlinnoise.seed = 100;
    }
    
    private static float s_curve(float t) {
        t += t;
        return (float)(((t < 1.0f) ? Math.pow(t, 2.25) : (2.0 - Math.pow(2.0f - t, 2.25))) / 2.0);
    }
    
    public static float noise(final float x) {
        final float t = x + 256.0f;
        final int bx0 = (int)t & 0xFF;
        final int bx2 = bx0 + 1 & 0xFF;
        final float rx0 = t - (int)t;
        final float rx2 = rx0 - 1.0f;
        final float sx = s_curve(rx0);
        final float u = rx0 * perlinnoise.g1[perlinnoise.p[bx0]];
        final float v = rx2 * perlinnoise.g1[perlinnoise.p[bx2]];
        return lerp(sx, u, v);
    }
    
    public static float noise(final float x, final float y) {
        float t = x + 256.0f;
        final int bx0 = (int)t & 0xFF;
        final int bx2 = bx0 + 1 & 0xFF;
        final float rx0 = t - (int)t;
        final float rx2 = rx0 - 1.0f;
        t = y + 256.0f;
        final int by0 = (int)t & 0xFF;
        final int by2 = by0 + 1 & 0xFF;
        final float ry0 = t - (int)t;
        final float ry2 = ry0 - 1.0f;
        final int i = perlinnoise.p[bx0];
        final int j = perlinnoise.p[bx2];
        final int b00 = perlinnoise.p[i + by0];
        final int b2 = perlinnoise.p[j + by0];
        final int b3 = perlinnoise.p[i + by2];
        final int b4 = perlinnoise.p[j + by2];
        final float sx = s_curve(rx0);
        final float sy = s_curve(ry0);
        float[] q = perlinnoise.g2[b00];
        float u = rx0 * q[0] + ry0 * q[1];
        q = perlinnoise.g2[b2];
        float v = rx2 * q[0] + ry0 * q[1];
        final float a = lerp(sx, u, v);
        q = perlinnoise.g2[b3];
        u = rx0 * q[0] + ry2 * q[1];
        q = perlinnoise.g2[b4];
        v = rx2 * q[0] + ry2 * q[1];
        final float b5 = lerp(sx, u, v);
        return lerp(sy, a, b5);
    }
    
    static float noise(final float x, final float y, final float z) {
        int bx = (int)Math.IEEEremainder(Math.floor(x), 256.0);
        if (bx < 0) {
            bx += 256;
        }
        final float rx0 = x - (float)Math.floor(x);
        final float rx2 = rx0 - 1.0f;
        int by = (int)Math.IEEEremainder(Math.floor(y), 256.0);
        if (by < 0) {
            by += 256;
        }
        final float ry0 = y - (float)Math.floor(y);
        final float ry2 = ry0 - 1.0f;
        int bz = (int)Math.IEEEremainder(Math.floor(z), 256.0);
        if (bz < 0) {
            bz += 256;
        }
        float rz = z - (float)Math.floor(z);
        if (bx < 0 || bx >= 514) {
            System.out.println(bx);
        }
        final int b0 = perlinnoise.p[bx];
        ++bx;
        final int b2 = perlinnoise.p[bx];
        final int b3 = perlinnoise.p[b0 + by];
        final int b4 = perlinnoise.p[b2 + by];
        ++by;
        final int b5 = perlinnoise.p[b0 + by];
        final int b6 = perlinnoise.p[b2 + by];
        final float sx = s_curve(rx0);
        final float sy = s_curve(ry0);
        final float sz = s_curve(rz);
        float[] q = G(b3 + bz);
        float u = rx0 * q[0] + ry0 * q[1] + rz * q[2];
        q = G(b4 + bz);
        float v = rx2 * q[0] + ry0 * q[1] + rz * q[2];
        float a = lerp(sx, u, v);
        q = G(b5 + bz);
        u = rx0 * q[0] + ry2 * q[1] + rz * q[2];
        q = G(b6 + bz);
        v = rx2 * q[0] + ry2 * q[1] + rz * q[2];
        float b7 = lerp(sx, u, v);
        final float c = lerp(sy, a, b7);
        ++bz;
        --rz;
        q = G(b3 + bz);
        u = rx0 * q[0] + ry0 * q[1] + rz * q[2];
        q = G(b4 + bz);
        v = rx2 * q[0] + ry0 * q[1] + rz * q[2];
        a = lerp(sx, u, v);
        q = G(b5 + bz);
        u = rx0 * q[0] + ry2 * q[1] + rz * q[2];
        q = G(b6 + bz);
        v = rx2 * q[0] + ry2 * q[1] + rz * q[2];
        b7 = lerp(sx, u, v);
        final float d = lerp(sy, a, b7);
        return lerp(sz, c, d);
    }
    
    static float[] G(final int i) {
        return perlinnoise.points[i % 32];
    }
    
    static boolean initPoints() {
        final float[] array = perlinnoise.points[3];
        final int n2 = 0;
        final float[] array2 = perlinnoise.points[3];
        final int n3 = 1;
        final float[] array3 = perlinnoise.points[3];
        final int n4 = 2;
        final float n5 = (float)Math.sqrt(0.3333333333333333);
        array3[n4] = n5;
        array[n2] = (array2[n3] = n5);
        final float r = (float)Math.sqrt(0.5);
        final float s = (float)Math.sqrt(2.0f + r + r);
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 3; ++j) {
                perlinnoise.points[i][j] = ((i == j) ? (1.0f + r + r) : r) / s;
            }
        }
        for (int k = 0; k <= 1; ++k) {
            for (int l = 0; l <= 1; ++l) {
                for (int m = 0; m <= 1; ++m) {
                    final int n = k + l * 2 + m * 4;
                    if (n > 0) {
                        for (int m2 = 0; m2 < 4; ++m2) {
                            perlinnoise.points[4 * n + m2][0] = ((k == 0) ? 1 : -1) * perlinnoise.points[m2][0];
                            perlinnoise.points[4 * n + m2][1] = ((l == 0) ? 1 : -1) * perlinnoise.points[m2][1];
                            perlinnoise.points[4 * n + m2][2] = ((m == 0) ? 1 : -1) * perlinnoise.points[m2][2];
                        }
                    }
                }
            }
        }
        return true;
    }
    
    private static void init() {
        final Random r = new Random(perlinnoise.seed);
        int i;
        for (i = 0; i < 256; ++i) {
            perlinnoise.p[i] = i;
            perlinnoise.g1[i] = 2.0f * r.nextFloat() - 1.0f;
            float u;
            float v;
            do {
                u = 2.0f * r.nextFloat() - 1.0f;
                v = 2.0f * r.nextFloat() - 1.0f;
            } while (u * u + v * v > 1.0f || Math.abs(u) > 2.5 * Math.abs(v) || Math.abs(v) > 2.5 * Math.abs(u) || Math.abs(Math.abs(u) - Math.abs(v)) < 0.4);
            perlinnoise.g2[i][0] = u;
            perlinnoise.g2[i][1] = v;
            normalize2(perlinnoise.g2[i]);
            float w;
            float Hi;
            float Lo;
            float U;
            float V;
            float W;
            do {
                u = 2.0f * r.nextFloat() - 1.0f;
                v = 2.0f * r.nextFloat() - 1.0f;
                w = 2.0f * r.nextFloat() - 1.0f;
                U = Math.abs(u);
                V = Math.abs(v);
                W = Math.abs(w);
                Lo = Math.min(U, Math.min(V, W));
                Hi = Math.max(U, Math.max(V, W));
            } while (u * u + v * v + w * w > 1.0f || Hi > 4.0f * Lo || Math.min(Math.abs(U - V), Math.min(Math.abs(U - W), Math.abs(V - W))) < 0.2);
        }
        while (--i > 0) {
            final int k = perlinnoise.p[i];
            final int j = (int)(r.nextLong() & 0xFFL);
            perlinnoise.p[i] = perlinnoise.p[j];
            perlinnoise.p[j] = k;
        }
        for (i = 0; i < 258; ++i) {
            perlinnoise.p[256 + i] = perlinnoise.p[i];
            perlinnoise.g1[256 + i] = perlinnoise.g1[i];
            for (int j = 0; j < 2; ++j) {
                perlinnoise.g2[256 + i][j] = perlinnoise.g2[i][j];
            }
        }
    }
    
    private static void normalize2(final float[] v) {
        final float s = (float)Math.sqrt(v[0] * v[0] + v[1] * v[1]);
        v[0] /= s;
        v[1] /= s;
    }
    
    public static float lerp(final float t, final float a, final float b) {
        return a + t * (b - a);
    }
}

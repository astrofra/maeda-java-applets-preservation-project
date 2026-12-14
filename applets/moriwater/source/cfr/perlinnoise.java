/*
 * Decompiled with CFR 0.152.
 */
import java.util.Random;

public final class perlinnoise {
    private static final int P = 8;
    private static final int B = 256;
    private static final int M = 255;
    private static final int NP = 8;
    private static final int N = 256;
    private static final int NM = 255;
    private static int[] p = new int[514];
    private static float[][] g2 = new float[514][2];
    private static float[] g1 = new float[514];
    private static int start = 1;
    static float[][] points;
    static boolean initPoints;
    public static int seed;

    static {
        perlinnoise.init();
        points = new float[32][3];
        initPoints = perlinnoise.initPoints();
        seed = 100;
    }

    private static float s_curve(float t) {
        return (float)(((t += t) < 1.0f ? Math.pow(t, 2.25) : 2.0 - Math.pow(2.0f - t, 2.25)) / 2.0);
    }

    public static float noise(float x) {
        float t = x + 256.0f;
        int bx0 = (int)t & 0xFF;
        int bx1 = bx0 + 1 & 0xFF;
        float rx0 = t - (float)((int)t);
        float rx1 = rx0 - 1.0f;
        float sx = perlinnoise.s_curve(rx0);
        float u = rx0 * g1[p[bx0]];
        float v = rx1 * g1[p[bx1]];
        return perlinnoise.lerp(sx, u, v);
    }

    public static float noise(float x, float y) {
        float t = x + 256.0f;
        int bx0 = (int)t & 0xFF;
        int bx1 = bx0 + 1 & 0xFF;
        float rx0 = t - (float)((int)t);
        float rx1 = rx0 - 1.0f;
        t = y + 256.0f;
        int by0 = (int)t & 0xFF;
        int by1 = by0 + 1 & 0xFF;
        float ry0 = t - (float)((int)t);
        float ry1 = ry0 - 1.0f;
        int i = p[bx0];
        int j = p[bx1];
        int b00 = p[i + by0];
        int b10 = p[j + by0];
        int b01 = p[i + by1];
        int b11 = p[j + by1];
        float sx = perlinnoise.s_curve(rx0);
        float sy = perlinnoise.s_curve(ry0);
        float[] q = g2[b00];
        float u = rx0 * q[0] + ry0 * q[1];
        q = g2[b10];
        float v = rx1 * q[0] + ry0 * q[1];
        float a = perlinnoise.lerp(sx, u, v);
        q = g2[b01];
        u = rx0 * q[0] + ry1 * q[1];
        q = g2[b11];
        v = rx1 * q[0] + ry1 * q[1];
        float b = perlinnoise.lerp(sx, u, v);
        return perlinnoise.lerp(sy, a, b);
    }

    static float noise(float x, float y, float z) {
        int bx = (int)Math.IEEEremainder(Math.floor(x), 256.0);
        if (bx < 0) {
            bx += 256;
        }
        float rx0 = x - (float)Math.floor(x);
        float rx1 = rx0 - 1.0f;
        int by = (int)Math.IEEEremainder(Math.floor(y), 256.0);
        if (by < 0) {
            by += 256;
        }
        float ry0 = y - (float)Math.floor(y);
        float ry1 = ry0 - 1.0f;
        int bz = (int)Math.IEEEremainder(Math.floor(z), 256.0);
        if (bz < 0) {
            bz += 256;
        }
        float rz = z - (float)Math.floor(z);
        if (bx < 0 || bx >= 514) {
            System.out.println(bx);
        }
        int b0 = p[bx];
        int b1 = p[++bx];
        int b00 = p[b0 + by];
        int b10 = p[b1 + by];
        int b01 = p[b0 + ++by];
        int b11 = p[b1 + by];
        float sx = perlinnoise.s_curve(rx0);
        float sy = perlinnoise.s_curve(ry0);
        float sz = perlinnoise.s_curve(rz);
        float[] q = perlinnoise.G(b00 + bz);
        float u = rx0 * q[0] + ry0 * q[1] + rz * q[2];
        q = perlinnoise.G(b10 + bz);
        float v = rx1 * q[0] + ry0 * q[1] + rz * q[2];
        float a = perlinnoise.lerp(sx, u, v);
        q = perlinnoise.G(b01 + bz);
        u = rx0 * q[0] + ry1 * q[1] + rz * q[2];
        q = perlinnoise.G(b11 + bz);
        v = rx1 * q[0] + ry1 * q[1] + rz * q[2];
        float b = perlinnoise.lerp(sx, u, v);
        float c = perlinnoise.lerp(sy, a, b);
        q = perlinnoise.G(b00 + ++bz);
        u = rx0 * q[0] + ry0 * q[1] + (rz -= 1.0f) * q[2];
        q = perlinnoise.G(b10 + bz);
        v = rx1 * q[0] + ry0 * q[1] + rz * q[2];
        a = perlinnoise.lerp(sx, u, v);
        q = perlinnoise.G(b01 + bz);
        u = rx0 * q[0] + ry1 * q[1] + rz * q[2];
        q = perlinnoise.G(b11 + bz);
        v = rx1 * q[0] + ry1 * q[1] + rz * q[2];
        b = perlinnoise.lerp(sx, u, v);
        float d = perlinnoise.lerp(sy, a, b);
        return perlinnoise.lerp(sz, c, d);
    }

    static float[] G(int i) {
        return points[i % 32];
    }

    static boolean initPoints() {
        float f = (float)Math.sqrt(0.3333333333333333);
        perlinnoise.points[3][2] = f;
        perlinnoise.points[3][1] = f;
        perlinnoise.points[3][0] = f;
        float r = (float)Math.sqrt(0.5);
        float s = (float)Math.sqrt(2.0f + r + r);
        int i = 0;
        while (i < 3) {
            int j = 0;
            while (j < 3) {
                perlinnoise.points[i][j] = (i == j ? 1.0f + r + r : r) / s;
                ++j;
            }
            ++i;
        }
        int i2 = 0;
        while (i2 <= 1) {
            int j = 0;
            while (j <= 1) {
                int k = 0;
                while (k <= 1) {
                    int n = i2 + j * 2 + k * 4;
                    if (n > 0) {
                        int m = 0;
                        while (m < 4) {
                            perlinnoise.points[4 * n + m][0] = (float)(i2 == 0 ? 1 : -1) * points[m][0];
                            perlinnoise.points[4 * n + m][1] = (float)(j == 0 ? 1 : -1) * points[m][1];
                            perlinnoise.points[4 * n + m][2] = (float)(k == 0 ? 1 : -1) * points[m][2];
                            ++m;
                        }
                    }
                    ++k;
                }
                ++j;
            }
            ++i2;
        }
        return true;
    }

    private static void init() {
        int j;
        Random r = new Random(seed);
        int i = 0;
        while (i < 256) {
            float W;
            float V;
            float U;
            float Lo;
            float Hi;
            float w;
            float v;
            float u;
            perlinnoise.p[i] = i;
            perlinnoise.g1[i] = 2.0f * r.nextFloat() - 1.0f;
            while ((u = 2.0f * r.nextFloat() - 1.0f) * u + (v = 2.0f * r.nextFloat() - 1.0f) * v > 1.0f || (double)Math.abs(u) > 2.5 * (double)Math.abs(v) || (double)Math.abs(v) > 2.5 * (double)Math.abs(u) || (double)Math.abs(Math.abs(u) - Math.abs(v)) < 0.4) {
            }
            perlinnoise.g2[i][0] = u;
            perlinnoise.g2[i][1] = v;
            perlinnoise.normalize2(g2[i]);
            do {
                u = 2.0f * r.nextFloat() - 1.0f;
                v = 2.0f * r.nextFloat() - 1.0f;
                w = 2.0f * r.nextFloat() - 1.0f;
                U = Math.abs(u);
                V = Math.abs(v);
                W = Math.abs(w);
                Lo = Math.min(U, Math.min(V, W));
                Hi = Math.max(U, Math.max(V, W));
            } while (u * u + v * v + w * w > 1.0f || Hi > 4.0f * Lo || (double)Math.min(Math.abs(U - V), Math.min(Math.abs(U - W), Math.abs(V - W))) < 0.2);
            ++i;
        }
        while (--i > 0) {
            int k = p[i];
            j = (int)(r.nextLong() & 0xFFL);
            perlinnoise.p[i] = p[j];
            perlinnoise.p[j] = k;
        }
        i = 0;
        while (i < 258) {
            perlinnoise.p[256 + i] = p[i];
            perlinnoise.g1[256 + i] = g1[i];
            j = 0;
            while (j < 2) {
                perlinnoise.g2[256 + i][j] = g2[i][j];
                ++j;
            }
            ++i;
        }
    }

    private static void normalize2(float[] v) {
        float s = (float)Math.sqrt(v[0] * v[0] + v[1] * v[1]);
        v[0] = v[0] / s;
        v[1] = v[1] / s;
    }

    public static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }
}


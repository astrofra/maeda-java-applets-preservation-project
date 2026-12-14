/*
 * Decompiled with CFR 0.152.
 */
public class VirtualSphere {
    static float Length3D(CPoint3D a) {
        return (float)Math.sqrt(a.x * a.x + a.y * a.y + a.z * a.z);
    }

    static void CrossProduct3D(CPoint3D a, CPoint3D b, CPoint3D aCrossB) {
        aCrossB.x = a.y * b.z - a.z * b.y;
        aCrossB.y = a.z * b.x - a.x * b.z;
        aCrossB.z = a.x * b.y - a.y * b.x;
    }

    static float DotProduct3D(CPoint3D a, CPoint3D b) {
        return a.x * b.x + a.y * b.y + a.z * b.z;
    }

    void MultiplyMatrix(float[][] a, float[][] b, float[][] aTimesB) {
        int i = 3;
        while (i >= 0) {
            int j = 3;
            while (j >= 0) {
                float sum = 0.0f;
                int k = 3;
                while (k >= 0) {
                    sum += a[i][k] * b[k][j];
                    --k;
                }
                aTimesB[i][j] = sum;
                --j;
            }
            --i;
        }
    }

    void CopyMatrix(float[][] fromMatrix, float[][] toMatrix) {
        int i = 0;
        while (i < 4) {
            int j = 0;
            while (j < 4) {
                toMatrix[i][j] = fromMatrix[i][j];
                ++j;
            }
            ++i;
        }
    }

    void vectmatMult(float[] v, float[][] m, float[] dv) {
        dv[0] = m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2] + m[0][3] * v[3];
        dv[1] = m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2] + m[1][3] * v[3];
        dv[2] = m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2] + m[2][3] * v[3];
        dv[3] = m[3][0] * v[0] + m[3][1] * v[1] + m[3][2] * v[2] + m[3][3] * v[3];
    }

    void vectmatMultoff(float[] v, float[][] m, float[] dv, int dvoff) {
        dv[dvoff] = m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2] + m[0][3] * v[3];
        dv[1 + dvoff] = m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2] + m[1][3] * v[3];
        dv[2 + dvoff] = m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2] + m[2][3] * v[3];
        dv[3 + dvoff] = m[3][0] * v[0] + m[3][1] * v[1] + m[3][2] * v[2] + m[3][3] * v[3];
    }

    void Normalize3D(CPoint3D v) {
        double length = Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z);
        if (length > 0.0) {
            v.x = (float)((double)v.x / length);
            v.y = (float)((double)v.y / length);
            v.z = (float)((double)v.z / length);
        } else {
            v.z = 0.0f;
            v.y = 0.0f;
            v.x = 0.0f;
        }
    }

    void UnitCrossProduct3D(CPoint3D a, CPoint3D b, CPoint3D aCrossB) {
        VirtualSphere.CrossProduct3D(a, b, aCrossB);
        this.Normalize3D(aCrossB);
    }

    void OrthogonalizeRotationMatrix(float[][] matrix) {
        CPoint3D xAxis = new CPoint3D();
        CPoint3D yAxis = new CPoint3D();
        CPoint3D zAxis = new CPoint3D();
        yAxis.x = matrix[1][0];
        yAxis.y = matrix[1][1];
        yAxis.z = matrix[1][2];
        zAxis.x = matrix[2][0];
        zAxis.y = matrix[2][1];
        zAxis.z = matrix[2][2];
        this.Normalize3D(yAxis);
        this.UnitCrossProduct3D(yAxis, zAxis, xAxis);
        this.UnitCrossProduct3D(xAxis, yAxis, zAxis);
        matrix[0][0] = xAxis.x;
        matrix[0][1] = xAxis.y;
        matrix[0][2] = xAxis.z;
        matrix[1][0] = yAxis.x;
        matrix[1][1] = yAxis.y;
        matrix[1][2] = yAxis.z;
        matrix[2][0] = zAxis.x;
        matrix[2][1] = zAxis.y;
        matrix[2][2] = zAxis.z;
    }

    void TransformPointsMatrix(float[] pts, int npoints, float[][] mat, float[] newpts) {
        float[] vect = new float[4];
        float[] dvect = new float[4];
        vect[3] = 0.0f;
        int i = 0;
        while (i < npoints) {
            vect[0] = pts[i * 4];
            vect[1] = pts[i * 4 + 1];
            vect[2] = pts[i * 4 + 2];
            this.vectmatMultoff(vect, mat, newpts, i * 4);
            ++i;
        }
    }

    void SetRotationMatrix(float[][] rotationMatrix, CPoint3D op, CPoint3D oq) {
        CPoint3D a = new CPoint3D();
        VirtualSphere.CrossProduct3D(op, oq, a);
        float s = VirtualSphere.Length3D(a);
        float c = VirtualSphere.DotProduct3D(op, oq);
        float t = 1.0f - c;
        if (s > 0.0f) {
            a.x /= s;
            a.y /= s;
            a.z /= s;
        }
        float ax = a.x;
        float ay = a.y;
        float az = a.z;
        float ax2 = ax * ax;
        float ay2 = ay * ay;
        float az2 = az * az;
        rotationMatrix[0][0] = t * ax2 + c;
        rotationMatrix[0][1] = t * ax * ay + s * az;
        rotationMatrix[0][2] = t * ax * az - s * ay;
        rotationMatrix[1][0] = t * ax * ay - s * az;
        rotationMatrix[1][1] = t * ay2 + c;
        rotationMatrix[1][2] = t * ay * az + s * ax;
        rotationMatrix[2][0] = t * ax * az + s * ay;
        rotationMatrix[2][1] = t * ay * az - s * ax;
        rotationMatrix[2][2] = t * az2 + c;
        rotationMatrix[3][2] = 0.0f;
        rotationMatrix[3][1] = 0.0f;
        rotationMatrix[3][0] = 0.0f;
        rotationMatrix[2][3] = 0.0f;
        rotationMatrix[1][3] = 0.0f;
        rotationMatrix[0][3] = 0.0f;
        rotationMatrix[3][3] = 1.0f;
    }

    void vscalc(Point p, Point q, Point cueCenter, int cueRadius, float[][] rotationMatrix) {
        CPoint3D op = new CPoint3D();
        CPoint3D oq = new CPoint3D();
        this.PointOnUnitSphere(p, cueCenter, cueRadius, op);
        this.PointOnUnitSphere(q, cueCenter, cueRadius, oq);
        this.SetRotationMatrix(rotationMatrix, op, oq);
    }

    void PointOnUnitSphere(Point p, Point cueCenter, int cueRadius, CPoint3D v) {
        v.x = (float)(-(p.x - cueCenter.x)) / (float)cueRadius;
        v.y = (float)(-(p.y - cueCenter.y)) / (float)cueRadius;
        float lengthSqared = v.x * v.x + v.y * v.y;
        if ((double)lengthSqared < 1.0) {
            v.z = (float)Math.sqrt(1.0 - (double)lengthSqared);
        } else {
            float length = (float)Math.sqrt(lengthSqared);
            v.x /= length;
            v.y /= length;
            v.z = 0.0f;
        }
    }
}


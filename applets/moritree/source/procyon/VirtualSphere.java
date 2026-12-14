// 
// Decompiled by Procyon v0.6.0
// 

public class VirtualSphere
{
    static float Length3D(final CPoint3D a) {
        return (float)Math.sqrt(a.x * a.x + a.y * a.y + a.z * a.z);
    }
    
    static void CrossProduct3D(final CPoint3D a, final CPoint3D b, final CPoint3D aCrossB) {
        aCrossB.x = a.y * b.z - a.z * b.y;
        aCrossB.y = a.z * b.x - a.x * b.z;
        aCrossB.z = a.x * b.y - a.y * b.x;
    }
    
    static float DotProduct3D(final CPoint3D a, final CPoint3D b) {
        return a.x * b.x + a.y * b.y + a.z * b.z;
    }
    
    void MultiplyMatrix(final float[][] a, final float[][] b, final float[][] aTimesB) {
        for (int i = 3; i >= 0; --i) {
            for (int j = 3; j >= 0; --j) {
                float sum = 0.0f;
                for (int k = 3; k >= 0; --k) {
                    sum += a[i][k] * b[k][j];
                }
                aTimesB[i][j] = sum;
            }
        }
    }
    
    void CopyMatrix(final float[][] fromMatrix, final float[][] toMatrix) {
        for (int i = 0; i < 4; ++i) {
            for (int j = 0; j < 4; ++j) {
                toMatrix[i][j] = fromMatrix[i][j];
            }
        }
    }
    
    void vectmatMult(final float[] v, final float[][] m, final float[] dv) {
        dv[0] = m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2] + m[0][3] * v[3];
        dv[1] = m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2] + m[1][3] * v[3];
        dv[2] = m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2] + m[2][3] * v[3];
        dv[3] = m[3][0] * v[0] + m[3][1] * v[1] + m[3][2] * v[2] + m[3][3] * v[3];
    }
    
    void vectmatMultoff(final float[] v, final float[][] m, final float[] dv, final int dvoff) {
        dv[dvoff] = m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2] + m[0][3] * v[3];
        dv[1 + dvoff] = m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2] + m[1][3] * v[3];
        dv[2 + dvoff] = m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2] + m[2][3] * v[3];
        dv[3 + dvoff] = m[3][0] * v[0] + m[3][1] * v[1] + m[3][2] * v[2] + m[3][3] * v[3];
    }
    
    void Normalize3D(final CPoint3D v) {
        final double length = Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z);
        if (length > 0.0) {
            v.x /= (float)length;
            v.y /= (float)length;
            v.z /= (float)length;
        }
        else {
            final float x = 0.0f;
            v.z = x;
            v.y = x;
            v.x = x;
        }
    }
    
    void UnitCrossProduct3D(final CPoint3D a, final CPoint3D b, final CPoint3D aCrossB) {
        CrossProduct3D(a, b, aCrossB);
        this.Normalize3D(aCrossB);
    }
    
    void OrthogonalizeRotationMatrix(final float[][] matrix) {
        final CPoint3D xAxis = new CPoint3D();
        final CPoint3D yAxis = new CPoint3D();
        final CPoint3D zAxis = new CPoint3D();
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
    
    void TransformPointsMatrix(final float[] pts, final int npoints, final float[][] mat, final float[] newpts) {
        final float[] vect = new float[4];
        final float[] dvect = new float[4];
        vect[3] = 0.0f;
        for (int i = 0; i < npoints; ++i) {
            vect[0] = pts[i * 4];
            vect[1] = pts[i * 4 + 1];
            vect[2] = pts[i * 4 + 2];
            this.vectmatMultoff(vect, mat, newpts, i * 4);
        }
    }
    
    void SetRotationMatrix(final float[][] rotationMatrix, final CPoint3D op, final CPoint3D oq) {
        final CPoint3D a = new CPoint3D();
        CrossProduct3D(op, oq, a);
        final float s = Length3D(a);
        final float c = DotProduct3D(op, oq);
        final float t = 1.0f - c;
        if (s > 0.0f) {
            final CPoint3D cPoint3D = a;
            cPoint3D.x /= s;
            final CPoint3D cPoint3D2 = a;
            cPoint3D2.y /= s;
            final CPoint3D cPoint3D3 = a;
            cPoint3D3.z /= s;
        }
        final float ax = a.x;
        final float ay = a.y;
        final float az = a.z;
        final float ax2 = ax * ax;
        final float ay2 = ay * ay;
        final float az2 = az * az;
        rotationMatrix[0][0] = t * ax2 + c;
        rotationMatrix[0][1] = t * ax * ay + s * az;
        rotationMatrix[0][2] = t * ax * az - s * ay;
        rotationMatrix[1][0] = t * ax * ay - s * az;
        rotationMatrix[1][1] = t * ay2 + c;
        rotationMatrix[1][2] = t * ay * az + s * ax;
        rotationMatrix[2][0] = t * ax * az + s * ay;
        rotationMatrix[2][1] = t * ay * az - s * ax;
        rotationMatrix[2][2] = t * az2 + c;
        final float[] array = rotationMatrix[0];
        final int n = 3;
        final float[] array2 = rotationMatrix[1];
        final int n2 = 3;
        final float[] array3 = rotationMatrix[2];
        final int n3 = 3;
        final float[] array4 = rotationMatrix[3];
        final int n4 = 0;
        final float[] array5 = rotationMatrix[3];
        final int n5 = 1;
        final float[] array6 = rotationMatrix[3];
        final int n6 = 2;
        final float n7 = 0.0f;
        array5[n5] = (array6[n6] = n7);
        array3[n3] = (array4[n4] = n7);
        array[n] = (array2[n2] = n7);
        rotationMatrix[3][3] = 1.0f;
    }
    
    void vscalc(final Point p, final Point q, final Point cueCenter, final int cueRadius, final float[][] rotationMatrix) {
        final CPoint3D op = new CPoint3D();
        final CPoint3D oq = new CPoint3D();
        this.PointOnUnitSphere(p, cueCenter, cueRadius, op);
        this.PointOnUnitSphere(q, cueCenter, cueRadius, oq);
        this.SetRotationMatrix(rotationMatrix, op, oq);
    }
    
    void PointOnUnitSphere(final Point p, final Point cueCenter, final int cueRadius, final CPoint3D v) {
        v.x = -(p.x - cueCenter.x) / (float)cueRadius;
        v.y = -(p.y - cueCenter.y) / (float)cueRadius;
        final float lengthSqared = v.x * v.x + v.y * v.y;
        if (lengthSqared < 1.0) {
            v.z = (float)Math.sqrt(1.0 - lengthSqared);
        }
        else {
            final float length = (float)Math.sqrt(lengthSqared);
            v.x /= length;
            v.y /= length;
            v.z = 0.0f;
        }
    }
}

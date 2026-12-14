package a;

import android.os.Build;
import android.os.Bundle;
import android.os.Trace;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.lifecycle.p0;
import b3.b;
import b3.p;
import com.google.crypto.tink.shaded.protobuf.b0;
import com.google.crypto.tink.shaded.protobuf.d;
import com.google.crypto.tink.shaded.protobuf.d0;
import com.google.crypto.tink.shaded.protobuf.e0;
import com.google.crypto.tink.shaded.protobuf.f1;
import com.google.crypto.tink.shaded.protobuf.g0;
import com.google.crypto.tink.shaded.protobuf.i1;
import com.google.crypto.tink.shaded.protobuf.u1;
import d5.w;
import f6.c0;
import f6.k;
import f6.x;
import g1.f;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import k8.h;
import l1.c;
import l7.j;
import l7.v;
import l7.z;
import p0.f0;
import p0.l0;
import p0.m;
import p0.o;
import p0.y1;
import s0.g;
import y6.e;
import z1.t;
import z6.l;
import z6.q;
import z6.s;

/* JADX INFO: compiled from: r8-map-id-8806ed36a6b626a2380e110dc1acc221e6681f836b1c8c916b0d9fe73dbf3f01 */
/* JADX INFO: loaded from: classes.dex */
public abstract class a {
    public static final Integer A(g gVar, o oVar, int i9, int i10) {
        Integer numA;
        int[] iArr = gVar.f7371b;
        while (true) {
            if (i9 >= i10) {
                return null;
            }
            int i11 = iArr[(i9 * 5) + 3] + i9;
            if (gVar.j(i9) && gVar.i(i9) == 206 && j.a(gVar.p(iArr, i9), m.f6539e)) {
                Object objH = gVar.h(i9, 0);
                l0 l0Var = objH instanceof l0 ? (l0) objH : null;
                y1 y1Var = l0Var != null ? l0Var.f6521a : null;
                f0 f0Var = y1Var instanceof f0 ? (f0) y1Var : null;
                if (f0Var != null && f0Var.f6451d.equals(oVar)) {
                    return Integer.valueOf(i9);
                }
            }
            if (gVar.d(i9) && (numA = A(gVar, oVar, i9 + 1, i11)) != null) {
                return Integer.valueOf(numA.intValue());
            }
            i9 = i11;
        }
    }

    public static long B(int i9, int i10, int i11, int i12) {
        int i13 = 262142;
        int iMin = Math.min(i11, 262142);
        int iMin2 = i12 == Integer.MAX_VALUE ? Integer.MAX_VALUE : Math.min(i12, 262142);
        int i14 = iMin2 == Integer.MAX_VALUE ? iMin : iMin2;
        if (i14 >= 8191) {
            if (i14 < 32767) {
                i13 = 65534;
            } else if (i14 < 65535) {
                i13 = 32766;
            } else {
                if (i14 >= 262143) {
                    b.l(i14);
                    o4.o.i();
                    return 0L;
                }
                i13 = 8190;
            }
        }
        return b.a(Math.min(i13, i9), i10 != Integer.MAX_VALUE ? Math.min(i13, i10) : Integer.MAX_VALUE, iMin, iMin2);
    }

    public static long C(int i9, int i10, int i11, int i12) {
        int i13 = 262142;
        int iMin = Math.min(i9, 262142);
        int iMin2 = i10 == Integer.MAX_VALUE ? Integer.MAX_VALUE : Math.min(i10, 262142);
        int i14 = iMin2 == Integer.MAX_VALUE ? iMin : iMin2;
        if (i14 >= 8191) {
            if (i14 < 32767) {
                i13 = 65534;
            } else if (i14 < 65535) {
                i13 = 32766;
            } else {
                if (i14 >= 262143) {
                    b.l(i14);
                    o4.o.i();
                    return 0L;
                }
                i13 = 8190;
            }
        }
        return b.a(iMin, iMin2, Math.min(i13, i11), i12 != Integer.MAX_VALUE ? Math.min(i13, i12) : Integer.MAX_VALUE);
    }

    public static final String D(c0 c0Var) {
        c0Var.getClass();
        StringBuilder sb = new StringBuilder();
        sb.append(G(c0Var));
        sb.append(c0Var.f2361a);
        int i9 = c0Var.f2363c;
        if (i9 != 0 && i9 != c0Var.d().f2382e) {
            sb.append(":");
            sb.append(String.valueOf(c0Var.f2363c));
        }
        return sb.toString();
    }

    public static final String[] E(g1.o oVar) {
        oVar.getClass();
        return (String[]) ((f) oVar).f2508b.toArray(new String[0]);
    }

    public static final String F(c0 c0Var) {
        List list = c0Var.f2368h;
        if (list.isEmpty()) {
            return "";
        }
        if (list.size() == 1) {
            return ((CharSequence) l.W(list)).length() == 0 ? "/" : (String) l.W(list);
        }
        return l.a0(list, "/", null, null, null, 62);
    }

    public static final String G(c0 c0Var) {
        c0Var.getClass();
        StringBuilder sb = new StringBuilder();
        String str = c0Var.f2365e;
        String str2 = c0Var.f2366f;
        if (str != null) {
            sb.append(str);
            if (str2 != null) {
                sb.append(':');
                sb.append(str2);
            }
            sb.append("@");
        }
        return sb.toString();
    }

    public static final Bundle H(String str, Bundle bundle) {
        Bundle bundle2 = bundle.getBundle(str);
        if (bundle2 != null) {
            return bundle2;
        }
        b.b.h(a4.b.n("No valid saved state was found for the key '", str, "'. It may be missing, null, or not of the expected type. This can occur if the value was saved with a different type or if the saved state was modified unexpectedly."));
        return null;
    }

    public static final long I(double d9) {
        return P(4294967296L, (float) d9);
    }

    public static final long J(int i9) {
        return P(4294967296L, i9);
    }

    public static boolean K(byte b9) {
        return b9 > -65;
    }

    public static final boolean L(x xVar) {
        xVar.getClass();
        int i9 = xVar.f2436d;
        return 200 <= i9 && i9 < 300;
    }

    public static int M(Object obj, f1 f1Var, byte[] bArr, int i9, int i10, d dVar) throws g0 {
        int iU = i9 + 1;
        int i11 = bArr[i9];
        if (i11 < 0) {
            iU = u(i11, bArr, iU, dVar);
            i11 = dVar.f852a;
        }
        int i12 = iU;
        if (i11 < 0 || i11 > i10 - i12) {
            throw g0.g();
        }
        int i13 = i12 + i11;
        f1Var.c(obj, bArr, i12, i13, dVar);
        dVar.f854c = obj;
        return i13;
    }

    public static f6.a N(Iterable iterable) {
        Iterator it = iterable.iterator();
        long j8 = 0;
        long j9 = 0;
        while (it.hasNext()) {
            char cCharValue = ((Character) it.next()).charValue();
            if (cCharValue >= 128) {
                throw new IllegalArgumentException(("Only ASCII characters are supported, got '" + cCharValue + "' (code " + ((int) cCharValue) + ')').toString());
            }
            if (cCharValue < '@') {
                j8 |= 1 << cCharValue;
            } else {
                j9 |= 1 << cCharValue;
            }
        }
        return new f6.a(j8, j9);
    }

    public static f6.a O(String str) {
        return N(str.length() == 0 ? s.f9609d : new h(2, str));
    }

    public static final long P(long j8, float f5) {
        long jFloatToRawIntBits = j8 | (((long) Float.floatToRawIntBits(f5)) & 4294967295L);
        p[] pVarArr = b3.o.f385b;
        return jFloatToRawIntBits;
    }

    public static final List Q(String str) {
        int i9;
        y6.g gVar;
        y6.g gVar2;
        s sVar = s.f9609d;
        if (str == null) {
            return sVar;
        }
        a1.b bVar = new a1.b(7);
        y6.f fVar = y6.f.f8959e;
        e eVarC = y6.a.c(fVar, bVar);
        for (int i10 = 0; i10 <= str.length() - 1; i10 = i9) {
            e eVarC2 = y6.a.c(fVar, new a1.b(8));
            Integer numValueOf = null;
            i9 = i10;
            while (true) {
                if (i9 > str.length() - 1) {
                    ((ArrayList) eVarC.getValue()).add(new k(t7.d.s0(str.substring(i10, numValueOf != null ? numValueOf.intValue() : i9)).toString(), eVarC2.a() ? (List) eVarC2.getValue() : sVar));
                    break;
                }
                char cCharAt = str.charAt(i9);
                if (cCharAt == ',') {
                    ((ArrayList) eVarC.getValue()).add(new k(t7.d.s0(str.substring(i10, numValueOf != null ? numValueOf.intValue() : i9)).toString(), eVarC2.a() ? (List) eVarC2.getValue() : sVar));
                    i9++;
                    break;
                }
                if (cCharAt == ';') {
                    if (numValueOf == null) {
                        numValueOf = Integer.valueOf(i9);
                    }
                    int i11 = i9 + 1;
                    int i12 = i11;
                    while (true) {
                        if (i12 <= t7.d.f0(str)) {
                            char cCharAt2 = str.charAt(i12);
                            if (cCharAt2 == ',' || cCharAt2 == ';') {
                                R(eVarC2, str, i11, i12, "");
                            } else {
                                if (cCharAt2 == '=') {
                                    int i13 = i12 + 1;
                                    if (str.length() == i13) {
                                        gVar2 = new y6.g(Integer.valueOf(i13), "");
                                    } else {
                                        char c8 = '\"';
                                        if (str.charAt(i13) != '\"') {
                                            int i14 = i13;
                                            while (true) {
                                                if (i14 > str.length() - 1) {
                                                    gVar = new y6.g(Integer.valueOf(i14), t7.d.s0(str.substring(i13, i14)).toString());
                                                    break;
                                                }
                                                char cCharAt3 = str.charAt(i14);
                                                if (cCharAt3 == ',' || cCharAt3 == ';') {
                                                    gVar = new y6.g(Integer.valueOf(i14), t7.d.s0(str.substring(i13, i14)).toString());
                                                    break;
                                                }
                                                i14++;
                                            }
                                        } else {
                                            int i15 = i12 + 2;
                                            StringBuilder sb = new StringBuilder();
                                            while (true) {
                                                if (i15 > str.length() - 1) {
                                                    gVar = new y6.g(Integer.valueOf(i15), str.substring(i13, i15));
                                                    break;
                                                }
                                                char cCharAt4 = str.charAt(i15);
                                                if (cCharAt4 == c8) {
                                                    int i16 = i15 + 1;
                                                    int i17 = i16;
                                                    while (i17 < str.length() && str.charAt(i17) == ' ') {
                                                        i17++;
                                                    }
                                                    if (i17 == str.length() || str.charAt(i17) == ';' || str.charAt(i17) == ',') {
                                                        gVar = new y6.g(Integer.valueOf(i16), sb.toString());
                                                        break;
                                                    }
                                                }
                                                if (cCharAt4 != '\\' || i15 >= str.length() - 1) {
                                                    sb.append(cCharAt4);
                                                    i15++;
                                                } else {
                                                    sb.append(str.charAt(i15 + 1));
                                                    i15 += 2;
                                                }
                                                c8 = '\"';
                                            }
                                        }
                                        gVar2 = gVar;
                                    }
                                    int iIntValue = ((Number) gVar2.f8961d).intValue();
                                    R(eVarC2, str, i11, i12, (String) gVar2.f8962e);
                                    i9 = iIntValue;
                                    break;
                                }
                                i12++;
                            }
                        } else {
                            R(eVarC2, str, i11, i12, "");
                        }
                        i9 = i12;
                        break;
                    }
                }
                i9++;
            }
        }
        return eVarC.a() ? (List) eVarC.getValue() : sVar;
    }

    public static final void R(e eVar, String str, int i9, int i10, String str2) {
        String string = t7.d.s0(str.substring(i9, i10)).toString();
        if (string.length() == 0) {
            return;
        }
        ((ArrayList) eVar.getValue()).add(new f6.l(string, str2));
    }

    public static final void S(float[] fArr, float[] fArr2, int i9, float[] fArr3) {
        if (i9 == 0) {
            b2.a.a("At least one point must be provided");
        }
        int i10 = 2 >= i9 ? i9 - 1 : 2;
        int i11 = i10 + 1;
        float[][] fArr4 = new float[i11][];
        for (int i12 = 0; i12 < i11; i12++) {
            fArr4[i12] = new float[i9];
        }
        for (int i13 = 0; i13 < i9; i13++) {
            fArr4[0][i13] = 1.0f;
            for (int i14 = 1; i14 < i11; i14++) {
                fArr4[i14][i13] = fArr4[i14 - 1][i13] * fArr[i13];
            }
        }
        float[][] fArr5 = new float[i11][];
        for (int i15 = 0; i15 < i11; i15++) {
            fArr5[i15] = new float[i9];
        }
        float[][] fArr6 = new float[i11][];
        for (int i16 = 0; i16 < i11; i16++) {
            fArr6[i16] = new float[i11];
        }
        int i17 = 0;
        while (i17 < i11) {
            float[] fArr7 = fArr5[i17];
            float[] fArr8 = fArr4[i17];
            fArr8.getClass();
            fArr7.getClass();
            System.arraycopy(fArr8, 0, fArr7, 0, i9);
            for (int i18 = 0; i18 < i17; i18++) {
                float[] fArr9 = fArr5[i18];
                float fZ = z(fArr7, fArr9);
                for (int i19 = 0; i19 < i9; i19++) {
                    fArr7[i19] = fArr7[i19] - (fArr9[i19] * fZ);
                }
            }
            float fSqrt = (float) Math.sqrt(z(fArr7, fArr7));
            if (fSqrt < 1.0E-6f) {
                fSqrt = 1.0E-6f;
            }
            float f5 = 1.0f / fSqrt;
            for (int i20 = 0; i20 < i9; i20++) {
                fArr7[i20] = fArr7[i20] * f5;
            }
            float[] fArr10 = fArr6[i17];
            int i21 = 0;
            while (i21 < i11) {
                fArr10[i21] = i21 < i17 ? 0.0f : z(fArr7, fArr4[i21]);
                i21++;
            }
            i17++;
        }
        for (int i22 = i10; -1 < i22; i22--) {
            float fZ2 = z(fArr5[i22], fArr2);
            float[] fArr11 = fArr6[i22];
            int i23 = i22 + 1;
            if (i23 <= i10) {
                int i24 = i10;
                while (true) {
                    fZ2 -= fArr11[i24] * fArr3[i24];
                    if (i24 != i23) {
                        i24--;
                    }
                }
            }
            fArr3[i22] = fZ2 / fArr11[i22];
        }
    }

    public static final void T(Object[] objArr, int i9, int i10) {
        objArr.getClass();
        while (i9 < i10) {
            objArr[i9] = null;
            i9++;
        }
    }

    public static final b3.k U(c cVar) {
        return new b3.k(Math.round(cVar.f4127a), Math.round(cVar.f4128b), Math.round(cVar.f4129c), Math.round(cVar.f4130d));
    }

    public static final void V(m2.o oVar, q3.h hVar) {
        Object objG = oVar.k().f4806d.g(m2.s.f4831g);
        if (objG == null) {
            objG = null;
        }
        if (objG != null) {
            b.b.e();
            return;
        }
        m2.o oVarL = oVar.l();
        if (oVarL == null) {
            return;
        }
        Object objG2 = oVarL.k().f4806d.g(m2.s.f4829e);
        if (objG2 == null) {
            objG2 = null;
        }
        if (objG2 != null) {
            Object objG3 = oVarL.k().f4806d.g(m2.s.f4830f);
            m2.c cVar = (m2.c) (objG3 != null ? objG3 : null);
            if (cVar == null || (cVar.f4746a >= 0 && cVar.f4747b >= 0)) {
                if (oVar.k().f4806d.c(m2.s.I)) {
                    ArrayList arrayList = new ArrayList();
                    List listJ = m2.o.j(4, oVarL);
                    int size = listJ.size();
                    int i9 = 0;
                    for (int i10 = 0; i10 < size; i10++) {
                        m2.o oVar2 = (m2.o) listJ.get(i10);
                        if (oVar2.k().f4806d.c(m2.s.I)) {
                            arrayList.add(oVar2);
                            if (oVar2.f4814c.w() < oVar.f4814c.w()) {
                                i9++;
                            }
                        }
                    }
                    if (arrayList.isEmpty()) {
                        return;
                    }
                    boolean zJ = j(arrayList);
                    int i11 = zJ ? 0 : i9;
                    int i12 = zJ ? i9 : 0;
                    Object objG4 = oVar.k().f4806d.g(m2.s.I);
                    if (objG4 == null) {
                        objG4 = Boolean.FALSE;
                    }
                    hVar.f7135a.setCollectionItemInfo(AccessibilityNodeInfo.CollectionItemInfo.obtain(i11, 1, i12, 1, false, ((Boolean) objG4).booleanValue()));
                }
            }
        }
    }

    public static final g5.b W(w wVar) {
        wVar.getClass();
        long j8 = wVar.f1248a;
        String str = wVar.f1249b;
        if (str == null) {
            str = "";
        }
        String str2 = wVar.f1250c;
        if (str2 == null) {
            str2 = "";
        }
        String str3 = wVar.f1251d;
        if (str3 == null) {
            str3 = "";
        }
        String str4 = wVar.f1252e;
        String str5 = str4 != null ? str4 : "";
        Long l9 = wVar.f1253f;
        return new g5.b(j8, str, str2, str3, str5, l9 != null ? l9.longValue() : 0L, wVar.f1254g);
    }

    public static final g5.c X(d5.l0 l0Var) {
        Object next;
        l0Var.getClass();
        long j8 = l0Var.f1208a;
        Long l9 = l0Var.f1209b;
        long jLongValue = l9 != null ? l9.longValue() : 0L;
        Long l10 = l0Var.f1210c;
        long jLongValue2 = l10 != null ? l10.longValue() : 0L;
        String str = l0Var.f1211d;
        if (str == null) {
            str = "";
        }
        Long l11 = l0Var.f1212e;
        long jLongValue3 = l11 != null ? l11.longValue() : 0L;
        String str2 = l0Var.f1213f;
        f7.b bVar = g5.a.f2554i;
        bVar.getClass();
        k8.g gVar = new k8.g(6, bVar);
        do {
            if (!gVar.hasNext()) {
                next = null;
                break;
            }
            next = gVar.next();
        } while (!j.a(((g5.a) next).name(), l0Var.f1214g));
        g5.a aVar = (g5.a) next;
        if (aVar == null) {
            aVar = g5.a.f2549d;
        }
        String str3 = l0Var.f1215h;
        return new g5.c(j8, jLongValue, jLongValue2, str, jLongValue3, str2, aVar, str3 != null ? str3 : "", l0Var.f1216i);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v0, types: [e1.b, e1.k] */
    /* JADX WARN: Type inference failed for: r9v0, types: [java.lang.Integer] */
    /* JADX WARN: Type inference failed for: r9v1, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r9v3 */
    /* JADX WARN: Type inference failed for: r9v4 */
    /* JADX WARN: Type inference failed for: r9v5 */
    public static final ArrayList Y(g gVar, int i9, Integer num) {
        ?? kVar = new e1.k(gVar);
        i9 = gVar.q(i9);
        s0.b bVarA = gVar.a(i9);
        while (i9 >= 0) {
            kVar.t(gVar.i(i9), gVar.k(i9) ? gVar.p(gVar.f7371b, i9) : p0.l.f6520a, gVar.f7370a.k(i9), num);
            if (i9 >= 0) {
                s0.b bVar = bVarA;
                bVarA = gVar.a(i9);
                i9 = gVar.q(i9);
                num = bVar;
            } else {
                num = bVarA;
            }
        }
        return (ArrayList) kVar.f1416d;
    }

    public static final void Z(String str, long j8) {
        if (Build.VERSION.SDK_INT >= 29) {
            Trace.setCounter(str, j8);
        }
    }

    public static final f a(String str) {
        Set setSingleton = Collections.singleton(str);
        setSingleton.getClass();
        return new f(setSingleton);
    }

    public static final void a0(ByteBuffer byteBuffer, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int i9) {
        if (i9 < 0 || byteBuffer2.remaining() < i9 || byteBuffer3.remaining() < i9 || byteBuffer.remaining() < i9) {
            b.b.h("That combination of buffers, offsets and length to xor result in out-of-bond accesses.");
            return;
        }
        for (int i10 = 0; i10 < i9; i10++) {
            byteBuffer.put((byte) (byteBuffer2.get() ^ byteBuffer3.get()));
        }
    }

    public static final long b(float f5, float f9) {
        return (((long) Float.floatToRawIntBits(f9)) & 4294967295L) | (Float.floatToRawIntBits(f5) << 32);
    }

    public static final byte[] b0(byte[] bArr, int i9, byte[] bArr2, int i10, int i11) {
        if (i11 < 0 || bArr.length - i11 < i9 || bArr2.length - i11 < i10) {
            b.b.h("That combination of buffers, offsets and length to xor result in out-of-bond accesses.");
            return null;
        }
        byte[] bArr3 = new byte[i11];
        for (int i12 = 0; i12 < i11; i12++) {
            bArr3[i12] = (byte) (bArr[i12 + i9] ^ bArr2[i12 + i10]);
        }
        return bArr3;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:32:0x0097  */
    /* JADX WARN: Code duplicated, block: B:35:0x00b4  */
    public static final void c(c0 c0Var, StringBuilder sb) {
        sb.append(c0Var.d().f2381d);
        String str = c0Var.d().f2381d;
        switch (str) {
            case "mailto":
                CharSequence charSequenceG = G(c0Var);
                CharSequence charSequence = c0Var.f2361a;
                sb.append(":");
                sb.append(charSequenceG);
                sb.append(charSequence);
                break;
            case "tel":
                CharSequence charSequence2 = c0Var.f2361a;
                sb.append(":");
                sb.append(charSequence2);
                break;
            case "data":
                CharSequence charSequence3 = c0Var.f2361a;
                sb.append(":");
                sb.append(charSequence3);
                break;
            case "file":
                CharSequence charSequence4 = c0Var.f2361a;
                String strF = F(c0Var);
                sb.append("://");
                sb.append(charSequence4);
                strF.getClass();
                if (strF.length() <= 0 || !q3.j.m(strF.charAt(0), '/', false)) {
                    sb.append('/');
                }
                sb.append((CharSequence) strF);
                g(sb, "", c0Var.f2369i, c0Var.f2362b);
            case "about":
                CharSequence charSequence5 = c0Var.f2361a;
                sb.append(":");
                sb.append(charSequence5);
                break;
            default:
                if (str.equals("mailto")) {
                    CharSequence charSequenceG2 = G(c0Var);
                    CharSequence charSequence6 = c0Var.f2361a;
                    sb.append(":");
                    sb.append(charSequenceG2);
                    sb.append(charSequence6);
                    break;
                }
                sb.append("://");
                sb.append(D(c0Var));
                g(sb, F(c0Var), c0Var.f2369i, c0Var.f2362b);
                if (c0Var.f2367g.length() > 0) {
                    sb.append('#');
                    sb.append(c0Var.f2367g);
                    break;
                }
                break;
        }
    }

    public static final byte[] c0(byte[] bArr, byte[] bArr2) {
        if (bArr.length == bArr2.length) {
            return b0(bArr, 0, bArr2, 0, bArr.length);
        }
        b.b.h("The lengths of x and y should match.");
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:22:0x0052  */
    /* JADX WARN: Code duplicated, block: B:25:0x005f A[LOOP:0: B:21:0x0050->B:25:0x005f, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:29:0x0031 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Type inference failed for: r7v6, types: [java.lang.Object, java.util.Collection, java.util.List] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:16:0x003d -> B:18:0x0040). Please report as a decompilation issue!!! */
    /*  JADX ERROR: StackOverflowError in pass: RegionMakerVisitor
        java.lang.StackOverflowError
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:731)
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:749)
        */
    public static final java.lang.Object d(z1.h0 r6, e7.a r7) {
        /*
            boolean r0 = r7 instanceof d0.a
            if (r0 == 0) goto L13
            r0 = r7
            d0.a r0 = (d0.a) r0
            int r1 = r0.f989i
            r2 = -2147483648(0xffffffff80000000, float:-0.0)
            r3 = r1 & r2
            if (r3 == 0) goto L13
            int r1 = r1 - r2
            r0.f989i = r1
            goto L18
        L13:
            d0.a r0 = new d0.a
            r0.<init>(r7)
        L18:
            java.lang.Object r7 = r0.f988h
            int r1 = r0.f989i
            r2 = 1
            if (r1 == 0) goto L2e
            if (r1 != r2) goto L27
            z1.h0 r6 = r0.f987g
            y6.a.e(r7)
            goto L40
        L27:
            java.lang.String r6 = "call to 'resume' before 'invoke' with coroutine"
            b.b.o(r6)
            r6 = 0
            return r6
        L2e:
            y6.a.e(r7)
        L31:
            r0.f987g = r6
            r0.f989i = r2
            z1.l r7 = z1.l.f9471e
            java.lang.Object r7 = r6.c(r7, r0)
            d7.a r1 = d7.a.f1276d
            if (r7 != r1) goto L40
            return r1
        L40:
            z1.k r7 = (z1.k) r7
            int r1 = r7.f9467d
            java.lang.Object r7 = r7.f9464a
            r1 = r1 & 66
            if (r1 == 0) goto L31
            int r1 = r7.size()
            r3 = 0
            r4 = r3
        L50:
            if (r4 >= r1) goto L62
            java.lang.Object r5 = r7.get(r4)
            z1.t r5 = (z1.t) r5
            boolean r5 = z1.s.a(r5)
            if (r5 != 0) goto L5f
            goto L31
        L5f:
            int r4 = r4 + 1
            goto L50
        L62:
            java.lang.Object r6 = r7.get(r3)
            return r6
        */
        throw new UnsupportedOperationException("Method not decompiled: a.a.d(z1.h0, e7.a):java.lang.Object");
    }

    public static final String e(Object[] objArr, int i9, int i10, z6.e eVar) {
        StringBuilder sb = new StringBuilder((i10 * 3) + 2);
        sb.append("[");
        for (int i11 = 0; i11 < i10; i11++) {
            if (i11 > 0) {
                sb.append(", ");
            }
            Object obj = objArr[i9 + i11];
            if (obj == eVar) {
                sb.append("(this Collection)");
            } else {
                sb.append(obj);
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public static final void f(a2.f fVar, t tVar, long j8) {
        a2.b bVar = (a2.b) fVar.f36e;
        bVar.getClass();
        a2.e eVar = bVar.f19b;
        a2.e eVar2 = bVar.f18a;
        boolean zB = z1.s.b(tVar);
        long j9 = tVar.f9480b;
        if (zB) {
            a2.a[] aVarArr = eVar2.f30d;
            z6.j.Z(aVarArr, 0, aVarArr.length);
            eVar2.f31e = 0;
            a2.a[] aVarArr2 = eVar.f30d;
            z6.j.Z(aVarArr2, 0, aVarArr2.length);
            eVar.f31e = 0;
            bVar.f20c = 0L;
        }
        if (!z1.s.d(tVar)) {
            List list = tVar.f9491m;
            if (list == null) {
                list = s.f9609d;
            }
            int i9 = 0;
            for (int size = list.size(); i9 < size; size = size) {
                z1.c cVar = (z1.c) list.get(i9);
                bVar.a(cVar.f9401a, l1.b.e(cVar.f9405e, j8));
                i9++;
            }
            bVar.a(j9, l1.b.e(tVar.f9492n, j8));
        }
        if (z1.s.d(tVar) && j9 - bVar.f20c > 40) {
            a2.a[] aVarArr3 = eVar2.f30d;
            z6.j.Z(aVarArr3, 0, aVarArr3.length);
            eVar2.f31e = 0;
            a2.a[] aVarArr4 = eVar.f30d;
            z6.j.Z(aVarArr4, 0, aVarArr4.length);
            eVar.f31e = 0;
            bVar.f20c = 0L;
        }
        bVar.f20c = j9;
    }

    public static final void g(StringBuilder sb, String str, f6.p pVar, boolean z8) {
        List listY;
        str.getClass();
        pVar.getClass();
        if (!t7.d.k0(str) && !str.startsWith("/")) {
            sb.append('/');
        }
        sb.append((CharSequence) str);
        if (!((Map) pVar.f1416d).isEmpty() || z8) {
            sb.append("?");
        }
        Set<Map.Entry> setC = pVar.c();
        ArrayList arrayList = new ArrayList();
        for (Map.Entry entry : setC) {
            String str2 = (String) entry.getKey();
            List list = (List) entry.getValue();
            if (list.isEmpty()) {
                listY = q3.j.y(new y6.g(str2, null));
            } else {
                ArrayList arrayList2 = new ArrayList(z6.m.S(list, 10));
                Iterator it = list.iterator();
                while (it.hasNext()) {
                    arrayList2.add(new y6.g(str2, (String) it.next()));
                }
                listY = arrayList2;
            }
            q.U(arrayList, listY);
        }
        l.Z(arrayList, sb, "&", new a0.a(8), 60);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object h(c6.c cVar, Charset charset, e7.c cVar2) {
        c6.e eVar;
        f6.g gVarG;
        CharsetDecoder charsetDecoder;
        String strH;
        if (cVar2 instanceof c6.e) {
            eVar = (c6.e) cVar2;
            int i9 = eVar.f831i;
            if ((i9 & Integer.MIN_VALUE) != 0) {
                eVar.f831i = i9 - Integer.MIN_VALUE;
            } else {
                eVar = new c6.e(cVar2);
            }
        } else {
            eVar = new c6.e(cVar2);
        }
        Object objA = eVar.f830h;
        int i10 = eVar.f831i;
        z zVarC = null;
        if (i10 == 0) {
            y6.a.e(objA);
            cVar.getClass();
            String strG = cVar.a().g("Content-Type");
            if (strG != null) {
                f6.g gVar = f6.g.f2383e;
                gVarG = n7.a.G(strG);
            } else {
                gVarG = null;
            }
            Charset charsetA = gVarG != null ? f6.h.a(gVarG) : null;
            if (charsetA != null) {
                charset = charsetA;
            }
            CharsetDecoder charsetDecoderNewDecoder = charset.newDecoder();
            s5.d dVarK = cVar.k();
            l7.e eVarA = v.a(f8.j.class);
            try {
                zVarC = v.c(f8.j.class);
            } catch (Throwable unused) {
            }
            t6.a aVar = new t6.a(eVarA, false, zVarC);
            eVar.f829g = charsetDecoderNewDecoder;
            eVar.f831i = 1;
            objA = dVarK.a(aVar, eVar);
            d7.a aVar2 = d7.a.f1276d;
            if (objA == aVar2) {
                return aVar2;
            }
            charsetDecoder = charsetDecoderNewDecoder;
        } else {
            if (i10 != 1) {
                b.b.o("call to 'resume' before 'invoke' with coroutine");
                return null;
            }
            charsetDecoder = eVar.f829g;
            y6.a.e(objA);
        }
        if (objA == null) {
            throw new NullPointerException("null cannot be cast to non-null type kotlinx.io.Source");
        }
        f8.j jVar = (f8.j) objA;
        charsetDecoder.getClass();
        long j8 = Integer.MAX_VALUE;
        StringBuilder sb = new StringBuilder((int) Math.min(j8, jVar.l().f2443f));
        jVar.e(j8);
        long jMin = Math.min(jVar.l().f2443f, j8);
        Charset charset2 = charsetDecoder.charset();
        charset2.getClass();
        if (charset2.equals(t7.a.f7830a)) {
            jVar.v(jMin);
            strH = f8.k.c(jVar.l(), jMin);
        } else {
            Charset charset3 = charsetDecoder.charset();
            charset3.getClass();
            jVar.v(jMin);
            strH = f8.k.h(jVar.l(), jMin, charset3);
        }
        sb.append((CharSequence) strH);
        return sb.toString();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v2, types: [e1.b, e1.k] */
    /* JADX WARN: Type inference failed for: r6v0, types: [java.lang.Integer] */
    /* JADX WARN: Type inference failed for: r6v1 */
    /* JADX WARN: Type inference failed for: r6v2, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r6v3, types: [s0.b] */
    /* JADX WARN: Type inference failed for: r6v7, types: [java.lang.Integer] */
    public static final List i(s0.k kVar, Integer num, int i9, Integer num2) {
        int iE;
        int iS;
        i.g0 g0Var;
        if (kVar.f7420w || kVar.p() == 0) {
            return s.f9609d;
        }
        ?? kVar2 = new e1.k(kVar);
        if (num2 != null) {
            iE = num2.intValue();
        } else {
            iE = kVar.f7419v;
            if (iE < 0) {
                iE = kVar.E(kVar.f7399b, i9);
            }
        }
        if (num == 0) {
            int iN = kVar.f7406i - kVar.N(kVar.f7399b, kVar.r(i9));
            i.x xVar = kVar.f7416s;
            num = Integer.valueOf(iN + ((xVar == null || (g0Var = (i.g0) xVar.b(i9)) == null) ? 0 : g0Var.f2799b));
        }
        int iR = kVar.r(i9) * 5;
        int[] iArr = kVar.f7399b;
        if (iR < iArr.length) {
            iS = kVar.s(i9);
        } else {
            int iE2 = iE >= 0 ? kVar.E(iArr, iE) : iE;
            iS = kVar.s(iE);
            int i10 = iE;
            iE = iE2;
            i9 = i10;
        }
        while (i9 >= 0) {
            kVar2.t(iS, (kVar.f7399b[(kVar.r(i9) * 5) + 1] & 536870912) != 0 ? kVar.t(i9) : p0.l.f6520a, kVar.O(i9), num);
            num = kVar.b(i9);
            if (iE >= 0) {
                int iE3 = kVar.E(kVar.f7399b, iE);
                iS = kVar.s(iE);
                int i11 = iE;
                iE = iE3;
                i9 = i11;
            } else {
                i9 = iE;
            }
        }
        return (ArrayList) kVar2.f1416d;
    }

    public static final boolean j(ArrayList arrayList) {
        List list;
        long j8;
        if (arrayList.size() >= 2) {
            if (arrayList.size() <= 1) {
                list = s.f9609d;
            } else {
                ArrayList arrayList2 = new ArrayList();
                Object obj = arrayList.get(0);
                int size = arrayList.size() - 1;
                int i9 = 0;
                while (i9 < size) {
                    i9++;
                    Object obj2 = arrayList.get(i9);
                    m2.o oVar = (m2.o) obj2;
                    m2.o oVar2 = (m2.o) obj;
                    arrayList2.add(new l1.b((((long) Float.floatToRawIntBits(Math.abs(Float.intBitsToFloat((int) (oVar2.g().b() >> 32)) - Float.intBitsToFloat((int) (oVar.g().b() >> 32))))) << 32) | (((long) Float.floatToRawIntBits(Math.abs(Float.intBitsToFloat((int) (oVar2.g().b() & 4294967295L)) - Float.intBitsToFloat((int) (oVar.g().b() & 4294967295L))))) & 4294967295L)));
                    obj = obj2;
                }
                list = arrayList2;
            }
            if (list.size() == 1) {
                j8 = ((l1.b) l.W(list)).f4125a;
            } else {
                if (list.isEmpty()) {
                    d3.a.c("Empty collection can't be reduced.");
                }
                Object objW = l.W(list);
                int size2 = list.size() - 1;
                if (1 <= size2) {
                    int i10 = 1;
                    while (true) {
                        objW = new l1.b(l1.b.e(((l1.b) objW).f4125a, ((l1.b) list.get(i10)).f4125a));
                        if (i10 == size2) {
                            break;
                        }
                        i10++;
                    }
                }
                j8 = ((l1.b) objW).f4125a;
            }
            if (Float.intBitsToFloat((int) (4294967295L & j8)) >= Float.intBitsToFloat((int) (j8 >> 32))) {
                return false;
            }
        }
        return true;
    }

    public static int k(Comparable comparable, Comparable comparable2) {
        if (comparable == null) {
            return comparable2 == null ? 0 : -1;
        }
        if (comparable2 == null) {
            return 1;
        }
        return comparable.compareTo(comparable2);
    }

    public static byte[] l(byte[]... bArr) throws GeneralSecurityException {
        int length = 0;
        for (byte[] bArr2 : bArr) {
            if (length > Integer.MAX_VALUE - bArr2.length) {
                b.b.r("exceeded size limit");
                return null;
            }
            length += bArr2.length;
        }
        byte[] bArr3 = new byte[length];
        int length2 = 0;
        for (byte[] bArr4 : bArr) {
            System.arraycopy(bArr4, 0, bArr3, length2, bArr4.length);
            length2 += bArr4.length;
        }
        return bArr3;
    }

    public static p0 m(Class cls) throws InvocationTargetException {
        try {
            Constructor declaredConstructor = cls.getDeclaredConstructor(null);
            if (!Modifier.isPublic(declaredConstructor.getModifiers())) {
                throw new RuntimeException("Cannot create an instance of " + cls);
            }
            try {
                Object objNewInstance = declaredConstructor.newInstance(null);
                objNewInstance.getClass();
                return (p0) objNewInstance;
            } catch (IllegalAccessException e6) {
                b.b.l("Cannot create an instance of ", cls, e6);
                return null;
            } catch (InstantiationException e9) {
                b.b.l("Cannot create an instance of ", cls, e9);
                return null;
            }
        } catch (NoSuchMethodException e10) {
            b.b.l("Cannot create an instance of ", cls, e10);
            return null;
        }
    }

    public static int n(byte[] bArr, int i9, d dVar) throws g0 {
        int iV = v(bArr, i9, dVar);
        int i10 = dVar.f852a;
        if (i10 < 0) {
            throw g0.e();
        }
        if (i10 > bArr.length - iV) {
            throw g0.g();
        }
        if (i10 == 0) {
            dVar.f854c = com.google.crypto.tink.shaded.protobuf.j.f894e;
            return iV;
        }
        dVar.f854c = com.google.crypto.tink.shaded.protobuf.j.f(bArr, iV, i10);
        return iV + i10;
    }

    public static int o(byte[] bArr, int i9) {
        return ((bArr[i9 + 3] & 255) << 24) | (bArr[i9] & 255) | ((bArr[i9 + 1] & 255) << 8) | ((bArr[i9 + 2] & 255) << 16);
    }

    public static long p(byte[] bArr, int i9) {
        return ((((long) bArr[i9 + 7]) & 255) << 56) | (((long) bArr[i9]) & 255) | ((((long) bArr[i9 + 1]) & 255) << 8) | ((((long) bArr[i9 + 2]) & 255) << 16) | ((((long) bArr[i9 + 3]) & 255) << 24) | ((((long) bArr[i9 + 4]) & 255) << 32) | ((((long) bArr[i9 + 5]) & 255) << 40) | ((((long) bArr[i9 + 6]) & 255) << 48);
    }

    public static int q(f1 f1Var, int i9, byte[] bArr, int i10, int i11, d0 d0Var, d dVar) throws g0 {
        Object objI = f1Var.i();
        f1 f1Var2 = f1Var;
        byte[] bArr2 = bArr;
        int i12 = i11;
        d dVar2 = dVar;
        int iM = M(objI, f1Var2, bArr2, i10, i12, dVar2);
        f1Var2.d(objI);
        dVar2.f854c = objI;
        d0Var.add(objI);
        while (iM < i12) {
            d dVar3 = dVar2;
            int i13 = i12;
            int iV = v(bArr2, iM, dVar3);
            if (i9 != dVar3.f852a) {
                break;
            }
            byte[] bArr3 = bArr2;
            f1 f1Var3 = f1Var2;
            Object objI2 = f1Var3.i();
            iM = M(objI2, f1Var3, bArr3, iV, i13, dVar3);
            f1Var2 = f1Var3;
            bArr2 = bArr3;
            i12 = i13;
            dVar2 = dVar3;
            f1Var2.d(objI2);
            dVar2.f854c = objI2;
            d0Var.add(objI2);
        }
        return iM;
    }

    public static int r(byte[] bArr, int i9, d dVar) throws g0 {
        int iV = v(bArr, i9, dVar);
        int i10 = dVar.f852a;
        if (i10 < 0) {
            throw g0.e();
        }
        if (i10 == 0) {
            dVar.f854c = "";
            return iV;
        }
        dVar.f854c = new String(bArr, iV, i10, e0.f858a);
        return iV + i10;
    }

    public static int s(byte[] bArr, int i9, d dVar) throws g0 {
        int iV = v(bArr, i9, dVar);
        int i10 = dVar.f852a;
        if (i10 < 0) {
            throw g0.e();
        }
        if (i10 == 0) {
            dVar.f854c = "";
            return iV;
        }
        dVar.f854c = u1.f953a.r(bArr, iV, i10);
        return iV + i10;
    }

    public static int t(int i9, byte[] bArr, int i10, int i11, i1 i1Var, d dVar) throws g0 {
        if ((i9 >>> 3) == 0) {
            throw g0.a();
        }
        int i12 = i9 & 7;
        if (i12 == 0) {
            int iX = x(bArr, i10, dVar);
            i1Var.d(i9, Long.valueOf(dVar.f853b));
            return iX;
        }
        if (i12 == 1) {
            i1Var.d(i9, Long.valueOf(p(bArr, i10)));
            return i10 + 8;
        }
        if (i12 == 2) {
            int iV = v(bArr, i10, dVar);
            int i13 = dVar.f852a;
            if (i13 < 0) {
                throw g0.e();
            }
            if (i13 > bArr.length - iV) {
                throw g0.g();
            }
            if (i13 == 0) {
                i1Var.d(i9, com.google.crypto.tink.shaded.protobuf.j.f894e);
            } else {
                i1Var.d(i9, com.google.crypto.tink.shaded.protobuf.j.f(bArr, iV, i13));
            }
            return iV + i13;
        }
        if (i12 != 3) {
            if (i12 != 5) {
                throw g0.a();
            }
            i1Var.d(i9, Integer.valueOf(o(bArr, i10)));
            return i10 + 4;
        }
        i1 i1VarC = i1.c();
        int i14 = (i9 & (-8)) | 4;
        int i15 = 0;
        while (i10 < i11) {
            int iV2 = v(bArr, i10, dVar);
            i15 = dVar.f852a;
            if (i15 == i14) {
                i10 = iV2;
                break;
            }
            i10 = t(i15, bArr, iV2, i11, i1VarC, dVar);
        }
        if (i10 > i11 || i15 != i14) {
            throw g0.f();
        }
        i1Var.d(i9, i1VarC);
        return i10;
    }

    public static int u(int i9, byte[] bArr, int i10, d dVar) {
        int i11 = i9 & 127;
        int i12 = i10 + 1;
        byte b9 = bArr[i10];
        if (b9 >= 0) {
            dVar.f852a = i11 | (b9 << 7);
            return i12;
        }
        int i13 = i11 | ((b9 & 127) << 7);
        int i14 = i10 + 2;
        byte b10 = bArr[i12];
        if (b10 >= 0) {
            dVar.f852a = i13 | (b10 << 14);
            return i14;
        }
        int i15 = i13 | ((b10 & 127) << 14);
        int i16 = i10 + 3;
        byte b11 = bArr[i14];
        if (b11 >= 0) {
            dVar.f852a = i15 | (b11 << 21);
            return i16;
        }
        int i17 = i15 | ((b11 & 127) << 21);
        int i18 = i10 + 4;
        byte b12 = bArr[i16];
        if (b12 >= 0) {
            dVar.f852a = i17 | (b12 << 28);
            return i18;
        }
        int i19 = i17 | ((b12 & 127) << 28);
        while (true) {
            int i20 = i18 + 1;
            if (bArr[i18] >= 0) {
                dVar.f852a = i19;
                return i20;
            }
            i18 = i20;
        }
    }

    public static int v(byte[] bArr, int i9, d dVar) {
        int i10 = i9 + 1;
        byte b9 = bArr[i9];
        if (b9 < 0) {
            return u(b9, bArr, i10, dVar);
        }
        dVar.f852a = b9;
        return i10;
    }

    public static int w(int i9, byte[] bArr, int i10, int i11, d0 d0Var, d dVar) {
        b0 b0Var = (b0) d0Var;
        int iV = v(bArr, i10, dVar);
        b0Var.e(dVar.f852a);
        while (iV < i11) {
            int iV2 = v(bArr, iV, dVar);
            if (i9 != dVar.f852a) {
                break;
            }
            iV = v(bArr, iV2, dVar);
            b0Var.e(dVar.f852a);
        }
        return iV;
    }

    public static int x(byte[] bArr, int i9, d dVar) {
        int i10 = i9 + 1;
        long j8 = bArr[i9];
        if (j8 >= 0) {
            dVar.f853b = j8;
            return i10;
        }
        int i11 = i9 + 2;
        byte b9 = bArr[i10];
        long j9 = (j8 & 127) | (((long) (b9 & 127)) << 7);
        int i12 = 7;
        while (b9 < 0) {
            int i13 = i11 + 1;
            byte b10 = bArr[i11];
            i12 += 7;
            j9 |= ((long) (b10 & 127)) << i12;
            b9 = b10;
            i11 = i13;
        }
        dVar.f853b = j9;
        return i11;
    }

    public static final void y(c7.c cVar, Throwable th) throws Throwable {
        if (th instanceof w7.d0) {
            th = ((w7.d0) th).f8568d;
        }
        cVar.n(y6.a.b(th));
        throw th;
    }

    public static final float z(float[] fArr, float[] fArr2) {
        int length = fArr.length;
        float f5 = 0.0f;
        for (int i9 = 0; i9 < length; i9++) {
            f5 += fArr[i9] * fArr2[i9];
        }
        return f5;
    }
}

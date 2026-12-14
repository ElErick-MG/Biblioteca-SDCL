package ec.edu.bibliosec;

import a2.f;
import android.R;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import androidx.lifecycle.j0;
import b.k;
import d5.g1;
import d5.m;
import e0.s;
import f2.j1;
import n7.a;
import p2.z;
import v.i0;
import v5.c;
import z0.e;

/* JADX INFO: compiled from: r8-map-id-8806ed36a6b626a2380e110dc1acc221e6681f836b1c8c916b0d9fe73dbf3f01 */
/* JADX INFO: loaded from: classes.dex */
public final class MainActivity extends k {

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public static final /* synthetic */ int f1820w = 0;

    @Override // b.k, i3.a, android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Context applicationContext = getApplicationContext();
        applicationContext.getClass();
        g1 g1Var = a.f5544a;
        if (g1Var == null) {
            i0 i0Var = new i0();
            i0Var.f8259a = new z(23);
            i0Var.f8260b = new z(24);
            c cVar = new c(i0Var);
            e5.a aVar = new e5.a(new f(applicationContext));
            g1 g1Var2 = new g1(new m(cVar, new s(0, aVar, e5.a.class, "token", "token()Ljava/lang/String;", 0, 0, 2)), aVar);
            a.f5544a = g1Var2;
            g1Var = g1Var2;
        }
        e eVar = new e(-467682704, true, new c5.e(g1Var));
        ViewGroup.LayoutParams layoutParams = c.a.f510a;
        View childAt = ((ViewGroup) getWindow().getDecorView().findViewById(R.id.content)).getChildAt(0);
        j1 j1Var = childAt instanceof j1 ? (j1) childAt : null;
        if (j1Var != null) {
            j1Var.setParentCompositionContext(null);
            j1Var.setContent(eVar);
            return;
        }
        j1 j1Var2 = new j1(this);
        j1Var2.setParentCompositionContext(null);
        j1Var2.setContent(eVar);
        View decorView = getWindow().getDecorView();
        if (j0.d(decorView) == null) {
            decorView.setTag(ec.edu.bibliosec.segura.R.id.view_tree_lifecycle_owner, this);
        }
        if (j0.e(decorView) == null) {
            decorView.setTag(ec.edu.bibliosec.segura.R.id.view_tree_view_model_store_owner, this);
        }
        if (a.x(decorView) == null) {
            decorView.setTag(ec.edu.bibliosec.segura.R.id.view_tree_saved_state_registry_owner, this);
        }
        setContentView(j1Var2, c.a.f510a);
    }
}

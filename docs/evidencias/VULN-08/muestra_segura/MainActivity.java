package ec.edu.bibliosec;

import android.R;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import androidx.lifecycle.j0;
import b.k;
import d1.a0;
import ec.edu.bibliosec.db.BibliotecaDatabase;
import ec.edu.bibliosec.db.BibliotecaQueries;
import f2.m1;
import i5.e;
import l5.c;
import o5.f;
import r4.a;
import r4.h;
import s4.g;

/* JADX INFO: compiled from: r8-map-id-95eef3fc16506d708f9356f5c41d2260c3d0447f86ed655bd9d00ad1bf6fa1de */
/* JADX INFO: loaded from: classes.dex */
public final class MainActivity extends k {

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public static final /* synthetic */ int f1466w = 0;

    @Override // b.k, i3.a, android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        BibliotecaDatabase.Companion companion = BibliotecaDatabase.Companion;
        h schema = companion.getSchema();
        int i7 = 0;
        a[] aVarArr = new a[0];
        schema.getClass();
        if (schema.getVersion() > 2147483647L) {
            throw new IllegalStateException(("Schema version is larger than Int.MAX_VALUE: " + schema.getVersion() + '.').toString());
        }
        int version = (int) schema.getVersion();
        a0 a0Var = new a0();
        a0Var.f861a = version;
        a0Var.f862b = schema;
        a0Var.f863c = aVarArr;
        BibliotecaDatabase bibliotecaDatabaseInvoke = companion.invoke(new g(new i4.h(this, a0Var), null, 20));
        bibliotecaDatabaseInvoke.getClass();
        BibliotecaQueries bibliotecaQueries = bibliotecaDatabaseInvoke.getBibliotecaQueries();
        bibliotecaQueries.transaction(false, new j5.a(i7, bibliotecaQueries, new f(0)));
        a2.f fVar = new a2.f(this);
        k3.h.f3006c = new k5.a(new l5.a(bibliotecaDatabaseInvoke, fVar), new c(bibliotecaDatabaseInvoke, fVar), new c(bibliotecaDatabaseInvoke, fVar), new a2.f(19, bibliotecaDatabaseInvoke));
        BibliotecaQueries bibliotecaQueries2 = bibliotecaDatabaseInvoke.getBibliotecaQueries();
        z0.f fVar2 = new z0.f(-467682704, true, new e(bibliotecaDatabaseInvoke, "Usuarios: " + bibliotecaQueries2.contarUsuarios().executeAsOne() + " · Libros: " + bibliotecaQueries2.contarLibros().executeAsOne() + " (restringidos: " + bibliotecaQueries2.contarLibrosRestringidos().executeAsOne() + ") · Préstamos: " + bibliotecaQueries2.contarPrestamos().executeAsOne() + " · Reseñas: " + bibliotecaQueries2.contarResenas().executeAsOne()));
        ViewGroup.LayoutParams layoutParams = c.a.f416a;
        View childAt = ((ViewGroup) getWindow().getDecorView().findViewById(R.id.content)).getChildAt(0);
        m1 m1Var = childAt instanceof m1 ? (m1) childAt : null;
        if (m1Var != null) {
            m1Var.setParentCompositionContext(null);
            m1Var.setContent(fVar2);
            return;
        }
        m1 m1Var2 = new m1(this);
        m1Var2.setParentCompositionContext(null);
        m1Var2.setContent(fVar2);
        View decorView = getWindow().getDecorView();
        if (j0.d(decorView) == null) {
            decorView.setTag(ec.edu.bibliosec.segura.R.id.view_tree_lifecycle_owner, this);
        }
        if (j0.e(decorView) == null) {
            decorView.setTag(ec.edu.bibliosec.segura.R.id.view_tree_view_model_store_owner, this);
        }
        if (a.a.y(decorView) == null) {
            decorView.setTag(ec.edu.bibliosec.segura.R.id.view_tree_saved_state_registry_owner, this);
        }
        setContentView(m1Var2, c.a.f416a);
    }
}

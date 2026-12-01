package ec.edu.bibliosec.db;

import j6.l;
import j6.w;

/* JADX INFO: compiled from: r8-map-id-95eef3fc16506d708f9356f5c41d2260c3d0447f86ed655bd9d00ad1bf6fa1de */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class b implements l {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ int f1474d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ w f1475e;

    public /* synthetic */ b(w wVar, int i7) {
        this.f1474d = i7;
        this.f1475e = wVar;
    }

    @Override // j6.l
    public final Object d(Object obj) {
        switch (this.f1474d) {
            case 0:
                return BibliotecaQueries.prestamosDelUsuario$lambda$0(this.f1475e, (r4.e) obj);
            case 1:
                return BibliotecaQueries.prestamoPorId$lambda$0(this.f1475e, (r4.e) obj);
            case 2:
                return BibliotecaQueries.prestamosPendientes$lambda$0(this.f1475e, (r4.e) obj);
            default:
                return BibliotecaQueries.prestamosAprobados$lambda$0(this.f1475e, (r4.e) obj);
        }
    }
}

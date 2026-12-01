package ec.edu.bibliosec.db;

import j6.l;
import j6.u;

/* JADX INFO: compiled from: r8-map-id-95eef3fc16506d708f9356f5c41d2260c3d0447f86ed655bd9d00ad1bf6fa1de */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class c implements l {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ int f1476d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ u f1477e;

    public /* synthetic */ c(u uVar, int i7) {
        this.f1476d = i7;
        this.f1477e = uVar;
    }

    @Override // j6.l
    public final Object d(Object obj) {
        switch (this.f1476d) {
            case 0:
                return BibliotecaQueries.buscarLibrosSeguro$lambda$0(this.f1477e, (r4.e) obj);
            case 1:
                return BibliotecaQueries.todosLosLibros$lambda$0(this.f1477e, (r4.e) obj);
            default:
                return BibliotecaQueries.librosPorId$lambda$0(this.f1477e, (r4.e) obj);
        }
    }
}

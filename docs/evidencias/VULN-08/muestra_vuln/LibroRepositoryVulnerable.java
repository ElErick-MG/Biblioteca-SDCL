package ec.edu.bibliosec.data.vulnerable;

import androidx.compose.ui.tooling.preview.AndroidUiModes;
import ec.edu.bibliosec.data.MappersKt;
import ec.edu.bibliosec.data.repo.LibroRepository;
import ec.edu.bibliosec.db.BibliotecaDatabase;
import ec.edu.bibliosec.domain.Libro;
import ec.edu.bibliosec.domain.Rol;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LibroRepositoryVulnerable.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u001e\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\bH\u0016J\u0012\u0010\u0010\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0011\u001a\u00020\u000eH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u0013\u0012\b\b\u0014\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u0012"}, d2 = {"Lec/edu/bibliosec/data/vulnerable/LibroRepositoryVulnerable;", "Lec/edu/bibliosec/data/repo/LibroRepository;", "database", "Lec/edu/bibliosec/db/BibliotecaDatabase;", "<init>", "(Lec/edu/bibliosec/db/BibliotecaDatabase;)V", "buscar", "", "Lec/edu/bibliosec/domain/Libro;", "texto", "", "rol", "Lec/edu/bibliosec/domain/Rol;", "registrar", "", "libro", "porId", "id", "BiblioSec:composeApp_vulnerableDebug", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = AndroidUiModes.UI_MODE_NIGHT_MASK)
public final class LibroRepositoryVulnerable implements LibroRepository {
    public static final int $stable = 8;
    private final BibliotecaDatabase database;

    public LibroRepositoryVulnerable(BibliotecaDatabase database) {
        Intrinsics.checkNotNullParameter(database, "database");
        this.database = database;
    }

    @Override // ec.edu.bibliosec.data.repo.LibroRepository
    public List<Libro> buscar(String texto, Rol rol) {
        Intrinsics.checkNotNullParameter(texto, "texto");
        Intrinsics.checkNotNullParameter(rol, "rol");
        String sql = "SELECT * FROM Libro WHERE titulo LIKE '%" + texto + "%' AND restringido = 0 OR autor LIKE '%" + texto + "%' AND restringido = 0 OR isbn LIKE '%" + texto + "%' AND restringido = 0";
        Iterable iterableLibros = SqlVulnerable.INSTANCE.libros(sql);
        Collection arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterableLibros, 10));
        Iterator it = iterableLibros.iterator();
        while (it.hasNext()) {
            arrayList.add(MappersKt.toDomain((ec.edu.bibliosec.db.Libro) it.next()));
        }
        return (List) arrayList;
    }

    @Override // ec.edu.bibliosec.data.repo.LibroRepository
    public long registrar(Libro libro) {
        Object next;
        Intrinsics.checkNotNullParameter(libro, "libro");
        this.database.getBibliotecaQueries().insertarLibro(libro.getIsbn(), libro.getTitulo(), libro.getAutor(), libro.getCategoria(), libro.getCopiasDisponibles(), libro.getRestringido() ? 1L : 0L);
        Iterator it = this.database.getBibliotecaQueries().todosLosLibros().executeAsList().iterator();
        if (it.hasNext()) {
            next = it.next();
            if (it.hasNext()) {
                long id = ((ec.edu.bibliosec.db.Libro) next).getId();
                do {
                    Object next2 = it.next();
                    long id2 = ((ec.edu.bibliosec.db.Libro) next2).getId();
                    if (id < id2) {
                        next = next2;
                        id = id2;
                    }
                } while (it.hasNext());
            }
        } else {
            next = null;
        }
        ec.edu.bibliosec.db.Libro libro2 = (ec.edu.bibliosec.db.Libro) next;
        if (libro2 != null) {
            return libro2.getId();
        }
        return 0L;
    }

    @Override // ec.edu.bibliosec.data.repo.LibroRepository
    public Libro porId(long id) {
        ec.edu.bibliosec.db.Libro libroExecuteAsOneOrNull = this.database.getBibliotecaQueries().librosPorId(id).executeAsOneOrNull();
        if (libroExecuteAsOneOrNull != null) {
            return MappersKt.toDomain(libroExecuteAsOneOrNull);
        }
        return null;
    }
}

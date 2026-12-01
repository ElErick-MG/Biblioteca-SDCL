package ec.edu.bibliosec.data.vulnerable;

import androidx.autofill.HintConstants;
import androidx.compose.ui.tooling.preview.AndroidUiModes;
import ec.edu.bibliosec.data.MappersKt;
import ec.edu.bibliosec.data.repo.AuthRepository;
import ec.edu.bibliosec.domain.Usuario;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AuthRepositoryVulnerable.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u001a\u0010\u0006\u001a\u0004\u0018\u00010\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\tH\u0016J\u0012\u0010\u000b\u001a\u0004\u0018\u00010\u00072\u0006\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u0011\u0012\b\b\u0012\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u0010"}, d2 = {"Lec/edu/bibliosec/data/vulnerable/AuthRepositoryVulnerable;", "Lec/edu/bibliosec/data/repo/AuthRepository;", "sesion", "Lec/edu/bibliosec/data/vulnerable/SesionVulnerable;", "<init>", "(Lec/edu/bibliosec/data/vulnerable/SesionVulnerable;)V", "login", "Lec/edu/bibliosec/domain/Usuario;", HintConstants.AUTOFILL_HINT_USERNAME, "", HintConstants.AUTOFILL_HINT_PASSWORD, "usuarioPorId", "id", "", "cerrarSesion", "", "BiblioSec:composeApp_vulnerableDebug", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = AndroidUiModes.UI_MODE_NIGHT_MASK)
public final class AuthRepositoryVulnerable implements AuthRepository {
    public static final int $stable = 8;
    private final SesionVulnerable sesion;

    public AuthRepositoryVulnerable(SesionVulnerable sesion) {
        Intrinsics.checkNotNullParameter(sesion, "sesion");
        this.sesion = sesion;
    }

    @Override // ec.edu.bibliosec.data.repo.AuthRepository
    public Usuario login(String username, String password) {
        Intrinsics.checkNotNullParameter(username, "username");
        Intrinsics.checkNotNullParameter(password, "password");
        String sql = "SELECT * FROM Usuario WHERE username = '" + username + "' AND password = '" + password + "'";
        ec.edu.bibliosec.db.Usuario fila = (ec.edu.bibliosec.db.Usuario) CollectionsKt.firstOrNull((List) SqlVulnerable.INSTANCE.usuarios(sql));
        if (fila == null) {
            return null;
        }
        LoggerVulnerableAndroidKt.logSensible("AUTH login user=" + username + " pass=" + password);
        this.sesion.guardar(new DatosSesionVulnerable(fila.getId(), fila.getRol(), fila.getUsername(), fila.getPassword()));
        return MappersKt.toDomain(fila);
    }

    @Override // ec.edu.bibliosec.data.repo.AuthRepository
    public Usuario usuarioPorId(long id) {
        String sql = "SELECT * FROM Usuario WHERE id = " + id;
        ec.edu.bibliosec.db.Usuario usuario = (ec.edu.bibliosec.db.Usuario) CollectionsKt.firstOrNull((List) SqlVulnerable.INSTANCE.usuarios(sql));
        if (usuario != null) {
            return MappersKt.toDomain(usuario);
        }
        return null;
    }

    @Override // ec.edu.bibliosec.data.repo.AuthRepository
    public void cerrarSesion() {
        this.sesion.limpiar();
        LoggerVulnerableAndroidKt.logSensible("AUTH logout");
    }
}

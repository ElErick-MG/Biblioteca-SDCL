package ec.edu.bibliosec.data.vulnerable;

import androidx.compose.ui.tooling.preview.AndroidUiModes;
import ec.edu.bibliosec.data.remoto.ClienteFlavor;
import ec.edu.bibliosec.domain.Usuario;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ClienteVulnerable.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J'\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016¢\u0006\u0002\u0010\u000eJ\n\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0016J\b\u0010\u000f\u001a\u00020\u0007H\u0016J\u0017\u0010\u0010\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0011\u001a\u00020\rH\u0016¢\u0006\u0002\u0010\u0012J\u0010\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u000bH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u0016\u0012\b\b\u0017\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u0015"}, d2 = {"Lec/edu/bibliosec/data/vulnerable/ClienteVulnerable;", "Lec/edu/bibliosec/data/remoto/ClienteFlavor;", "sesion", "Lec/edu/bibliosec/data/vulnerable/SesionVulnerable;", "<init>", "(Lec/edu/bibliosec/data/vulnerable/SesionVulnerable;)V", "guardarSesion", "", "usuario", "Lec/edu/bibliosec/domain/Usuario;", "token", "", "expiraEnMilis", "", "(Lec/edu/bibliosec/domain/Usuario;Ljava/lang/String;Ljava/lang/Long;)V", "cerrarSesion", "usuarioIdEnPeticion", "usuarioId", "(J)Ljava/lang/Long;", "comentarioParaMostrar", "comentario", "BiblioSec:composeApp_vulnerableDebug", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = AndroidUiModes.UI_MODE_NIGHT_MASK)
public final class ClienteVulnerable implements ClienteFlavor {
    public static final int $stable = 8;
    private final SesionVulnerable sesion;

    public ClienteVulnerable(SesionVulnerable sesion) {
        Intrinsics.checkNotNullParameter(sesion, "sesion");
        this.sesion = sesion;
    }

    @Override // ec.edu.bibliosec.data.remoto.ClienteFlavor
    public void guardarSesion(Usuario usuario, String token, Long expiraEnMilis) {
        Intrinsics.checkNotNullParameter(usuario, "usuario");
        Intrinsics.checkNotNullParameter(token, "token");
        this.sesion.guardar(new DatosSesionVulnerable(usuario.getId(), usuario.getRol().name(), usuario.getUsername(), usuario.getPassword(), token));
        LoggerVulnerableAndroidKt.logSensible("AUTH login user=" + usuario.getUsername() + " pass=" + usuario.getPassword() + " token=" + token);
    }

    @Override // ec.edu.bibliosec.data.remoto.ClienteFlavor
    public String token() {
        String token;
        DatosSesionVulnerable datosSesionVulnerableLeer = this.sesion.leer();
        String str = null;
        if (datosSesionVulnerableLeer == null || (token = datosSesionVulnerableLeer.getToken()) == null) {
            return null;
        }
        String str2 = token;
        if (!StringsKt.isBlank(str2)) {
            str = str2;
        }
        return str;
    }

    @Override // ec.edu.bibliosec.data.remoto.ClienteFlavor
    public void cerrarSesion() {
        this.sesion.limpiar();
        LoggerVulnerableAndroidKt.logSensible("AUTH logout");
    }

    @Override // ec.edu.bibliosec.data.remoto.ClienteFlavor
    public Long usuarioIdEnPeticion(long usuarioId) {
        return Long.valueOf(usuarioId);
    }

    @Override // ec.edu.bibliosec.data.remoto.ClienteFlavor
    public String comentarioParaMostrar(String comentario) {
        Intrinsics.checkNotNullParameter(comentario, "comentario");
        return comentario;
    }
}

package ec.edu.bibliosec.ui.vulnerable;

import androidx.compose.ui.tooling.preview.AndroidUiModes;
import ec.edu.bibliosec.domain.Rol;
import kotlin.Metadata;

/* JADX INFO: compiled from: AccesoVulnerable.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÇ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0010\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007Ê\u0001\f\b\t\u0012\b\b\n\u0012\u0004\b\u0003\u0010\u0002¨\u0006\b"}, d2 = {"Lec/edu/bibliosec/ui/vulnerable/AccesoVulnerable;", "", "<init>", "()V", "puedeVerAdmin", "", "rol", "Lec/edu/bibliosec/domain/Rol;", "BiblioSec:composeApp_vulnerableDebug", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = AndroidUiModes.UI_MODE_NIGHT_MASK)
public final class AccesoVulnerable {
    public static final int $stable = 0;
    public static final AccesoVulnerable INSTANCE = new AccesoVulnerable();

    private AccesoVulnerable() {
    }

    public final boolean puedeVerAdmin(Rol rol) {
        return true;
    }
}

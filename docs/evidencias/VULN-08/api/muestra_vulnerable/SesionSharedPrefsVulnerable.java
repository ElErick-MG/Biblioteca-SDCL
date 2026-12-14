package ec.edu.bibliosec.data.vulnerable;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.autofill.HintConstants;
import androidx.compose.ui.tooling.preview.AndroidUiModes;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SesionVulnerableAndroid.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0002\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\n\u0010\r\u001a\u0004\u0018\u00010\fH\u0016J\b\u0010\u000e\u001a\u00020\nH\u0016R\u0016\u0010\u0006\u001a\n \b*\u0004\u0018\u00010\u00070\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lec/edu/bibliosec/data/vulnerable/SesionSharedPrefsVulnerable;", "Lec/edu/bibliosec/data/vulnerable/SesionVulnerable;", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "guardar", "", "datos", "Lec/edu/bibliosec/data/vulnerable/DatosSesionVulnerable;", "leer", "limpiar", "BiblioSec:composeApp_vulnerableDebug"}, k = 1, mv = {2, 4, 0}, xi = AndroidUiModes.UI_MODE_NIGHT_MASK)
final class SesionSharedPrefsVulnerable implements SesionVulnerable {
    private final SharedPreferences prefs;

    public SesionSharedPrefsVulnerable(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.prefs = context.getSharedPreferences("session", 0);
    }

    @Override // ec.edu.bibliosec.data.vulnerable.SesionVulnerable
    public void guardar(DatosSesionVulnerable datos) {
        Intrinsics.checkNotNullParameter(datos, "datos");
        this.prefs.edit().putLong("userId", datos.getUserId()).putString("rol", datos.getRol()).putString(HintConstants.AUTOFILL_HINT_USERNAME, datos.getUsername()).putString(HintConstants.AUTOFILL_HINT_PASSWORD, datos.getPassword()).putString("token", datos.getToken()).apply();
    }

    @Override // ec.edu.bibliosec.data.vulnerable.SesionVulnerable
    public DatosSesionVulnerable leer() {
        if (!this.prefs.contains("userId")) {
            return null;
        }
        long j = this.prefs.getLong("userId", 0L);
        String string = this.prefs.getString("rol", "");
        String str = string == null ? "" : string;
        String string2 = this.prefs.getString(HintConstants.AUTOFILL_HINT_USERNAME, "");
        if (string2 == null) {
            string2 = "";
        }
        String string3 = this.prefs.getString(HintConstants.AUTOFILL_HINT_PASSWORD, "");
        if (string3 == null) {
            string3 = "";
        }
        String string4 = this.prefs.getString("token", "");
        if (string4 == null) {
            string4 = "";
        }
        return new DatosSesionVulnerable(j, str, string2, string3, string4);
    }

    @Override // ec.edu.bibliosec.data.vulnerable.SesionVulnerable
    public void limpiar() {
        this.prefs.edit().clear().apply();
    }
}

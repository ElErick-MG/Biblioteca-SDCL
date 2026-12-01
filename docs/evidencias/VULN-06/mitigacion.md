# VULN-06 — Mitigación (F5)

**Implementación segura:** `src/segura/AndroidManifest.xml` + `src/segura/res/xml/network_security_config.xml`.

```xml
<application
    android:usesCleartextTraffic="false"
    android:networkSecurityConfig="@xml/network_security_config" />
```

```xml
<base-config cleartextTrafficPermitted="false">
    <trust-anchors><certificates src="system" /></trust-anchors>
</base-config>
```

El flavor segura **no** declara permiso INTERNET. El flavor vulnerable conserva su overlay con cleartext.

**Verificación real:** manifiesto fusionado en
`composeApp/build/intermediates/packaged_manifests/seguraRelease/processSeguraReleaseManifestForPackage/AndroidManifest.xml`
→ `android:usesCleartextTraffic="false"`, `android:networkSecurityConfig="@xml/network_security_config"`, sin `uses-permission INTERNET`. ✅

Re-test MobSF en F8.

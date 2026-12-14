# Evidencia de ataques contra la API (servidor)

> **Ejecutado:** 14/12/2026, en el PC de desarrollo, contra PostgreSQL 16 local (base temporal creada y borrada por las pruebas).
> **Comando:** `python -m pytest -v` en `server/` con `TEST_PG_URL` apuntando a ese PostgreSQL.
> **Resultado:** **179 passed** en 277 s. Salida completa en [`pytest-api.txt`](pytest-api.txt) y [`pytest-api.xml`](pytest-api.xml) (JUnit).

Cada prueba hace la petición HTTP real a la API (cliente de pruebas de Flask) y comprueba la respuesta y el contenido de la base de datos. En `test_*_vulnerable.py` la prueba pasa si **el ataque funciona**; en `test_*_segura.py`, si **queda bloqueado**.

Esto cubre la parte de servidor. No cubre lo que ocurre en el teléfono: el XSS ejecutándose en el `WebView`, la sesión guardada sin cifrar, `logcat`, el respaldo, el tráfico en claro ni la ofuscación del APK.

| VULN | Ataque | Vulnerable (el ataque funciona) | Segura (bloqueado) |
| :--- | :--- | :--- | :--- |
| 01 | SQLi en login | `test_vuln01_or_1_igual_1_entra_sin_contrasena`, `test_vuln01_comentario_entra_como_bibliotecario` | `test_vuln01_sqli_en_login_no_entra` (4 payloads) → 401 |
| 01 | Fuerza bruta | `test_sin_limite_de_peticiones` | `test_hallazgo_5_bloqueo_persistido_en_bd`, `test_limite_de_peticiones_en_login`, `test_mismo_mensaje_para_usuario_inexistente_y_clave_mala` |
| 02 | SQLi en buscador | `test_vuln02_payload_muestra_restringidos_a_un_lector`, `test_vuln02_union_vuelca_usuarios_y_contrasenas`, `test_vuln02_errores_sql_se_devuelven_al_cliente` | `test_vuln02_payload_del_buscador_no_filtra_restringidos`, `test_vuln02_union_no_expone_usuarios`, `test_comodines_like_se_buscan_como_texto`, `test_errores_en_json_sin_detalles` |
| 03 | XSS almacenado en reseñas | `test_vuln03_xss_almacenado_se_devuelve_sin_escapar`, `test_vuln03_script_almacenado` | `test_vuln03_xss_se_devuelve_escapado`, `test_vuln03_script_escapado`, `test_respuesta_json_con_nosniff` |
| 04 | Datos inválidos | `test_vuln04_acepta_los_payloads_invalidos`, `test_vuln04_dias_fuera_de_rango_y_codigo_con_sql`, `test_vuln04_comentario_sin_limite`, `test_sin_tope_de_prestamos_activos`, `test_transiciones_sin_validar` | `test_vuln04_datos_invalidos_400` (12 casos), `test_vuln04_observacion_gigante_413`, `test_vuln04_alta_con_datos_invalidos_400` (10 casos), `test_maximo_3_prestamos_activos`, `test_transicion_invalida_409`, `test_comentario_invalido_400` |
| 05 | Contraseñas y token | `test_contrasenas_en_texto_plano`, `test_vuln05_token_sin_expiracion_y_secreto_debil` | `test_contrasenas_guardadas_como_hash`, `test_login_correcto_no_devuelve_la_contrasena`, `test_hallazgo_4_token_vencido_rechazado`, `test_token_con_otro_secreto_rechazado`, `test_token_alg_none_rechazado` |
| 07 | Credenciales en el log del servidor | `test_vuln07_credenciales_en_el_log` | — (el modo seguro solo registra el id de usuario y la IP) |
| 09 | JWT editado con rol de bibliotecario | `test_vuln09_token_editado_da_rol_de_bibliotecario` | `test_rol_se_lee_de_la_bd_y_no_del_token`, `test_token_de_usuario_inexistente_rechazado` |
| 09 | BOLA: datos de otro usuario | `test_bola_prestamos_de_otro_usuario_sin_token`, `test_sin_usuario_id_se_listan_todos_los_prestamos`, `test_bola_detalle_de_cualquier_prestamo`, `test_bola_solicitar_a_nombre_de_otro`, `test_bola_resena_a_nombre_de_otro_sin_token`, `test_bola_detalle_de_restringido_sin_token` | `test_bola_usuario_id_ajeno_403`, `test_bola_detalle_de_otro_403`, `test_bola_solicitar_a_nombre_de_otro_403`, `test_bola_resena_a_nombre_de_otro_403`, `test_restringido_no_existe_para_el_lector` |
| 09 | BFLA: funciones de bibliotecario | `test_bfla_listas_del_bibliotecario_sin_token`, `test_bfla_aprobar_sin_token`, `test_bfla_lector_aprueba_con_su_propio_token`, `test_bfla_y_vuln04_alta_sin_token_con_datos_invalidos` | `test_bfla_lector_no_ve_listas_del_bibliotecario`, `test_bfla_lector_no_cambia_estados`, `test_bfla_lector_no_registra_libros_403`, `test_prestamos_sin_token_401` |

Los payloads exactos están en el código de cada prueba, en `server/tests/`. Los ejemplos con `curl` para la demo en vivo están en [`server/README.md`](../../../server/README.md).

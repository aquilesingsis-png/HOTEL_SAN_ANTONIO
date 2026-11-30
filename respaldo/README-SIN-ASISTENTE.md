# Versión sin asistente JDBC

Ejecute `ConfigurarConexion.ps1` una vez desde la carpeta de la instalación y bajo la misma cuenta de Windows que usará el sistema. El script usa el runtime incluido y el mismo código de validación, HikariCP y DPAPI. La aplicación guarda la configuración en `%LOCALAPPDATA%\HotelSanAntonio` y abre directamente el login.

Para reconfigurar se requiere una cuenta autorizada, PowerShell elevado y el marcador administrativo `%ProgramData%\HotelSanAntonio\reconfigurar.allow`, cuyo ACL debe permitir escritura únicamente a Administradores:

```powershell
.\ConfigurarConexion.ps1 -Reconfigurar
```

El parámetro `-Reconfigurar` por sí solo no autoriza el cambio. El responsable de TI debe crear y proteger previamente ese marcador mediante la política de administración de Windows. La aplicación no crea el marcador automáticamente.

La contraseña se envía por entrada estándar del proceso Java y no se pasa como argumento, variable persistente ni archivo temporal. DPAPI vincula el secreto a la cuenta de Windows.

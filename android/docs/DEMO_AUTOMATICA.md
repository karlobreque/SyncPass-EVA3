# Demo automática y grabación del video

> **Objetivo:** generar un video MP4 vertical de ~90 segundos mostrando el flujo por roles, la creación de un proyecto/evento y la inscripción de un beneficiario.
>
> **Importante:** el bloque **“Acceso rápido de demostración”** no aparece en el video. El script inicia sesión antes de empezar a grabar y graba por segmentos.

---

## 1. Comando

Desde la raíz del proyecto:

```bash
python3 tools/demo_80s.py --reset
```

El resultado queda en:

```text
syncpass_demo.mp4
```

> El MP4 resultante no se versiona en el repositorio: es una evidencia de grabación que se genera solo cuando se necesita.

También se puede ejecutar sin grabar para probar el flujo:

```bash
python3 tools/demo_80s.py --no-record
```

## 2. Qué muestra el video

| Segmento | Contenido |
| --- | --- |
| Docente | Resumen con dos proyectos, creación de un proyecto con dos docentes, creación de un evento y recorrido por Proyectos/Resumen/Eventos. |
| Beneficiario | Información del perfil, lista de eventos, inscripción al evento recién creado y pase QR. |

El proyecto y el evento se crean con la hora en el nombre para no chocar con ejecuciones anteriores:

- `Proyecto Demo HHMM`
- `Evento Demo HHMM`

## 3. Por qué no aparece el acceso demo

El script graba en **dos segmentos**:

1. Inicia sesión como Docente **antes** de encender la grabación.
2. Graba el segmento del docente.
3. Cierra sesión e inicia como Beneficiario **sin grabar**.
4. Graba el segmento del beneficiario.
5. Une ambos segmentos con `ffmpeg`.

Por eso el login y la tarjeta de acceso rápido no forman parte del MP4. No se modifica la app.

## 4. Especificaciones del video

| Dato | Valor |
| --- | --- |
| Formato | MP4 / H.264 |
| Resolución | 720 × 1280 (vertical) |
| Duración | ~90 segundos (54 s docente + 36 s beneficiario) |
| Audio | Sin audio (`screenrecord` no graba audio) |
| Tema | Oscuro |

Si se quiere otra duración:

```bash
python3 tools/demo_80s.py --segment-a 52 --segment-b 34
```

La suma de ambos segmentos no debería superar los 90 segundos para mantener el límite solicitado.

## 5. Requisitos

- Emulador o dispositivo conectado por ADB.
- `adb` en `~/Android/Sdk/platform-tools/adb` o en `PATH`.
- `ffmpeg` instalado en el computador.
- App instalada (`cl.kcorp.syncpass`).
- Pantalla desbloqueada y emulador visible.

## 6. Opciones

| Opción | Uso |
| --- | --- |
| `--reset` | Borra los datos de la app y regenera el seed antes de grabar. |
| `--no-record` | Ejecuta el flujo sin grabar, para probar. |
| `--segment-a N` | Segundos del segmento docente. |
| `--segment-b N` | Segundos del segmento beneficiario. |
| `--output archivo.mp4` | Nombre del video final. |
| `--start-delay N` | Espera antes de iniciar. |
| `--serial emulator-5554` | Selecciona un dispositivo concreto. |

## 7. Verificación del resultado

```bash
ffprobe -v error -select_streams v:0 \
  -show_entries stream=width,height,codec_name \
  -show_entries format=duration \
  -of default=noprint_wrappers=1 syncpass_demo.mp4
```

Resultado esperado:

```text
codec_name=h264
width=720
height=1280
duration=~89.9
```

## 8. Notas

- `--reset` borra los datos locales de la app; es intencional para que el video parta del seed limpio.
- El login se hace con los perfiles demo, pero **no se graba**.
- Si el emulador está en otro tamaño, el script sigue usando 720×1280 para el MP4.
- Si `ffmpeg` no está instalado, los segmentos quedan como `segmento_a.mp4` y `segmento_b.mp4`, pero no se unen.

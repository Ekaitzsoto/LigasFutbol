#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
proyecto=$(pwd -P)
war=target/ligas-futbol.war

procesos=$(lsof -nP -t -iTCP:8080 -sTCP:LISTEN | sort -u || true)
if [[ -n "$procesos" ]]; then
    # Comprueba que el puerto pertenece a esta copia del proyecto.
    for pid in $procesos; do
        comando=$(ps -p "$pid" -o args=)
        directorio=$(lsof -a -p "$pid" -d cwd -Fn | sed -n 's/^n//p')
        if [[ "$comando " != *" -jar $proyecto/$war "* ]] &&
           [[ "$directorio" != "$proyecto" || "$comando " != *" -jar $war "* ]]; then
            echo "El puerto 8080 está ocupado por otro proceso (PID $pid)." >&2
            exit 1
        fi
    done

    for pid in $procesos; do
        echo "Deteniendo Ligas de fútbol (PID $pid)…"
        kill -TERM "$pid"
    done

    for pid in $procesos; do
        for ((intento = 0; intento < 30; intento++)); do
            if ! kill -0 "$pid" 2>/dev/null; then
                break
            fi
            sleep 1
        done
        if kill -0 "$pid" 2>/dev/null; then
            echo "El proceso $pid sigue activo tras 30 segundos." >&2
            exit 1
        fi
    done
else
    echo "La aplicación ya está detenida. El puerto 8080 está libre."
fi

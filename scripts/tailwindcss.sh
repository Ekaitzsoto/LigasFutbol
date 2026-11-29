#!/bin/sh
set -eu

version=v4.3.5

case "$(uname -s)-$(uname -m)" in
    Darwin-arm64)
        archivo=tailwindcss-macos-arm64
        esperado=f3f4f5d1727e2b693b8f1c9a1492b5dd87008c86ea286bee1589cb458e6235fc
        ;;
    Darwin-x86_64)
        archivo=tailwindcss-macos-x64
        esperado=a63702686a3ed048b3135d84a73be49ea9d47f880c9b20e54b3ef60934ad8cdf
        ;;
    Linux-aarch64|Linux-arm64)
        if ldd --version 2>&1 | grep -qi musl; then
            archivo=tailwindcss-linux-arm64-musl
            esperado=564dad3028c029b0c69042c66a7a79873ed7289b73fcb7b37973fbf79cb9a32f
        else
            archivo=tailwindcss-linux-arm64
            esperado=ffcd0d21dbd7c605dc12743ff0c0b47debc963c86b399674084c1c8f2c96ecad
        fi
        ;;
    Linux-x86_64)
        if ldd --version 2>&1 | grep -qi musl; then
            archivo=tailwindcss-linux-x64-musl
            esperado=bb050edd13f15006d872a9bb1772b908618a8df6806d30bf095cba26a09e640b
        else
            archivo=tailwindcss-linux-x64
            esperado=e47695cee3f0d90623a91f3939b08bdee610eb5ad99340adff9d4145b284d6cc
        fi
        ;;
    *)
        printf '%s\n' 'Indica el ejecutable oficial de tu plataforma con -Dtailwind.executable=/ruta/a/tailwindcss.' >&2
        exit 1
        ;;
esac

raiz="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
cache="$raiz/.tools/tailwindcss/$version"
ejecutable="$cache/$archivo"

if [ ! -x "$ejecutable" ]; then
    mkdir -p "$cache"
    descarga="$(mktemp "$cache/$archivo.XXXXXX")"
    trap 'rm -f "$descarga"' EXIT
    trap 'exit 1' HUP INT TERM
    curl --fail --silent --show-error --location --retry 2 \
        "https://github.com/tailwindlabs/tailwindcss/releases/download/$version/$archivo" \
        -o "$descarga"

    if command -v sha256sum >/dev/null 2>&1; then
        suma="$(sha256sum "$descarga")"
    else
        suma="$(shasum -a 256 "$descarga")"
    fi
    if [ "${suma%% *}" != "$esperado" ]; then
        printf '%s\n' 'La descarga de Tailwind no coincide con el SHA-256 de la versión oficial.' >&2
        exit 1
    fi

    chmod +x "$descarga"
    mv -f "$descarga" "$ejecutable"
    trap - EXIT HUP INT TERM
fi

exec "$ejecutable" "$@"

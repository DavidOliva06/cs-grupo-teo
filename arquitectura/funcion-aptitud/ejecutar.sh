#!/usr/bin/env bash
# Funciones de aptitud del ADR-002 (ArchUnit) sin pasar por surefire, con salida por regla.
# Uso: ./ejecutar.sh            -> diseño correcto (5/5)
#      ./ejecutar.sh violacion  -> agrega un atajo que rompe las reglas R2 y R3
# Alternativa estándar: mvn test
set -e
cd "$(dirname "$0")"
if [ ! -d lib ] || [ -z "$(ls -A lib 2>/dev/null)" ]; then
  echo "Descargando dependencias de prueba en lib/ con Maven..."
  mvn -q dependency:copy-dependencies -DincludeScope=test -DoutputDirectory=lib
fi
CP="lib/*"
rm -rf target && mkdir -p target/classes target/test-classes
SRC=$(find src/main/java -name "*.java")
[ "$1" = "violacion" ] && SRC="$SRC $(find src/violacion/java -name '*.java')"
javac -encoding UTF-8 -cp "$CP" -d target/classes $SRC
javac -encoding UTF-8 -cp "$CP:target/classes" -d target/test-classes $(find src/test/java -name "*.java")
java -Dstdout.encoding=UTF-8 -cp "$CP:target/classes:target/test-classes" com.rutacolca.arquitectura.Ejecutor

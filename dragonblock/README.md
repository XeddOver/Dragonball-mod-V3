# Dragon Ball – Ultimate Block RPG (0.3.0)
Minecraft 1.21.8 · NeoForge 21.8.57 · Java 21

## Compilar
- En tu PC (con JDK 21 e internet): `./gradlew build` (Windows: `gradlew.bat build`). El JAR queda en `build/libs/`.
- Sin instalar nada: sube el CONTENIDO de esta carpeta (incluida `.github`) a un repositorio de GitHub. En Actions, abre la ejecución y descarga `dbzblock-jar`.

## Instalar
Instala NeoForge 21.8.57 y copia el JAR en `mods/`. En servidor: igual, y también en cada cliente.

## Comandos
`/dbz raza <nombre>`, `/dbz stats`, `/dbz asignar <fuerza|defensa|resistencia|velocidad> <n>`

## Controles
M: personaje (raza, aspecto, estadísticas). V: cargar Ki. R: técnica (mantener y soltar). Alt izquierdo + rueda: cambiar técnica. G: transformarse. H: volar.
Maestro: genera uno desde la pestaña creativa "Dragon Ball" y haz clic derecho.

## Cambios de esta revisión (fase 1)
- Pantalla de selección de raza con ficha, confirmación y cierre al confirmar el servidor.
- M abre el menú RPG (Estado, Poderes, Misión, Aspecto) cuando ya hay raza.
- Se retira al entrar el vuelo que pudiera quedar guardado en supervivencia.
- Saibaman y dinosaurios ya no aparecen como bebés.

## Estado
Escrito, SIN compilar ni probar en juego. Solo `test/ProgressionTest.java` se ha ejecutado.
Sonidos y texturas son originales, generados para este proyecto.

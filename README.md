[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/Sn8wv7lZ)

# YABC - Yet Another Battle City

## Universidad, Facultad y Materia
- **Universidad**: Universidad de Buenos Aires
- **Facultad**: Facultad de Ingeniería
- **Materia**: Paradigmas de Programación
- **Catedra**: Essaya

## Docentes y Docente Corrector
- **Profesor**: Diego Essaya
- **Jefe de Trabajos Prácticos**: Santiago Maraggi
- **Docente corrector**: Luca Salluzzi


## Miembros del Grupo: Kupa-Ururi
- **Martin Ariel Kupa**
- **Rodrigo Luciano Ururi**

## Descripción del Proyecto
**YABC** es una implementación del videojuego **Battle City**, desarrollado en Java con JavaFX. El juego consta de 3 niveles donde el objetivo principal es proteger la base representada por un águila mientras se destruyen los tanques enemigos. El jugador puede jugar de manera individual o en modo cooperativo, y debe atravesar obstáculos, destruir tanques enemigos y recoger power-ups que lo ayudaran para mejorar sus habilidades.

## Compilacion

Requisitos:
- Maven
- JDK >=24

Para compilar:
```sh
mvn package assembly:single
```
Dicho comando crea el archivo `presentation/target/presentation-1.0-SNAPSHOT-jar-with-dependencies.jar`, el cual se ejecuta con:
```sh
java -jar presentation/target/presentation-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Instrucciones de Juego

### Controles

- **Jugador 1**:
  - Movimiento: **W** (arriba), **A** (izquierda), **S** (abajo), **D** (derecha)
  - Disparo: **Espacio**

- **Jugador 2**:
  - Movimiento: Flechas del teclado (arriba, abajo, izquierda, derecha)
  - Disparo: **Enter**

### Objetivos

- Defender la **base** (representada por un águila) de los ataques enemigos.
- Derrotar todos los enemigos en pantalla para completar el nivel.
- Recoger **power-ups** que mejoran las habilidades de los jugadores.
- El juego consta de **3 niveles**. Si los jugadores derrotan todos los enemigos en cada nivel, avanzan al siguiente. El juego termina en victoria si se completan los 3 niveles.

#### Interacciones Especiales:
- Si un jugador dispara accidentalmente a otro, el jugador afectado quedará **congelado** temporalmente (no podrá moverse, pero sí disparar).
- Si un jugador destruye la **base** por error, el juego termina inmediatamente.

### Power-ups

Los **power-ups** son objetos especiales que pueden ayudar a los jugadores durante el juego. Los power-ups disponibles son:

- **Granada**: Destruye todos los enemigos en pantalla (si no hay enemigos en spawn, se gana el nivel).
- **Casco**: Otorga **invulnerabilidad temporal** por 10 segundos.
- **Estrella**: Mejora el disparo del tanque del jugador.


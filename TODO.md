# Presentacion

## UI
* Pantalla inicio
* Animaciones
* SFX
* Recibir inputs
  * Mapear los inputs a Acciones del juego, y comunicarlo

# Logica

## GameWorld
* Manejo de Actores 
  * El entorno (bloques) son actores? NO tienen update, pero si tienen colision
* game loop, 
  * game over.
  * spawning
  * colisiones
    * Ciertos tipos de actores colisiones pero otros no
  * **Los tanques se convierten en bloques**
  * Agote la cola de acciones

### Bullet

#### Estados
- Traveling
- Colliding?

### Enemigos
- Son actores (colision y logica)
- Los tipos de enemigos son enums con datos
  - Velocidad
  - Vida
  - FireRate

### Powerups
**Probabilidad de aparición: 20% por enemigo destruido (un powerup por vez)**
Tienen colision pero son intangibles

OJO, hay que diferencia entre el actor Poweup y el efecto powerup

### Player
- Tiene que saber sus powerups. Esto no implica acoplamiento?

#### PlayerState
- Idle
- Moving


## LevelParser

**La clase que carga el nivel desde XML debe ser independiente de la clase que representa el nivel**

## Como hacemos?

* Comunicar logica con presentacion
  * Tipo game over
  * Generar sonidos, etc
* Los tanques disparan proyectiles en línea recta. Solo se permite un disparo activo por jugador hasta que impacte o desaparezca.
  * Quien debera mantener la info de esto?
* Todo el sistema de colisiones
* Quien es responsable de eliminar actores
  * GameWorld
  * Los actores le tienen que comunicar al GameWorld. Esto esta relacionado a las colisiones.

# QUe hacemos ahora?
* Describir el control-flow del programa
  - Main arranca con la presentacion
  - Tocar "Jugar"
  - Cambia el scenario de javafx
  - La presentacion invoca a la logica, lanza un AnimationTimer?
    - El animation timer llama a GameWord::advance
    - Cuando el GameWorld reporta stage clear, se crea un nuevo gameworld con un nuevo stage. Hasta game over
    - Se vuelve al menu
  - Renderizado + SFX concurrente
  - Tomar inputs
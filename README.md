# Pulso

**[Descargar Pulso para Android · APK de la última versión](https://github.com/jlalla/Pulso/releases/latest/download/Pulso.apk)**

Requiere Android 8.0 o posterior. Abrí el APK desde el celular para instalar o actualizar la app.

Temporizador de intervalos para Android pensado para entrenamientos tipo Tabata. Funciona sin conexión, sin cuenta y sin permisos de red. Las rutinas se guardan en el dispositivo.

## Cómo entrenar

1. Elegí cuántas rondas vas a hacer y cuántos ejercicios tiene cada una.
2. Ajustá los tiempos con **+** y **−** o tocá un valor para ingresar los segundos exactos. Podés poner los descansos en cero.
3. Usá **Poner nombres** para identificar los ejercicios. La secuencia se repite en cada ronda.
4. Elegí el sol para el tema claro o la luna para el oscuro. El tema activo se marca en verde. Con el sonido activado, vas a escuchar un aviso cuando falten 3, 2 y 1 segundos para terminar la rutina.
5. Tocá **Guardar** para conservar la rutina y recuperarla desde **Mis rutinas**.
6. Tocá **Empezar**. Tenés cinco segundos para prepararte.

Durante la sesión vas a ver la ronda y el ejercicio actuales, la cuenta regresiva del intervalo, el tiempo restante total y qué viene después. Podés pausar, continuar o terminar antes. Mantené la app abierta durante el entrenamiento. La pantalla permanece encendida.

## Ejemplo de rutina

| Ajuste | Valor |
| --- | --- |
| Rondas | 2 |
| Ejercicios por ronda | 3 |
| Ejercicios | Sentadillas, plancha y saltos |
| Tiempo por ejercicio | 20 s |
| Descanso entre ejercicios | 10 s |
| Descanso entre rondas | 60 s |

La rutina dura **3 min 40 s**, más los 5 segundos de preparación. Entre rondas se aplica únicamente la pausa de 60 segundos. El entrenamiento termina con el último ejercicio.

## Compilar e instalar

Necesitás Android SDK 36 y un JDK compatible con Gradle 8.13, por ejemplo JDK 21. La app funciona en Android 8.0 (API 26) o posterior.

Abrí el proyecto en Android Studio y ejecutá el módulo `app`, o compilá desde la raíz con el wrapper incluido.

**Windows**

```powershell
.\gradlew.bat assembleDebug
```

**macOS y Linux**

```sh
./gradlew assembleDebug
```

El APK de depuración queda en `app/build/outputs/apk/debug/app-debug.apk`. Para instalarlo en un dispositivo conectado con depuración USB habilitada, ejecutá `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Pruebas

La prueba de la lógica de intervalos verifica 64 combinaciones de rondas, ejercicios y descansos. Se puede ejecutar sin emulador desde la raíz del proyecto.

```sh
javac -d build/tests app/src/main/java/app/pulso/timer/Routine.java RoutineTest.java
java -cp build/tests app.pulso.timer.RoutineTest
```


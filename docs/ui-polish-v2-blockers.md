# UI polish v2 blockers

- Screenshot rendering (Paparazzi or Roborazzi) is not on the classpath. This environment did not add a new Gradle plugin. Layout is checked by unit tests for contrast and stray `Color(0x` literals, not by rendered pixels.
- Final mascot art and sound effects are out of scope. Kili stays the existing drawn parrot. `SoundEffects` is not wired yet.
- New chrome strings were copied in English into every locale so the parity test stays green. They need translation.
- Boli and Moli as land characters are not drawn. Flag for design review.

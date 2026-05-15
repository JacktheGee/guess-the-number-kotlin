# Guess The Number – The Irritated Oracle

A small Jetpack Compose Android game where an increasingly irritated oracle challenges the player to guess a secret number between 1 and 100.

Each incorrect guess raises the oracle’s annoyance level. Reach maximum annoyance and the oracle ends the game.

---

## Features

- Built entirely with Jetpack Compose
- Floating animated oracle character
- Dynamic oracle dialogue
- Annoyance meter system
- Sound effects on incorrect guesses
- End-game dialog system
- Randomized responses
- Fully local/offline gameplay

---

## Example
![Game Screen](screenshots/Game.png)

---

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Android MediaPlayer
- Compose Animations

---

## How It Works

- The app generates a random number between `1` and `100`
- The player submits guesses
- Incorrect guesses:
  - Trigger a sound effect
  - Increase the oracle's annoyance level
  - Produce randomized sarcastic responses
- Correct guesses end the game with a victory dialog
- If annoyance reaches `100`, the oracle gives up and reveals the number

---

## Project Structure

```text
app/
└── src/
    └── main/
        ├── java/com/example/guessthenumber/
        │   ├── MainActivity.kt
        │   └── ui/theme/
        └── res/
            ├── drawable/
            └── raw/
```

---

## Future Improvements

- Difficulty settings
- Hot/cold hint system
- Persistent high scores
- Oracle voice lines
- More animations and visual effects
- Different oracle personalities
- Settings menu
- Dark mode support

---

## Getting Started

### Clone the repository

```bash
git clone https://github.com/JacktheGee/guess-the-number-kotlin.git
```

### Open in Android Studio

1. Open Android Studio
2. Select **Open**
3. Choose the project folder
4. Run the app on an emulator or Android device

---

## Requirements

- Android Studio Hedgehog or newer
- Android SDK 24+
- Kotlin support enabled

---

## License

MIT License

Feel free to modify, learn from, and expand the project.

---

## Credits

Wallpapercave for the background:
https://wallpapercave.com/wp/wp7505890.jpg

Myinstants/Minecraft for the 'hurt' sound:
https://www.myinstants.com/en/instant/minecraft-hurt/

'Dreaming of Light' on itch.io for the Djinn sprite:
https://maxymax333.itch.io/7t4e-djinn

---

## Author

Created by Jack Garner.

# OX Plugin

A Minecraft Spigot/Paper plugin that implements the classic OX (True/False) game.

## Features
- **Region Integration**: Uses WorldGuard regions to detect players in YES, NO, or NONE zones.
- **Automated & Manual Modes**: Run the game fully automatically or control each round manually.
- **Visual Feedback**:
  - BossBar with current question and timer.
  - ActionBar with countdown and player count.
  - Titles/Subtitles for correct answers.
  - Sound effects for win/loss/correct answer.
- **Customizable**: All messages, titles, and region names are configurable in `config.yml`.
- **PlaceholderAPI Support**: Use `%ox_alive%` to verify how many players are remaining in the arena.

## Requirements
- Java 21+
- Spigot/Paper 1.16+ (Built for 1.21.4)
- **WorldGuard**: Required for region detection.
- **FastAsyncWorldEdit (FAWE)**: Required for arena operations.
- **PlaceholderAPI**: Optional, for placeholders.

## Installation
1. Build the project using Maven: `mvn package`
2. Drop the generated JAR into your server's `plugins` folder.
3. Install **WorldGuard** and **FastAsyncWorldEdit**.
4. Restart the server.

## Commands
- `/ox start <auto|manual>` - Start the game.
- `/ox stop` - Stop the current game.
- `/ox next` - Proceed to the next question (Manual mode).
- `/ox setspawn` - Set the fallback spawn point for eliminating players.
- `/ox reload` - Reload configuration.

## Configuration
Check `config.yml` to customize messages, region names, and times.
Default region names:
- `OX_YES`
- `OX_NO`
- `OX_NONE`
- `OX_FALL` (for elimination)
- `OX_ARENA` (general arena area)

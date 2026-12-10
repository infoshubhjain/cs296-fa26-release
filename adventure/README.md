# Scenario/Situation

Your interview is about to start at the campus career center, but your laptop is dead. To make matters worse, the room number on your invitation is wrong.

Your goal is to explore the building, find a place to charge your laptop, and get to the right room to join the call.

You start at the entrance with the invitation in your inventory. The laptop is on a bench there. The game has nine rooms, including reception, a cafe, an IT desk, and the interview room.

## Running the game

You need Clojure installed. From the `adventure` directory, run:

```sh
clojure -M:run
```

If you are at the root of this repository, first run `cd adventure`. Type a command at the `>` prompt and press Enter. Type `quit` to leave the game.

## Commands

| Command | What it does |
| --- | --- |
| `help` | Show a short command list in the game. |
| `n`, `s`, `e`, `w` | Move north, south, east, or west. You can also type the full direction (`north`, etc.) or `go north`, `go south`, `go east`, `go west`. |
| `look` or `look around` | Show the room description, items in the room, and exits. |
| `examine laptop`, `examine invitation` | Read an item's description if it is in the room or your inventory. `look at laptop` also works. |
| `read invitation` | Read the invitation and find the updated room number. |
| `i` or `inventory` | Show what you are carrying. |
| `take laptop` | Pick up the laptop when it is in your current room. |
| `drop laptop` | Leave the laptop in your current room. You can pick it up again later. |
| `charge laptop` | Charge the laptop while carrying it at the charging station. |
| `join call` | Win if you are in the interview room with the charged laptop. |
| `quit` | End the game. |


## Hints and winning paths

If you want to figure it out yourself, start by taking the laptop and reading the invitation. Reception and the room descriptions give directions. You must carry the laptop to the charging station before joining the call in Room 204.

Here is a direct route. Enter these commands one at a time:

```text
take laptop
read invitation
north
east
east
charge laptop
north
join call
```

You can also reach the interview room through the waiting area after charging:

```text
take laptop
north
east
east
charge laptop
west
west
north
east
join call
```

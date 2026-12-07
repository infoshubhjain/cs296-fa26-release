# The Interview Is in Ten Minutes

A small text adventure set in a campus career center. Your invitation has the wrong room number and your laptop is dead. Find the correct room, charge the laptop, and join the interview call.

Run from this directory:

```sh
clojure -M:run
```

Type `help` in the game for commands. Movement accepts `n`, `s`, `e`, `w`, full directions, or `go north` and similar phrases. You can also `look`, `examine laptop`, `read invitation`, `take laptop`, `drop laptop`, check `inventory` (`i`), `charge laptop`, `join call`, or `quit`.

Run tests with:

```sh
clojure -M:test
```

The game lives in `src/adventure/core.clj`; its tests are in `test/adventure/core_test.clj`.

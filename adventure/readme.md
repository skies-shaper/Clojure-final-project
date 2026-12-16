# The Doomsday Equation
### A short work of Interactive Fiction by Alexander Shapinsky
### CS 225 Honors section, Fall 2026

## How to run

clone this repo, and run `Clojure -M:run` in the `adventure/` folder

## Functions
1) `dont-elapse-turn` and `error`: There is a turn counter implemented to create a time limit on the player; some actions *shouldn't* tick down this counter (for example, checking your inventory or examining scenery), and it was my intention that an input error shouldn't unduly impact the player

2) `init-rooms` is a fairly similar structure as in the starter code; I added `laptops` and `init_suspicion` fields to each of the rooms in order to make the "theft" and "suspicion" mechanic (to be explained later) easier to implement.

3) The base item struct in `init-items` has also been added on to: taking inspiration from mechanics available in Inform7 (a language more tailored to this sort of project, which I've been using in GSD 409 this semester), I added an `:understand` set (so that the player can make typos, or call items shorter names / misname them, and still have the code work as intended for them), and bools keeping track of whether the item is fixed in place, whether it is a singular or plural noun, optional text to print instead of the default "you can see X here", and whether the item should be announced to the player. 

- The `:understand`set also necessitated a `get-item-w-understand-in` function, to get the item that an understand rule could refer to, that is referenced by take-thing and examine-thing.

4) I expanded the `status` function to update the player with regards to points / number of turns left / what rooms are adjacent to them, and what items are visible

5) The `take-thing` and `examine-thing` functions check whether an item is located where the player is, and take it or print its description respectively. `examine-thing` also works on things the player is holding. `drop-thing` removes the item from the player's inventory and puts it back in the current room's held objects.

6) The `ineventory` recurses through the player's inventory and prints it out.

7) The `steal` function collects laptops from the room the player is in, warning them if they are raising too much suspicion.

8) The `freeze` function prevents the current location's suspicion from going up for several turns.

9) The `deposit` function increases the player's score and removes the laptops they have stolen from their inventory

10) To make it harder to get the freeze gun (and encourage exploration), the player must also find the *ice gem* on the third floor to `activate` the freeze gun, replaceing `:freeze_gun_off` with a `:freeze_gun_on` that lets the player use the `freeze` action.
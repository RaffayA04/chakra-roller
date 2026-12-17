# Refactoring Study: Chakra Roller

Raffay Ahmed, TCSS 305, Autumn 2026

The chakra roller is a Java console program I wrote in May 2024, before this course. It asks for a character's age, rolls dice for their chakra reserves, and lets them spend "Tip the Scales" points (TTS) to improve the lowest die. A 9 or 10 "explodes", which means it earns another die.

It works, but it was one class of static methods and static fields. I took on three problems.

## The safety net

The program had no tests, so that was the first problem. The study starts with 37 characterization tests. Each one plays a whole session with scripted input and scripted dice, then compares everything the program printed. The tests record what the program does, including behavior I think is wrong. All 37 passed on the original code, and the same two test files, unchanged, pass on the refactored code.

## Problem 1: The exploding dice rule lived in four places

`reserveCalc`, `diceCalc`, `tipTheScales_max` and `tipTheScales_reroll` each had their own copy of the rule. Nothing even called `diceCalc`. This is the loop from `tipTheScales_reroll`:

```java
list.remove(lowDice);
list.add(newDice);
int counter = 1;
for(int i =1; i<=counter;i++)
{
    if(newDice>=9)
    {
        newDice = rand.nextInt(10)+1;
        counter++;
        list.add(newDice);
    }
}
```

**What it costs.** Making dice explode on 8 would mean editing four methods, and missing one gives a game where the rule depends on which menu option you picked. That isn't hypothetical, because the copies already disagree. `reserveCalc` adds an exploding die to the list twice, and the others add it once.

**The change.** A new `DicePool` class owns the dice and the rules for changing them:

```java
private void replaceLowest(final int die) {
    myDice.remove(Collections.min(myDice));
    addWithExplosions(die);
}

private void addWithExplosions(final int firstDie) {
    int die = firstDie;
    myDice.add(die);
    while (explodes(die)) {
        die = rollDie();
        myDice.add(die);
    }
}
```

Maximizing is now `replaceLowest(SIDES)`, and the explosion threshold is one constant. I could have pulled the loop into a static helper in the original class, which is a smaller change. But the list would still be a static field that any method could edit, so nothing would stop a fifth copy.

**What it cost me.** The two kinds of roll don't share as much as I wanted. `rollOpening` still has its own loop, because the opening roll lists an exploding die twice and I wasn't allowed to change that. Also, `rerollLowest` has to return whether the new die was lower, equal or higher, only because the original prints slightly different output for each.

## Problem 2: Strings and if chains standing in for types

The age group was a `String`, set in one method and checked again in another:

```java
if (ageGroup.equals("Child")) {
    reserveCalc();
}
else if (ageGroup.equals("Young"))
{
    reserveCalc();
}
else if(ageGroup.equals("Adult"))
{
    reserveCalc();
}
```

All three branches do the same thing. The bloodline (KKG) question had the same shape: five branches that set `TTS` and then all made the same call.

**What it costs.** Adding an "Elder" group means editing `age()` and also remembering this chain. If I forget the chain, the program still compiles, but an Elder rolls no dice at all and the first attempt to spend TTS crashes on an empty list. The compiler can't help, because any string is a legal age group.

**The change.** Each concept became an enum that carries its own data:

```java
CHILD(14, 3),
YOUNG(18, 5),
ADULT(Integer.MAX_VALUE, 7);
```

`KekkeiGenkai` does the same with a letter, a label and a starting TTS, and the menu text is built from those constants. Adding a choice is now one line, and it can't be missing from the menu. A `switch` on the letter would have been shorter, but the letter, the label and the TTS would still be in separate places that have to agree.

**What it cost me.** There are two more files to open, and reading `KekkeiGenkai` requires following a stream where the old chain could be read top to bottom. `AgeGroup.forAge` also depends on the constants being declared youngest first. If someone adds one out of order, it compiles and gives wrong answers. I documented that, but a comment is weaker than a compiler error.

## Problem 3: Game rules tangled with the console

`tipTheScales_reroll` rolled a die, decided whether to keep it, edited a static list, added up the reserves and printed the result. I can't name that method honestly without using "and". The points, the dice and the die count were all static fields that any method could change.

```java
int newDice = rand.nextInt(10) + 1;
Integer lowDice = list.stream().min(Integer::compare).get();
if (lowDice > newDice)
{
    System.out.println(list);
}
else if (newDice > lowDice)
{
    // ... the replace and explode loop from Problem 1 ...
}
int sum = list.stream().mapToInt(Integer::intValue).sum();
System.out.println(list.toString());
System.out.println("\nYour new chakra reserves are at: " + sum * 10);
```

**What it costs.** The rules can't be used without a console, so moving this to a chat bot or a GUI would mean rewriting them. It also made testing harder. Static fields survive between runs, so a second test would start with the first test's dice. My tests have to load the program in a new class loader for every session to get around that.

**The change.** `DicePool` never reads or prints. `chakraRoller` only asks questions and prints answers. The remaining points are now a parameter and a local variable, and a loop replaced the method that called itself. The re-roll is now split in two:

```java
// DicePool: the rule
int rerollLowest() {
    final int die = rollDie();
    final int comparison = Integer.compare(die, Collections.min(myDice));
    if (comparison > 0) {
        replaceLowest(die);
    }
    return comparison;
}

// chakraRoller: the conversation
private static void reroll(final DicePool dice) {
    final int comparison = dice.rerollLowest();
    if (comparison < 0) {
        System.out.println(dice);
    }
    System.out.println(dice);
    System.out.println("\nYour new chakra reserves are at: " + dice.getReserves());
}
```

I considered also putting the console behind an interface. With only one kind of interface today, that would be a layer built for a guess.

**What it cost me.** To follow one re-roll you now read two files instead of one. And the job isn't finished: `console` and `rand` are still static and not final, because the same tests had to be able to set them before and after.

## Bugs I found and left alone

- An opening 9 or 10 is listed and counted twice. Rolling 9, 1, 1, 1 gives 210 reserves instead of 120. The Git history shows the second `add` arrived in commit `7c56bb5`; before that, each die counted once.
- A lower re-roll prints the dice twice.
- An unknown letter at either menu ends the program without a message.
- A negative age is accepted as a child.

Each has a test recording the current behavior, so a later fix will be a deliberate change to a test.

## What I would do differently

I would start with the dice rules and leave the questions for last. I wrote this in the order a player sees it, so each rule ended up inside the menu option that needed it first, and when the next option needed the same rule, copying was the quickest way to get it. Writing one method that rolls, and printing its result somewhere else, would have prevented most of Problems 1 and 3. I would also delete old code instead of commenting it out. About 100 of the original file's 328 lines were earlier versions of methods that Git had already saved.

## AI Disclosure

I used AI to guide me through writing the detailed tests as well as making a skeleton of this .MD file. Parts of the refactoring logic were also guided through AI-Usage. Opus 5.5
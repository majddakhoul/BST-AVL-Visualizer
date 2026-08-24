<div align="center">

<br/>

<h1>BST & AVL Tree Visualizer</h1>

<p><strong>Two classic trees, one live GUI</strong><br/>
Insert, delete, and search on a plain Binary Search Tree and a self-balancing
AVL Tree side by side — click any AVL node and fix its rotation by hand while
a built-in console narrates every step, live.</p>

<p>
  <img src="https://img.shields.io/badge/language-Java-orange?style=flat-square&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/GUI-Java%20Swing-blue?style=flat-square" alt="Java Swing"/>
  <img src="https://img.shields.io/badge/data%20structures-BST%20%7C%20AVL-6f42c1?style=flat-square" alt="Data Structures"/>
  <img src="https://img.shields.io/badge/dependencies-none-brightgreen?style=flat-square" alt="No dependencies"/>
  <img src="https://img.shields.io/badge/license-MIT-orange?style=flat-square" alt="License"/>
</p>

<p><a href="README.ar.md">العربية</a></p>

<br/>

</div>

---

```
┌─────────────────────────────┬───────────────────────┐
│                             │ Console               │
│        (tree canvas)        │ [12:03:41] Insert 7…  │
│                             │ [12:03:41]   7<10→L   │
│                             │ [12:03:41]   node made│
└─────────────────────────────┴───────────────────────┘
[ Value: __ ] Insert Delete Search  Random  Clear  Speed:▾
```

---

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [The story of two trees](#the-story-of-two-trees)
- [How the AVL "fix" button works](#how-the-avl-fix-button-works)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Using the app](#using-the-app)
- [The algorithms, briefly](#the-algorithms-briefly)
- [Learn more](#learn-more)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [License](#license)

## Overview

This project began life as a small NetBeans exercise implementing a plain
Binary Search Tree in Java (insert, delete, search, min/max, balanced
rebuild). It has been rebuilt into a full, dependency-free Swing GUI that
teaches — rather than just implements — two data structures:

- A **plain Binary Search Tree**, which is fast on average but can degrade
  into a linked list (O(n) operations) if you feed it sorted data.
- An **AVL Tree**, the first self-balancing BST ever published (Adelson-Velsky
  & Landis, 1962), which uses rotations to guarantee O(log n) height no
  matter what order you insert values in.

Both trees live in their own tab, share the same look and feel, and both
narrate what they're doing in a live console so you can actually follow the
algorithm's reasoning instead of just seeing the end result.

## Features

- **Two tabs, one app** — Binary Search Tree and AVL Tree, built on the
    same reusable canvas so they're easy to compare.
- **Click-to-select nodes** — click any node in the AVL tree to select it
    (amber ring). Nodes that break the AVL invariant (`|balance factor| > 1`)
    are automatically outlined in red so they're easy to spot.
- **Manual "Fix selected node → AVL" button** — insert values with
    auto-balancing turned *off*, let the tree get lopsided on purpose, pick the
    offending node yourself, and press Fix. The tree performs exactly the
    rotation(s) needed at that node (LL, RR, LR, or RL) and nothing else, live.
- **"Balance whole tree" button** — a bottom-up sweep that fixes every
    unbalanced node in one click, for when you just want a clean tree.
- **Optional auto-balance mode** — flip a checkbox to make the AVL tree
    behave like a textbook AVL implementation instead (rebalances after every
    insert/delete automatically), so you can compare both teaching modes.
- **Live console** — every operation (insert, delete, search, rotate,
    rebuild) is narrated step by step with a timestamp, exactly like a verbose
    CLI tool, but inside the GUI.
- **Adjustable animation speed** — Slow / Normal / Fast / Instant, so you
    can slow down to study a tricky rebalance or speed through a stress test.
- **Live stats** — size, height, and balance/validity status update after
    every operation.
- **Traversals & queries** — in-order / pre-order / post-order printouts,
    find-min, find-max, and a "rebuild balanced" one-shot reconstruction for
    the plain BST.
- **Random fill** — drop 8 random values in one click to quickly build an
    interesting (often unbalanced) tree to experiment on.
- **Clean separation of concerns** — the tree logic (`binarysearchtree`,
    `avltree`) has zero dependency on Swing. The GUI (`gui`) only ever talks to
    the trees through a small `OperationLogger` callback interface. You can
    reuse the tree classes headlessly (e.g. in unit tests) with no GUI at all.

## The story of two trees

Imagine two librarians who both organize books by call number.

**Librarian BST** is fast and never stops to think ahead. Hand her a new
book, she compares it to the book on the front shelf, walks left or right,
compares again, and puts it wherever she first finds an empty spot. Most
days this works beautifully. But if you hand her a *sorted* stack of
returns — 1, 2, 3, 4, 5... — she keeps walking right every single time, and
her "shelf" quietly turns into a single, ever-growing hallway. Finding book
#5000 now means walking past 4999 others.

**Librarian AVL** does the same comparisons, but after every single book she
places, she asks one extra question: *"did that last move tip any shelf more
than one level lopsided?"* If yes, she doesn't panic and rebuild everything —
she does a small, local swap (a *rotation*): the overloaded shelf and its
heavier child trade places, and balance is restored in that one spot. She
repeats that check on her way back to the front desk. It costs her a little
more bookkeeping per book, but she can *guarantee* nobody ever has to walk
more than roughly `log₂(n)` shelves to find anything, no matter what order
the books arrive in.

This project puts both librarians on screen, side by side, so you can watch
the difference with your own eyes: insert `1, 2, 3, 4, 5, 6, 7` into the BST
tab and watch it become a staircase; do the same in the AVL tab with
auto-balance on and watch it stay short and wide. Then switch AVL to manual
mode, make your own mess, and be the librarian yourself — pick the tipped
shelf and fix it.

## How the AVL "fix" button works

With **Auto-balance** unchecked, `Insert` behaves exactly like a plain BST
insert — no rotations happen automatically, so the tree can become
unbalanced (a red ring appears on any node whose balance factor is outside
`[-1, 1]`).

When you click a node and press **Fix selected node → AVL**, the app:

1. Looks up that node's current balance factor (`height(left) − height(right)`).
2. Decides which of the four classic cases applies:
   - **Left-Left** → a single right rotation.
   - **Right-Right** → a single left rotation.
   - **Left-Right** → rotate the left child left, *then* rotate the node right.
   - **Right-Left** → rotate the right child right, *then* rotate the node left.
3. Performs only that rotation, at only that node — ancestors are **not**
   automatically rebalanced, so you can see one fix at a time and, on a
   messier tree, work your way up node by node.
4. Logs every step (which case, which rotation, which nodes traded places)
   to the console and redraws the canvas live.

```
Left-Left case                Right-Right case
      z                             z
     /                                \
    y            rotate right          y
   /            ───────────►            \
  x                                      x

      y                             y
     / \                           / \
    x   z                         z   x
```

If you'd rather not fix nodes one at a time, **Balance whole tree** runs the
same rebalance logic bottom-up across every node until the whole tree
satisfies the AVL invariant.

## Getting started

### Requirements

- A JDK (Java **8** or newer). Only the standard library is used — no
  external dependencies, no build tool required.

### Run it

**macOS / Linux:**

```bash
./run.sh
```

**Windows:**

```bat
run.bat
```

Both scripts just compile every file under `src/` into `bin/` and launch
`Main`. If you'd rather do it by hand (or use an IDE):

```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")   # or: for /r src %f in (*.java) do ... on Windows
java -cp bin Main
```

Any IDE that understands a plain `src/` folder (IntelliJ IDEA, Eclipse,
NetBeans, VS Code + Java extension) can also just open this folder as a
project and run `Main.java` directly.

## Project structure

```
BST-AVL-Visualizer/
├── src/
│   ├── Main.java                     # application entry point
│   ├── common/
│   │   └── OperationLogger.java      # callback interface trees use to narrate steps
│   ├── binarysearchtree/
│   │   ├── Node.java                 # plain BST node
│   │   └── BinarySearchTree.java     # insert/delete/search/traversals, GUI-agnostic
│   ├── avltree/
│   │   ├── AVLNode.java              # AVL node (value + cached height)
│   │   └── AVLTree.java              # auto-balancing AND manual "fixNode" logic
│   └── gui/
│       ├── MainFrame.java            # top-level window, tab host
│       ├── BSTPanel.java             # BST tab: controls + canvas + console
│       ├── AVLPanel.java             # AVL tab: controls + selection + fix buttons
│       ├── TreeCanvas.java           # generic tree renderer + click detection
│       ├── VisualNode.java           # drawing-only node model (decouples canvas from tree types)
│       ├── ConsolePanel.java         # scrolling log panel, implements OperationLogger
│       └── LiveLogger.java           # paces/redraws the canvas as the tree logs steps
├── run.sh
├── run.bat
├── LICENSE
├── .gitignore
└── README.md
```

The `binarysearchtree` and `avltree` packages have **no import of anything
in `javax.swing`** — they only know about `common.OperationLogger`. That
means the exact same tree code that powers this GUI could power a unit test
suite or a command-line tool with no changes.

## Using the app

Every screen below is captured with real screenshots in [`docs/UI_GUIDE.md`](docs/UI_GUIDE.md) — this section is a quick summary; that guide walks through both tabs, a full insert/search/delete/traversal sequence, and the manual AVL-fixing workflow one step at a time.

### Binary Search Tree tab

1. Type a number in the **Value** field and click **Insert** — watch the
   console explain each left/right comparison as it walks down to an empty
   spot.
2. Insert several *ascending* values (e.g. `10, 20, 30, 40, 50`) and watch
   the tree lean hard to the right — this is the classic BST worst case.
3. Click **Rebuild balanced** to reconstruct a perfectly balanced shape from
   the current values (a one-shot fix, not a self-balancing structure).
4. Use **Delete**, **Search**, **Find min / Find max**, and the traversal
   buttons to explore the rest of the API.
5. **Random fill (8)** drops in 8 random unique values if you just want
   something to look at quickly.

### AVL Tree tab

1. Leave **Auto-balance on insert/delete** unchecked (the default) and
   insert a few ascending values — the tree behaves like a plain BST and a
   node will get a **red ring** once it becomes unbalanced.
2. **Click the red-ringed node** — it gets an amber selection ring, and the
   label under the controls shows its live balance factor.
3. Click **Fix selected node → AVL** and watch the console narrate the
   rotation, then watch the canvas redraw with the rotation applied.
4. Repeat for any other unbalanced node, or just click **Balance whole
   tree** to fix everything in one pass.
5. Tick **Auto-balance on insert/delete** to switch to textbook AVL
   behaviour instead — every insert/delete now keeps the tree balanced on
   its own, and you can compare the rotation log against what you did
   manually.
6. Use the **Speed** dropdown to slow the animation down while you study a
   tricky multi-step rebalance, or set it to *Instant* for large stress
   tests.

## The algorithms, briefly

| Operation      | Plain BST (avg / worst) | AVL Tree (avg / worst) |
|----------------|--------------------------|--------------------------|
| Search         | O(log n) / O(n)          | O(log n) / O(log n)     |
| Insert         | O(log n) / O(n)          | O(log n) / O(log n)     |
| Delete         | O(log n) / O(n)          | O(log n) / O(log n)     |
| Space          | O(n)                     | O(n)                    |

- **BST insert/delete/search** walk down from the root, going left when the
  target is smaller and right when it's larger, exactly like binary search
  on a sorted list — except the list can bend into any shape, which is both
  the strength (cheap inserts) and the weakness (no shape guarantee) of a
  plain BST.
- **AVL balance factor** of a node = `height(left subtree) − height(right subtree)`.
  An AVL tree keeps every node's balance factor in `{-1, 0, 1}` at all times.
- **Rotations** are O(1) local pointer surgery that re-shape three nodes
  without touching the sorted order of the tree (an in-order traversal
  before and after a rotation is identical) — see the [Fix
  button](#how-the-avl-fix-button-works) section above for the four cases.
- **Deletion in an AVL tree** uses the same in-order-successor technique as
  a plain BST (replace a two-children node's value with its right subtree's
  minimum, then delete that smaller node), followed by rebalancing back up
  the path.

## Learn more

- [AVL tree — Wikipedia](https://en.wikipedia.org/wiki/AVL_tree)
- [Binary search tree — Wikipedia](https://en.wikipedia.org/wiki/Binary_search_tree)
- [VisuAlgo — BST & AVL tree visualizations](https://visualgo.net/en/bst)
- [GeeksforGeeks — AVL Tree](https://www.geeksforgeeks.org/avl-tree-set-1-insertion/)
- Adelson-Velsky, G.; Landis, E. (1962). *"An algorithm for the organization
  of information"*. Proceedings of the USSR Academy of Sciences — the
  original AVL tree paper.

## Documentation

- [`docs/UI_GUIDE.md`](docs/UI_GUIDE.md) — every screen, with real screenshots.
- [`README.ar.md`](README.ar.md) — this document, in Arabic.

## Contributing

Issues and pull requests are welcome. A few good first contributions:

- Persist/export a tree to a file and reload it.
- Add a Red-Black tree tab next to BST and AVL for a three-way comparison.
- Animate rotations as a smooth tween instead of a redraw-per-step.
- Add unit tests for `binarysearchtree` and `avltree` (they have zero GUI
  dependencies, so this is straightforward with any JUnit version).

## License

Released under the [MIT License](LICENSE) — do whatever you'd like with it,
just keep the copyright notice.

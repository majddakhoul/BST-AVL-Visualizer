# UI Guide

[⬅ Main README](../README.md) · [العربية](UI_GUIDE.ar.md)

A walkthrough of the interface with real screenshots, following the same order you'd naturally explore it in: the two tabs, building a tree, watching an AVL tree get unbalanced on purpose, and fixing it by hand. See [`README.md`](../README.md#project-structure) for which class owns which part of the screen.

## The two tabs

The window opens with an empty tree on each of its two tabs — **Binary Search Tree** and **AVL Tree** — sharing the same layout: a controls strip along the top, the tree canvas on the left, and the console on the right.

<img src="assets/ui/bst-tab-empty.png" alt="Binary Search Tree tab, empty, with Insert/Delete/Search/Random fill/Rebuild balanced/Clear controls and a Speed dropdown" width="800" />

<img src="assets/ui/avl-tab-empty.png" alt="AVL Tree tab, empty, with an Auto-balance checkbox, Fix selected node and Balance whole tree buttons, and a selection status line" width="800" />

The AVL tab has everything the BST tab has, plus the **Auto-balance on insert/delete** checkbox, the **Fix selected node → AVL** / **Balance whole tree** buttons, and a **Selected node** status line — all specific to demonstrating rotations by hand.

## Building a tree

Type a number in **Value** and click **Insert**. The console narrates the walk down from the root — every left/right comparison — as a timestamped line per step, and the canvas redraws after each one so you can watch the tree grow node by node instead of just seeing the end result:

<img src="assets/ui/bst-inserts-narrated.png" alt="A Binary Search Tree with 8 nodes, and the console showing every comparison for each insert" width="800" />

The **Speed** dropdown (Slow / Normal / Fast / Instant) controls the pause between each narrated step — slow it down to actually read a tricky sequence, or set it to Instant for a large batch. **Random fill (8)** inserts eight unique random values in one click if you just want a tree to look at quickly, and skips any duplicate it happens to roll.

If you click an action button with the **Value** field empty, the console says so plainly (*"Please type a value first."*) instead of silently doing nothing.

## Search and delete

Clicking **Search** walks down the tree exactly like insert does, narrating each comparison, and — if the value exists — rings the node it lands on in **green** (the "just touched" ring, shared with insert and any other operation that lands on a specific node):

<img src="assets/ui/bst-search-found.png" alt="Node 66 found by search, ringed in green, with the comparison walk logged in the console" width="800" />

**Delete** handles all three textbook cases — a leaf is simply dropped, a node with one child is replaced by that child, and a node with two children has its value replaced by its in-order successor (the minimum of its right subtree) before that successor is removed — and narrates which case applied:

<img src="assets/ui/bst-delete-leaf.png" alt="Node 66 deleted as a leaf, with the console explaining which delete case applied" width="800" />

## Traversals and queries

**In-order**, **Pre-order**, and **Post-order** print the full sequence of values to the console in one line each; **Find min** and **Find max** report the extremes. All five are read-only — they never change the tree or move the canvas selection:

<img src="assets/ui/bst-traversals-minmax.png" alt="Console showing minimum, maximum, and all three traversal orders for the same tree" width="800" />

Re-inserting a value after a delete works exactly like any other insert, walking back down to find the same empty spot (or a different one, if the tree's shape changed in between):

<img src="assets/ui/bst-insert-after-delete.png" alt="Value 67 freshly inserted and ringed green, with height increased to 5" width="800" />

## Rebuild balanced (BST tab)

**Rebuild balanced** is a one-shot fix, not a self-balancing structure: it reads out the tree's current values in sorted (in-order) order and rebuilds a perfectly balanced shape from scratch, picking the middle value at each step. It's the fast way to go from a lopsided tree back to a short, wide one — but it's a full reconstruction, not something the tree does automatically on the next insert:

<img src="assets/ui/bst-rebuild-balanced.png" alt="The same 9 values rebuilt into a balanced shape, height dropped from 5 to 3" width="800" />

Compare the height in this screenshot (3) against the same 9 values before rebuilding (5, in the previous screenshot) — same values, same `valid BST: yes`, very different shape.

## Watching an AVL tree get unbalanced, on purpose

With **Auto-balance on insert/delete** left unchecked (the default), the AVL tab's **Insert** behaves exactly like the plain BST — no rotations happen automatically. Every node's canvas label shows its cached height and balance factor (`h:_ bf:_`), and any node whose balance factor falls outside `[-1, 1]` is outlined in **red** instead of the normal blue:

<img src="assets/ui/avl-manual-unbalanced.png" alt="An AVL tree in manual mode with two nodes ringed red for being unbalanced, height and balance factor labelled under every node" width="800" />

This is the deliberate "before" picture — the point of manual mode is to let you create exactly this kind of lopsided shape so you have something real to fix. **Delete** in manual mode behaves the same way (no automatic rebalancing), and can turn a red-ringed node blue again on its own if removing it happens to fix the imbalance:

<img src="assets/ui/avl-after-delete-node.png" alt="After deleting one node, only the root remains unbalanced (red); a node that was previously unbalanced is now blue" width="800" />

**Random fill (8)** on this tab explicitly warns you in the console that it's filling in manual mode and the tree may end up unbalanced on purpose — scrolling to the top of a fresh console after a random fill shows exactly that:

<img src="assets/ui/avl-random-fill-log.png" alt="Console scrolled to the top, showing the random-fill warning and the first several inserts and their balance-factor effects" width="800" />

## Selecting and fixing one node

Click directly on any node in the AVL canvas to select it — it rings **amber**, and the status line under the controls reports its live balance factor:

<img src="assets/ui/avl-node-selected.png" alt="Node 87 selected with an amber ring; the status line reads 'Selected node: 87 (balance factor: 0)'" width="800" />

With an unbalanced node selected, **Fix selected node → AVL** performs exactly the rotation(s) that one node needs — nothing more. The console narrates which of the four classic cases applied (Left-Left, Right-Right, Left-Right, or Right-Left) and every rotation performed:

<img src="assets/ui/avl-fix-selected-node.png" alt="Console showing 'Fixing node 80', a Left-Right case, two rotations narrated, and 'Node 80 fixed'" width="800" />

Notice the tree's root changes here — a rotation on a node deep in the tree can ripple up and change who's on top. Ancestors' cached heights are refreshed after a fix, but ancestors themselves are **not** automatically rotated, which is exactly what lets you fix one node at a time on a messier tree instead of the whole thing collapsing back into balance in one click.

## Balancing the whole tree

**Balance whole tree** runs the same rebalancing logic bottom-up across every node in one pass, until the entire tree satisfies the AVL invariant — the fast path when you don't want to hunt down and fix each red-ringed node individually:

<img src="assets/ui/avl-balance-whole-tree.png" alt="Every node blue, no red rings remaining, status line reads 'AVL-balanced: yes'" width="800" />

The console narrates the same case-by-case reasoning as a manual fix for every node it actually had to touch, so you can see exactly how many local rotations it took to bring the whole tree back into shape.

## Ring colour reference

| Colour | Meaning |
|---|---|
| Blue outline | Normal node |
| Red outline | AVL tab only — this node's `|balance factor|` exceeds 1 |
| Amber ring | AVL tab only — the node you clicked to select for a manual fix |
| Green ring | The node the most recent operation landed on (a fresh insert, or a value that search/delete found) |

The console itself is a single plain colour throughout — every line, from every kind of operation, prints in the same monospace style with a timestamp; nothing here is colour-coded by which button triggered it.

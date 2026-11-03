KNIGHT PAPER - CORNER SLASHES & ANCHORED SPIN

What changed:
  06_Corner_Attacks/ replaces the old 06_Combo_Attacks folder. Four corner sweeps:
    corner_slash_up_left      (arc sweeps upper-left)
    corner_slash_up_right     (arc sweeps upper-right)
    corner_slash_down_left    (arc sweeps lower-left)
    corner_slash_down_right   (arc sweeps lower-right)
  04_Spin/spin_attack.png was rebuilt so the knight stays in the same place throughout the spin.

How it works:
  All four corner attacks have 3 frames: windup thrust, corner slash, follow-through.
  Spin has 4 frames. The visual sprite pose changes with facing, but its centre is pinned.
  All corner/spin frames are 64x64, with transparency and shared actor anchor (32,40).
  No interpolated/redrawn sprites; original 32x32 frames are translated within 64x64.
  The original movement, block, hurt, and normal attack folders are UNCHANGED: 32x32 per frame.

IMPORTANT - DRAW OFFSET
  If your normal run/block 32x32 frame is drawn at (x,y),
  draw the 64x64 corner attack/spin sprite at (x-16,y-16).
  Keep the PLAYER WORLD POSITION and collision box unchanged.
  E.g., Java Graphics2D:
      int frameIndex = ...;
      int sourceX = frameIndex * 64;
      g.drawImage(sheet, x-16, y-16, x+48, y+48,
                  sourceX, 0, sourceX+64, 64, null);

  The PNG is just artwork. Handle attack collision / hit arcs / timing in code.
  The down-left, up-left, up-right, down-right names describe *where the arc appears*.
  Use the slash-frame index = 1 to time the active damage window if appropriate.

Folder guide:
  01_Run/             4-direction running          (32x32, unchanged)
  02_Block/           4-direction blocking         (32x32, unchanged)
  03_Hurt/            reusable hurt animation     (32x32, unchanged)
  04_Spin/            centred 360-degree spin    (64x64, updated)
  05_Original_Attacks/4-direction poke attacks   (32x32, unchanged)
  06_Corner_Attacks/  4 diagonal sweeps           (64x64, NEW)

Each folder includes horizontal transparent PNG strips, frames/ with separate PNGs,
and previews/ animated GIFs. See alignment_guide.png and preview.png.

Note: Some source attack poses differ in shield visibility; this task does not repaint the original character.
Please follow the original pack creator's licence for game reuse.


UPDATED CORNER/SPIN LOGIC
- Corner attacks now use: cardinal stab -> corner slash -> next cardinal stab.
- corner_slash_down_left: left -> down-left -> down
- corner_slash_down_right: down -> down-right -> right
- corner_slash_up_right: right -> up-right -> up
- corner_slash_up_left: up -> up-left -> left
- Spin attack now has 8 anchored frames: up, up-right, right, down-right, down, down-left, left, up-left.
- Draw 64x64 corner/slash/spin frames at x-16, y-16 relative to a 32x32 character position.


VERSION 3 - CHARACTER POSITION FIX (not just frame/canvas alignment)
The following 64x64 attack poses have been shifted so the knight helmet stays around x=32, y=32.
  up          : dx=+0, dy=+0
  up_left     : dx=+3, dy=+0
  left        : dx=-8, dy=+0
  down_left   : dx=+1, dy=+0
  down        : dx=+0, dy=+12
  down_right  : dx=+0, dy=+0
  right       : dx=+9, dy=+0
  up_right    : dx=-1, dy=+0
IMPORTANT: Original 32x32 animations and their source frames have NOT been changed.
64x64 animations: draw at x-16, y-16 where (x,y) is the top-left of 32x32 idle character.
See preview.png, position_check.png, and manifest.json.

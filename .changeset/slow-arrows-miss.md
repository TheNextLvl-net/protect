---
"plugin": patch
---

Fix projectiles and buckets using the wrong flags

- Attacks and knockback with projectiles are checked for the shooter, so `player_attack_player` applies to arrows and members can shoot in their areas
- Emptying a bucket needs `place` instead of `destroy`

# Pineapple demo resource budget

This is a static Shared Space volumetric showcase: one code-owned pineapple and
one native text label. The model is built once for each view lifetime.

- At most 40 batched mesh entities, 40 mesh resources and 40 unlit materials.
- Fewer than 10,000 triangles, with no texture residency or downloaded assets.
- No physics, particles, dynamic lights, animation, polling or per-frame updates.
- Fit the complete crown and fruit to measured SpatialView bounds on size changes.
- Destroy owned descendants before closing meshes and materials on disposal.

Compilation and emulator screenshots validate integration and visible geometry.
They do not establish real-headset frame rate or power consumption.

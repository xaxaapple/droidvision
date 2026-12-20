# visionOS profile (Apple Vision Pro, N301AP) and Cardboard stereo output

This fork adds a sixth device beside the iPhone, iPad, Mac and Watch: `Device.VISION`
(`RealityDevice14,1`, visionOS 27.2, build 24N120).

## What is in it

* **Firmware, downloaded in the app like the others.** `Device.VISION` lists the IPSW
  (`Apple_Vision_Pro_27.2_24N120_Restore.ipsw`, Content-Length 13021367807) and the two members read
  from it: `DeviceTree.n301ap.im4p` and the OS image `141-17569-165.dmg.aea` (12348030976 bytes,
  stored, read in place over HTTP ranges as the watch's is). `tools/fwprep/install.go` has the same
  table (`visionDevice`) and `identity.go` the panel and hostname. The IPSW URL and the member names
  and sizes come from asoft-ios (`visionos/`, `installer/asoft-setup.json`); the IPSW's size was
  measured at Apple's CDN. The OS image's size is asoft-ios's, and the device tree's ZIP size
  (47079) too: **check both on first run** (the app refuses a member of another size).
* **Cardboard output at the screen's full resolution.** `VisionStereo` puts the activity in sensor
  landscape and `PanelView` gives the panel layer the whole screen instead of a 16:9 box. `display.c`
  draws two SurfaceFlinger layers, the left eye's half and the right's. On a Galaxy S25 (pa1q,
  2340x1080) an eye is 1170x1080.
* **Real stereo in the protocol.** A guest frame with `kDisplayEyeRight` (kernel/display_link.h) is the
  right eye's: it goes to the right layer only, with its own release and fence. Unflagged frames are
  the left eye's. `DisplayLink.stereoIsReal()` says whether a right-eye frame has ever come.

## What is NOT done, and cannot be from here

* **The guest does not yet send two views.** visionOS's compositor renders both eyes into one layered
  texture (Compositor Services' `.layered` layout, one slice per eye). The GPU path
  (`gpu/`, reims-vgpu + metal2vulkan) refuses vertex-amplification modes today
  (`setVertexAmplificationMode: unsupported`), and the Mac/Watch/iPhone bundles never produce an
  eye-flagged frame. Until a reims-vgpu patch splits the layered target's slices into two frames
  (slice 0 unflagged, slice 1 `kDisplayEyeRight`) the right eye shows the left's picture, which is
  **mirrored mono, not stereo**. `VisionStereo.real()` is false in that state.
* **No lens distortion.** SurfaceFlinger layers cannot warp. A Cardboard lens pass needs a GLES step
  that imports each AHardwareBuffer; it is not in this tree.
* **Not run.** Nothing here was built or booted: the build environment had no Android NDK and Go 1.26.
  The guest side (visionOS booting under ikernel at all: IOKit registry, daemons, trust checks) is
  research, as asoft-ios's own notes say.

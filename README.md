# 3D Ray Tracing Engine

**Java · JUnit 5 · Git | Academic pair project, 2025**

A 3D rendering engine built from scratch in Java, without any graphics library. It takes a scene of shapes, materials and lights, and computes the image by tracing rays from the camera through every pixel.

<p align="center">
  <img src="picToGit/MP1.png" width="480" alt="Rendered scene: a vase of flowers on a wooden table">
</p>

## Overview

- **Design:** Built with OOP, design patterns and TDD. A Builder configures the camera, and a Composite lets a group of shapes be treated as a single shape. More than 70 JUnit tests cover the vector math, ray intersections, camera and rendering.
- **Geometry:** Computes ray intersections with spheres, planes, triangles, polygons, tubes and cylinders.
- **Lighting:** Supports ambient, directional, point and spot lights, with diffuse and specular shading based on the Phong model.
- **Shadows, reflections and transparency:** Shadow rays check what blocks each light, including partly transparent objects. Reflected and transparent rays are traced recursively.

<p align="center">
  <img src="picToGit/Reflections.png" width="480" alt="Glossy spheres and pyramids reflected in a mirror-like floor">
</p>

## Improvements

### 1. Depth of Field

Simulates the focus and blur of a real camera lens. Instead of one ray per pixel, the camera casts many rays from random points on a circular aperture toward a shared focal point, and averages their colors. Objects at the focal distance stay sharp, while closer and farther objects blur.

| Without depth of field | With depth of field |
|:---:|:---:|
| <img src="picToGit/3_NO_DOF_Flowers.png" width="400" alt="All three flowers are sharp"> | <img src="picToGit/3_DOF_Flowers.png" width="400" alt="Only the middle flower is sharp"> |

*Only the middle flower is in focus on the right.*

### 2. Anti-Aliasing

Smooths jagged edges with adaptive super-sampling. Each pixel is sampled at several points. If the colors are similar, their average is used. If they differ, as they do along an edge, the pixel is split into four parts and sampled again recursively. The extra work goes mainly where it is visible.

| Without anti-aliasing | With anti-aliasing |
|:---:|:---:|
| <img src="picToGit/AA_off_zoom.png" width="400" alt="Zoomed-in petals with jagged edges"> | <img src="picToGit/AA_on_zoom.png" width="400" alt="Zoomed-in petals with smooth edges"> |

*Zoomed in on the petals of the scene below.*

### 3. Multithreading

Renders the image in parallel. Each pixel is independent of the others, so every row becomes a task for a fixed-size thread pool (`ExecutorService`). The output is identical to the single-threaded image, only faster.

<p align="center">
  <img src="picToGit/MP2_Flowers.png" width="480" alt="The flower vase scene used for the timing">
</p>

| Scene above, 800x800 | Single thread | Multithreaded | Speedup |
|---|:---:|:---:|:---:|
| Without anti-aliasing | ~19 s | ~5.6 s | ~3.4x |
| With anti-aliasing | ~256 s | ~35 s | **~7x** |

*Measured on a machine with 12 logical cores.*

## Project Structure

| Path | Contents |
|---|---|
| `src/primitives` | Points, vectors, rays, colors and materials |
| `src/geometries` | Shapes and ray intersections |
| `src/lighting` | Light sources |
| `src/scene` | Scene definition |
| `src/renderer` | Camera, ray tracer and image output |
| `unittests` | Unit tests and rendered scenes |

## Running

1. Open the project in IntelliJ IDEA with JDK 21 or later. JUnit is included in `lib`.
2. Create an `images` folder in the project root. Rendered images are saved there.
3. Run any test under `unittests`. For example, `renderer/MP2/MP2_V_ASS_V_MT` renders the flower scene with anti-aliasing and multithreading.

## Authors

Rut Kalimi and Efrat Treistman

Some base utility classes were provided by the course.

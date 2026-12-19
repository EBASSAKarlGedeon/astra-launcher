# Astra 1.0 on Droidlogic r34ay

Installed local.astra/.Home via ADB on Android 9. The stock Cultraview launcher remained the default. Verified Astra foreground, D-pad rendering and 1280 × 720 screenshot. The app uses Android views, a local WebP wallpaper and no requested permissions. Spotify and VLC were absent so EShare and Browser take their places. Individual app launches, input switching, language and Apps grid have not been validated on hardware.

## Navigation and memory

[compare.py](compare.py) sends three Right/Left pairs per run with 500 ms sleeps after each input command. It checks window focus at both ends and subtracts Android gfxinfo counters. Inputs themselves took variable time under system pressure. Figures below are janky frames / rendered frames.

| Launcher | Run 1 | Run 2 | Run 3 | PSS | Swap PSS |
|---|---|---|---|---:|---:|
| Cultraview | 222/247 | 177/180 | timeout | 35,711 KiB | 25,610 KiB |
| Astra | 5/8 | 8/8 | 8/8 | 10,020 KiB | 3,524 KiB |

The first two completed runs per launcher give 399/427 (93.4%) and 13/16 (81.3%). Across all three Astra runs 21/24 frames were janky (87.5%). The failed stock run exceeded the original 100 s input timeout. The timeout was increased to 240 s before Astra. Stock memory was sampled separately after the failed trial. Astra was sampled after trial three. These are process snapshots, not peak or system-wide savings. Stock remained installed and active.

Astra's measured PSS was 71.9% lower. The low frame count fits static tiles with no animated transitions. Frame counts are not remote response times. Workloads were sequential under heavy background load. No reliable speedup established. Astra activity launch took 8.55 s in one loaded run. Stock was already warm, so startup is not comparable.

## Reproduce

Run build.ps1 from this folder with platform 35, build tools 35.0.0 and JDK 21. Preserve out/debug.jks for updates. The APK uses a development key. Run python compare.py SERIAL with the authorized TV idle. The script moves focus on both launchers and ends in Astra. No default change is required.

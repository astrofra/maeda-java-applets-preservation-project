# Decisions and shared choices

Recorded on **1 October 2026**. Entries distinguish explicit user direction, user proposals adopted during the work, skill requirements and assistant implementation choices. Adoption of a proposal does not imply that the user reviewed every implementation detail.

## Scope and preservation

| Choice | Origin | Reason and consequence |
| --- | --- | --- |
| Start from the supplied do re mi-chi URL and use the dedicated Maeda skill | User request | Identify and recover the actual game before adapting it. |
| Preserve original bytes and provenance; keep decompilations and adaptations separate | Existing preservation skill, followed by the assistant | Allows later reinspection and prevents reconstructed Java or audio from being mistaken for original material. |
| Produce a Java desktop reference first | Assistant implementation choice within the initial restoration request | Modernize the existing behavior using the same runtime family before considering a new language. |
| Stop once the Java version is functional and review the result | Explicit later user instruction | No native/web port, bundled JVM or extra packaging in this milestone. |

## Audio investigation and reconstruction

| Choice | Origin | Reason and consequence |
| --- | --- | --- |
| Include an audio API | User confirmation | Audio is part of the game behavior, not optional restoration scope. |
| Use Java Sound (`javax.sound.sampled`) | Assistant implementation choice | Replaces Applet audio with local, retriggerable voices and an explicit shutdown lifecycle. |
| Test whether 404 resources are actually used at runtime | User proposal, adopted | The possibility of dead references was treated as a testable hypothesis. |
| Exercise a full active gameplay cycle in a deterministic replay | Assistant refinement | Idle waiting would miss path, victory and failure events; controlled input makes results reproducible. |
| Execute the same replay against original bytecode and the adaptation | Assistant validation choice | Provides an independent reference for behavior without choosing a decompiler solely on appearance. |
| Reject the unused-sound hypothesis for the exercised scenarios | Evidence-driven finding | All 33 names were requested, including 422 requests involving missing originals. |
| Pitch-shift recovered samples to fill confirmed gaps, preferring frequency multiples | User proposal, adopted | Existing octave counterparts provide grounded source material for seven missing sounds. |
| Use one-semitone transpositions for three remaining chords | Assistant implementation choice | No recovered octave counterparts were available for those targets; their entire chord is shifted together. |
| Preserve duration and control overshoot before PCM conversion | Assistant implementation refinement after failed checks | Avoids the observed split spectral peak and clipping; per-file gain and filter settings are recorded. |
| Keep reconstructed WAV files separate, label them, and provide original-only mode | Assistant preservation choice | Makes the approximation visible and lets the user assess the role of substituted audio. |

### Adopted pitch mappings

Names below omit the original `.au` or derived `.wav` extension. Ratios describe target frequency divided by source frequency. Pitch names and chord relationships are inferred; the missing historical recordings have not been found.

| Missing target | Recovered source | Semitones | Frequency ratio |
| --- | --- | ---: | ---: |
| `3a` | `3b` | -12 | 0.5 |
| `6a` | `6b` | -12 | 0.5 |
| `9a` | `9b` | -12 | 0.5 |
| `11a` | `11b` | -12 | 0.5 |
| `2b` | `2a` | +12 | 2 |
| `5b` | `5a` | +12 | 2 |
| `x1` | `x13` | -12 | 0.5 |
| `x4` | `x3` | +1 | 2^(1/12) |
| `x7` | `x6` | +1 | 2^(1/12) |
| `x12` | `x11` | +1 | 2^(1/12) |

The [reconstruction manifest](../reconstruction/manifest.json) is the authoritative recipe record, including source and result hashes. The [spectral report](../evidence/audio-spectrum.json) supports the frequency checks. Neither establishes historical timbral equivalence; that remains an open listening and preservation question.

## Desktop behavior and verification boundaries

| Choice | Origin | Reason and consequence |
| --- | --- | --- |
| Preserve logical dimensions, geometry, drawing tables and arithmetic | Preservation skill and implementation choice | Limits visual and game-rule changes; optional scaling affects presentation and coordinate mapping. |
| Replace the legacy thread with EDT ticks and buffered painting | Assistant implementation choice | Removes `Thread.stop` and drawing through the component's direct graphics context; repainting alone does not advance the game. |
| Separate elapsed gameplay time from the displayed civil clock | Assistant implementation choice | Uses monotonic durations while preserving a local clock display. |
| Release the held mouse button on focus loss | Assistant implementation choice | Prevents a stuck drag; this does not pause the game clock. |
| Fix the original first-GO timeout | Assistant decision supported by a bytecode reproducer | A modern epoch caused an immediate lost life. The adaptation initializes the play timer on GO. |
| Use a low controlled initial time in the original comparison host | Assistant test constraint | Allows the unchanged historical code to pass that defect; the workaround is documented and separately regression-tested. |
| Preserve the effective ticket value of zero | Assistant decision based on original execution order | The applet never propagates its parsed HTML ticket into the already-created panel. |
| Limit validation claims to actual checks | Preservation skill | Newly rendered bytecode references are not historical screenshots; automated audio submission is not a human listening review; macOS testing does not validate Windows or Linux. |

## Documentation and version control

The user requested an English Markdown account in `documentation/`, continuous documentation in the reusable skill, and local command-line commits at key steps whenever a repository exists. No push was requested or performed.

The skill update therefore requires the following workflow:

1. Detect the existing repository and inspect both working-tree and staged changes.
2. Record significant progress, observations, hypotheses, decisions, user input, validation and unresolved questions as they happen.
3. At a completed, verified milestone, include the relevant documentation and explicitly selected project files in a local commit.
4. Use the user's existing Git identity and command-line environment, without replacing authorship or changing identity configuration.
5. Preserve unrelated changes, inspect the staged diff, and verify the resulting commit and repository state.
6. Keep the commit local unless the user explicitly gives a separate push instruction.

The first application of this rule to this project is a retrospective checkpoint of the already validated Java work and its documentation. It does not imply that commits existed at the earlier discovery, decompilation or audio-reconstruction stages. The installed skill itself is not in a Git repository, so no repository was initialized around it.

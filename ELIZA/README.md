# The original ELIZA source

Joseph Weizenbaum's ELIZA, written in MAD-SLIP for MIT's CTSS time-sharing system
around 1965. It was found as printouts in his papers at MIT. This directory holds
transcriptions of those printouts. The Flutter app loads the script,
`src/ELIZA/tape.100`. The rest is reference material: nothing in the app builds from it.

| Path | What it is |
|---|---|
| `src/ELIZA/*.mad` | The six ELIZA functions; `eliza.mad` is the main program |
| `src/ELIZA/tape.100` | The DOCTOR script from the same printout |
| `src/SLIP/` | SLIP, the list-processing library that ELIZA calls, in MAD and FAP (assembler) |
| `transcription/ELIZA.txt` | The ELIZA printout as one file, without the 2024 changes below |
| `transcription/SLIP.mad` | The SLIP printout as one file |
| `licenses/` | The licenses, in full |

## What is not Weizenbaum's

The files in `src/` are the versions that Rupert Lane's project made to run on an
emulated CTSS. They differ from the printouts:

- `src/ELIZA/eliza.mad` has two short additions, each marked `CHANGE MADE DEC 2024`.
- `src/SLIP/SLIP-reconstructed/` replaces three functions missing from the printout.
- `src/SLIP/SLIP-tests/` and every `.runcom` file are new.
- Typing errors in the transcription were corrected.

Lane's [reconstruction notes](https://github.com/rupertl/eliza-ctss/blob/main/RECONSTRUCTION-CARD.md)
give the details, and what the other `SLIP-*` directories mean.

## Where it came from

- `src/`: [rupertl/eliza-ctss](https://github.com/rupertl/eliza-ctss), directory
  `eliza/src`, commit `3af426b7da48224a55af682d0de1562c1af666ea`.
- `transcription/`: [jeffshrager/elizagen.org](https://github.com/jeffshrager/elizagen.org),
  directory `1965_Weizenbaum_MAD-SLIP`, commit `077a08117e24780bfba087f1986892800198effd`.
- Scans of the printouts, not copied here because of their size: ELIZA at
  [MIT](https://dome.mit.edu/handle/1721.3/201699) and in
  [elizagen.org](https://github.com/jeffshrager/elizagen.org/blob/master/1965_Weizenbaum_MAD-SLIP/ORIGINAL_ELIZA_IN_MAD_SLIP_CC0_For_Resease.pdf);
  SLIP at [MIT](https://dome.mit.edu/handle/1721.3/201707).

Left out: `tape.200`, the DOCTOR script from the January 1966 *Communications of the
ACM* article. It comes from the article, not from the printouts.

## License

- **ELIZA:** Weizenbaum's estate gave permission to release the code under
  [CC0 1.0](licenses/CC0-1.0.txt), as
  [elizagen.org](https://sites.google.com/view/elizagen-org/original-eliza) records.
- **SLIP:** eliza-ctss describes it as covered by the same CC0 release. MIT's copy of
  the printout carries an [MIT license, "Copyright 1965 MIT"](licenses/MIT-1965.txt),
  so that notice is kept here.
- **The 2024 additions:** CC0, as eliza-ctss states.

The `LICENSE` file at the top of this repository covers the app, not this directory.

## Credits

Joseph Weizenbaum wrote ELIZA and SLIP. Jeff Shrager and the MIT archivists found the
printouts. Anthony Hay transcribed ELIZA and Arthur Schwarz transcribed SLIP. Rupert
Lane, with Hay and Schwarz, restored them to running order.

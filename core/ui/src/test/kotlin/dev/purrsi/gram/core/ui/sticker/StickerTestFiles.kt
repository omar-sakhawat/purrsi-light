package dev.purrsi.gram.core.ui.sticker

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.DownloadPriority
import dev.purrsi.gram.core.domain.model.FileState
import dev.purrsi.gram.core.domain.model.FileUpload
import dev.purrsi.gram.core.domain.repository.FileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import java.io.File
import java.util.zip.GZIPOutputStream

/**
 * A generated TGS file: Purrsi's minimal test animation, gzipped as Telegram sends animated stickers. The JSON stays
 * in source so no standalone test-media resource is needed.
 */
internal fun pulseTgs(directory: File): File =
    File(directory, "pulse.tgs").apply {
        GZIPOutputStream(outputStream()).use { it.write(PULSE_JSON.toByteArray()) }
    }

private const val PULSE_JSON =
    """
{
  "v": "5.7.0",
  "fr": 60,
  "ip": 0,
  "op": 60,
  "w": 512,
  "h": 512,
  "nm": "pulse",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "dot",
      "sr": 1,
      "ks": {
        "o": {
          "a": 0,
          "k": 100
        },
        "r": {
          "a": 0,
          "k": 0
        },
        "p": {
          "a": 0,
          "k": [
            256,
            256,
            0
          ]
        },
        "a": {
          "a": 0,
          "k": [
            0,
            0,
            0
          ]
        },
        "s": {
          "a": 0,
          "k": [
            100,
            100,
            100
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "nm": "dot",
          "it": [
            {
              "ty": "el",
              "nm": "circle",
              "d": 1,
              "p": {
                "a": 0,
                "k": [
                  0,
                  0
                ]
              },
              "s": {
                "a": 0,
                "k": [
                  160,
                  160
                ]
              }
            },
            {
              "ty": "fl",
              "nm": "fill",
              "c": {
                "a": 0,
                "k": [
                  0.95,
                  0.75,
                  0.2,
                  1
                ]
              },
              "o": {
                "a": 0,
                "k": 100
              },
              "r": 1
            },
            {
              "ty": "tr",
              "p": {
                "a": 0,
                "k": [
                  0,
                  0
                ]
              },
              "a": {
                "a": 0,
                "k": [
                  0,
                  0
                ]
              },
              "s": {
                "a": 0,
                "k": [
                  100,
                  100
                ]
              },
              "r": {
                "a": 0,
                "k": 0
              },
              "o": {
                "a": 0,
                "k": 100
              }
            }
          ]
        }
      ],
      "ip": 0,
      "op": 60,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 2,
      "ty": 4,
      "nm": "ring",
      "sr": 1,
      "ks": {
        "o": {
          "a": 0,
          "k": 100
        },
        "r": {
          "a": 0,
          "k": 0
        },
        "p": {
          "a": 0,
          "k": [
            256,
            256,
            0
          ]
        },
        "a": {
          "a": 0,
          "k": [
            0,
            0,
            0
          ]
        },
        "s": {
          "a": 1,
          "k": [
            {
              "t": 0,
              "s": [
                60,
                60,
                100
              ],
              "i": {
                "x": [
                  0.4
                ],
                "y": [
                  1
                ]
              },
              "o": {
                "x": [
                  0.6
                ],
                "y": [
                  0
                ]
              }
            },
            {
              "t": 60,
              "s": [
                120,
                120,
                100
              ]
            }
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "nm": "ring",
          "it": [
            {
              "ty": "el",
              "nm": "circle",
              "d": 1,
              "p": {
                "a": 0,
                "k": [
                  0,
                  0
                ]
              },
              "s": {
                "a": 0,
                "k": [
                  360,
                  360
                ]
              }
            },
            {
              "ty": "st",
              "nm": "stroke",
              "c": {
                "a": 0,
                "k": [
                  0.13,
                  0.34,
                  0.77,
                  1
                ]
              },
              "o": {
                "a": 0,
                "k": 100
              },
              "w": {
                "a": 0,
                "k": 40
              },
              "lc": 2,
              "lj": 2
            },
            {
              "ty": "tr",
              "p": {
                "a": 0,
                "k": [
                  0,
                  0
                ]
              },
              "a": {
                "a": 0,
                "k": [
                  0,
                  0
                ]
              },
              "s": {
                "a": 0,
                "k": [
                  100,
                  100
                ]
              },
              "r": {
                "a": 0,
                "k": 0
              },
              "o": {
                "a": 0,
                "k": 100
              }
            }
          ]
        }
      ],
      "ip": 0,
      "op": 60,
      "st": 0,
      "bm": 0
    }
  ]
}
    """.trimIndent()

/** Files whose state the test sets ([state]), one for every id; records downloads. */
internal class FakeStickerFiles : FileRepository {
    val state = MutableStateFlow<FileState?>(null)
    val downloads = mutableListOf<Pair<Int, DownloadPriority>>()
    var downloadResult: Outcome<Unit> = Outcome.Success(Unit)

    override fun observe(fileId: Int): Flow<FileState> = state.filterNotNull()

    override fun observeUpload(fileId: Int): Flow<FileUpload> = emptyFlow()

    override suspend fun download(
        fileId: Int,
        priority: DownloadPriority,
    ): Outcome<Unit> {
        downloads += fileId to priority
        return downloadResult
    }

    override suspend fun cancelDownload(fileId: Int): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun cancelShownDownload(fileId: Int): Outcome<Unit> = Outcome.Success(Unit)
}

# CNN Lab

An interactive Java Swing app that shows how a convolutional neural network (CNN) works, step by step:
input, sliding filter, feature map, ReLU, pooling, and a small trainable classifier.

## Run

```
javac -d out src/cnn/*.java
java -cp out cnn.Main        # the app
java -cp out cnn.SelfTest    # the tests
```

Needs JDK 11 or newer. In VS Code: install "Extension Pack for Java", open this folder, press Run on `Main.java`.

## Features

- Slide a 3x3 filter over the image and see the exact multiply-and-sum at every position
- 9 filters (edges, blur, sharpen, emboss, ...) plus an editable custom filter
- Stride 1 or 2, padding 0 or 1, max/average pooling, with a live output-size formula
- Draw on the input grid, or load any picture (converted to 12x12 black and white)
- Train a softmax classifier on 3 shapes and watch the loss curve and prediction bars

The classifier is a toy: it only knows Cat, Box, and Cross, so drawings that look like none of them still get a confident guess.

## Structure

| File | Role |
|---|---|
| `CnnModel` | The math (convolution, ReLU, pooling). No GUI code. |
| `Kernel`, `Kernels` | Named filters |
| `Images`, `ImageLoader` | Built-in images, and picture to 12x12 conversion |
| `Classifier`, `Dataset` | Softmax layer, training data with shifts and noise |
| `GridView`, `CellPainter`, `LossChart`, `OutputView` | Drawing components |
| `CnnFrame`, `Main` | Window and entry point |
| `SelfTest` | Tests (no libraries needed) |

## Git branches used to build this

| Branch | What it added |
|---|---|
| `feature/more-filters` | 5 new filters and the custom filter editor |
| `feature/stride-padding-pooling` | Stride, padding, average and 3x3 pooling |
| `feature/draw-and-load` | Drawing, clear/invert, image loading |
| `feature/train-classifier` | Classifier, loss chart, output bars |
| `feature/tests-and-docs` | Tests, README, CI |

Each branch was merged into `main` with `--no-ff`, so `git log --graph` shows the history.

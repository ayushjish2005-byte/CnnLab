# CNN Lab

An interactive Java Swing app that shows how a convolutional neural network (CNN) processes an image:
input, filter sliding, feature map, ReLU, and max pooling.

## Run

```
javac -d out src/cnn/*.java
java -cp out cnn.Main
```

Needs JDK 11 or newer. In VS Code, install "Extension Pack for Java", open this folder, and press Run on `Main.java`.

## Structure

| File | Role |
|---|---|
| `CnnModel` | The math (convolution, ReLU, pooling). No GUI code. |
| `Kernel`, `Kernels` | Named filters |
| `Images` | Built-in 12x12 images |
| `GridView`, `CellPainter` | Reusable grid drawing |
| `CnnFrame` | Main window and controls |

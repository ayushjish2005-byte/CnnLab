# 🧠 CNN Lab

An interactive, real-time **Convolutional Neural Network (CNN) Visualizer and Toy Classifier** built in pure Java (Swing). 

CNN Lab demystifies how convolutional neural networks process images by letting you watch a sliding kernel scan across a $12 \times 12$ pixel grid, compute dot products step-by-step, apply ReLU activation and pooling, and train a live neural classifier—all without external ML dependencies.

---

## ✨ Features

* **Step-by-Step Convolution Animation:** Watch the red receptive field ($3 \times 3$ window) slide across the input grid with **Play**, **Pause**, **Show all**, or manual slider scrubbing (**Filter position**).
* **Real-Time Math Breakdown:** Displays the exact current receptive field (**Window**), the active filter matrix (**Filter K**), the element-wise multiplication sum (**Sum of the products at this position**), and dynamic output dimension calculations:
  $$\text{Output size} = \left\lfloor \frac{12 + 2P - 3}{S} \right\rfloor + 1$$
* **Built-in & Custom Kernels:** Switch between preset filters (such as *Vertical edges*) or click **Edit custom filter** to enter your own $3 \times 3$ floating-point weights.
* **Hyperparameter Controls:** Adjust **Stride**, **Padding**, and **Pooling** (e.g., *Max 2x2*) on the fly to immediately see how spatial dimensions change.
* **Interactive Canvas & Image Loading:** 
  * Choose from built-in sample shapes (**Cat**, **Box**, **Cross**).
  * Toggle **Draw on input** to click or drag directly on the $12 \times 12$ grid to draw your own patterns, or use **Clear** and **Invert**.
  * Click **Load image...** to import external images into the grid.
* **Live Toy Classifier & Loss Chart:** Click **Train classifier** to train a lightweight neural model over 200 epochs on the 3 shape classes, complete with a real-time **Training loss** curve, confidence probability bars, and test accuracy reporting.
* **Self-Test Suite & CI:** Includes a built-in verification suite (`cnn.SelfTest`) and GitHub Actions workflow (`.github/workflows/ci.yml`).

---

## 📸 Demo & Screenshots

> **Note:** Save screenshots from your demo run into a `docs/` folder in your repository to render them here on GitHub:

<img width="1710" height="1075" alt="Screenshot 2026-11-29 at 2 32 18 PM" src="https://github.com/user-attachments/assets/c13e168c-3953-4ff0-82f6-5bf8c493a2a2" />

---

<img width="1117" height="549" alt="Screenshot 2026-11-29 at 2 34 42 PM" src="https://github.com/user-attachments/assets/6904237c-7a92-40d6-8406-6ce3966ae3da" />


### Workspace Overview
1. **Input ($12 \times 12$):** Interactive binary/grayscale pixel grid with a highlighted $3 \times 3$ sliding window.
2. **Window & Filter $K$:** Side-by-side comparison of the active $3 \times 3$ input patch and the selected $3 \times 3$ kernel weights.
3. **Feature Map:** Color-coded activation map (blue for negative activations, red for positive activations) showing convolution outputs before activation.
4. **ReLU + Pooling:** The resulting pooled feature map after applying Rectified Linear Unit ($\max(0, x)$) and spatial pooling (e.g., *Max 2x2* producing a $5 \times 5$ output).
5. **Training Loss & Output Panel:** Live loss progression graph and confidence bars for **Cat**, **Box**, and **Cross**.

---

## 🚀 Getting Started

### Prerequisites
* **Java Development Kit (JDK) 17** or higher (uses standard Java Swing/AWT; zero third-party libraries required).

### Compile & Run
Clone the repository, compile the source files into an `out` directory, and launch the GUI:

```bash
git clone https://github.com/ayushjish2005-byte/CnnLab.git
cd CnnLab

# Compile all Java source files
javac -d out src/cnn/*.java

# Run the interactive GUI application
java -cp out cnn.Main
```

### Run Automated Self-Tests
To verify the math, convolution operations, pooling, and classifier logic via the command line:

```bash
java -cp out cnn.SelfTest
```

---

## 🗂️ Project Structure

```text
CnnLab/
├── .github/
│   └── workflows/
│       └── ci.yml              # GitHub Actions CI build & test pipeline
├── src/
│   └── cnn/
│       ├── Main.java           # Application entry point
│       ├── CnnFrame.java       # Main Swing UI, controls, animation timer & layout
│       ├── CnnModel.java       # Core convolution, padding, stride, ReLU & pooling math
│       ├── Classifier.java     # Trainable neural classifier for shape recognition
│       ├── Dataset.java        # Built-in dataset generator (Cat, Box, Cross)
│       ├── Kernel.java         # Data structure for 3x3 convolution filters
│       ├── Kernels.java        # Preset edge/feature detection kernels & custom storage
│       ├── Images.java         # Built-in 12x12 pixel art samples
│       ├── ImageLoader.java    # Utility for loading & resizing external images
│       ├── GridView.java       # Interactive 12x12 pixel drawing & receptive field component
│       ├── OutputView.java     # Feature map & pooled output matrix renderer
│       ├── CellPainter.java    # Color-mapping helper for positive/negative activations
│       ├── LossChart.java      # Real-time training loss line chart component
│       ├── Theme.java          # UI color palette, fonts, and styling constants
│       └── SelfTest.java       # Unit & sanity tests for CNN operations
└── README.md
```

---

## 🛠️ How to Use

1. **Explore Convolutions:** Select an image (**Cat**, **Box**, or **Cross**) and a filter (**Vertical edges**), then press **Play** to watch the kernel scan across the input.
2. **Test Custom Filters:** Click **Edit custom filter**, enter values (e.g., `-1`, `0`, `1` for edge detection or `0.11` for blur), and observe how the **Feature map** updates.
3. **Experiment with Dimensions:** Change **Stride** to `2` or **Padding** to `1` and check the bottom status bar to see the updated output formula and grid dimensions.
4. **Train & Test on Custom Drawings:** Click **Train classifier**, wait ~2 seconds for the 200 epochs to finish (`Test accuracy: 100%`), then draw your own shape on the **Input** grid to see live predictions!

# 🌳 AVL Tree Visualizer v2.0

> An interactive, Full-Stack web application to visualize the self-balancing algorithms of an AVL Tree in real-time.

<img width="1870" height="853" alt="image" src="https://github.com/user-attachments/assets/fbe7303a-3a1d-453a-a775-73c2b3b69f17" />


## 🚀 Overview

This project demonstrates the internal mechanics of an **AVL Tree**, a self-balancing Binary Search Tree (BST). Unlike standard visualizers, this tool slows down the process to show **exactly how the tree balances itself** using rotations.

Built with a **Spring Boot** backend for rigorous algorithmic logic and a **React** frontend for a high-performance, animated user interface.

## ✨ Key Features

* **⚡ Two-Step "Unbalanced-to-Balanced" Animation:**
    * The visualizer captures the tree state *immediately* after insertion (Unbalanced) and then animates the rotation to the final state (Balanced).
    * Nodes causing imbalances are highlighted in **Red** with a pulsing warning effect before they move.

* **🎛️ Smart Speed Control:**
    * Features a **Speed Slider (1x - 100x)** that mathematically adjusts the animation delay.
    * Dragging the slider right increases speed for smoother, faster transitions.

* **🎨 Cyberpunk Dashboard UI:**
    * Complete visual overhaul featuring a **Dark Mode** aesthetic.
    * Grid-based viewport, Neon Glassmorphism buttons, and `JetBrains Mono` typography for a professional developer experience.

* **🔍 Search Visualization:**
    * Animates the traversal path (Yellow -> Green) to demonstrate O(log n) search efficiency.

## 🛠️ Tech Stack

### **Frontend**
* **React.js**: Component-based UI architecture.
* **React D3 Tree**: For rendering complex SVG tree structures.
* **Axios**: For asynchronous API communication.
* **CSS3**: Custom Glassmorphism styling and animations.

### **Backend**
* **Java (JDK 21)**: Core logic implementation.
* **Spring Boot**: REST API creation.
* **Spring Web**: Handling HTTP requests.

## ⚙️ Installation & Run Guide

### 1. Clone the Repository
```bash
git clone [https://github.com/Nagam-Dheeraj-Reddy/AVL_TREE_PROJECT.git](https://github.com/Nagam-Dheeraj-Reddy/AVL_TREE_PROJECT.git)
cd AVL_TREE_PROJECT

2. Run the Backend (Spring Boot)
Navigate to the backend folder and run the application:

Bash

cd backend
./mvnw spring-boot:run
The server will start at http://localhost:8080

3. Run the Frontend (React)
Open a new terminal, navigate to the frontend folder, install dependencies, and start:

Bash

cd frontend
npm install
npm start
The application will open at http://localhost:3000

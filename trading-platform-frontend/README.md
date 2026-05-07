# Mini Trading Platform - Full Stack Prototype

A real-time trading dashboard built with **Spring Boot** and **React**. This project simulates live market data via WebSockets and allows users to execute Buy/Sell orders with persistent storage in MySQL.

## 🚀 Features

*   **Real-time Market Watch:** Live price updates for EURUSD, GBPUSD, and BTCUSD.
*   **Price Movement Highlighting:** Visual Green/Red flashing indicators when prices fluctuate.
*   **Order Execution:** Instant Buy/Sell functionality with automated "Filled" status.
*   **Trade History:** Persistent storage of all transactions in a MySQL database.
*   **Live Connection Status:** Real-time monitoring of backend health (Live/Disconnected).
*   **High/Low Tracking:** Dynamic tracking of daily high and low prices for each symbol.
*   **Responsive Design:** Fully optimized for both Desktop and Mobile views.

## 🛠️ Tech Stack

*   **Frontend:** React.js, Vite, Tailwind CSS, Axios.
*   **Backend:** Java 17+, Spring Boot 3.x, Spring Data JPA, WebSockets.
*   **Database:** MySQL 8.0.
*   **Tools:** Maven, STS (Spring Tool Suite) / VS Code.

## ⚙️ Setup Instructions

### 1. Database Setup
*   Create a database named `trading_db` in MySQL.
*   Update `src/main/resources/application.properties` with your MySQL username and password.

### 2. Backend (Spring Boot)
*   Open the project in STS/IntelliJ.
*   Ensure `@EnableScheduling` is present in the main class.
*   Run the application as a **Spring Boot App**.
*   The server will start on `http://localhost:8080`.

### 3. Frontend (React)
*   Navigate to the frontend folder: `cd trading-platform-frontend`.
*   Install dependencies: `npm install`.
*   Start the development server: `npm run dev`.
*   Access the dashboard at `http://localhost:5173`.

## 📝 Assumptions & Notes
*   **Authentication:** The auth endpoint returned 401 Unauthorized even after using the provided credentials A fallback simulation mode is included only for demo/testing so the UI and trade workflow can be reviewed.
*   **Data Simulation:** While the platform is ready for live feeds, high-frequency price movements are currently simulated/handled within the backend to demonstrate UI performance, High/Low tracking, and real-time state management.
*   **Connection Resilience:** The backend includes an automated reconnection service that checks the WebSocket health every 5 seconds and attempts to re-establish the link if dropped.
---
Developed by **Ankush Kumar**
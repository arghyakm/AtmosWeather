# Atmos Weather ☁️

An API-driven desktop application engineered to provide real-time weather forecasting with dynamic state management. 

This project was built to demonstrate end-to-end software development, from raw data parsing to compiling a standalone, production-ready graphical interface.

## ⚙️ Core Architecture & Features
* **Real-Time Data Integration:** Securely fetches, parses, and structures live meteorological data from external APIs.
* **Dynamic UI State Management:** The application interface automatically shifts color palettes and environmental themes based on current weather conditions and timezone offsets.
* **Asynchronous Asset Loading:** Implemented custom logic to smoothly load forecast icons and graphics without interrupting the main application thread.
* **Responsive Contrast Handling:** Engineered a custom color-contrast system to ensure text readability across shifting background states (e.g., slate-blue overlays for overcast conditions).

## 🚀 How to Run
1. Navigate to the **[Releases](../../releases)** section on the right side of this repository.
2. Download the latest `AtmosWeather.jar` executable file.
3. Double-click the file to launch the application.
4. Enter any global city to retrieve current conditions and a 4-day forecast.

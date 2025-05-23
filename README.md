![Horizontal brand image](repoassets/header_image.jpg)

# Table of contents
- [What is MisterMister?]()
- [Getting Started]()
- [Technical System Description]()
- [System Architecture]()
- [Hardware Information]()
- [Software Information]()
- [Project Members]()
- [Demo Video]()

# What is MisterMister?
MisterMister is a humidifying system designed to make caring for and monitoring your plants easier. Placing the microcontroller and its sensors in your greenhouse will enable you to control the humidity from an intuitive GUI. What's more, you will gain a deeper understanding of how the climate in your greenhouse behaves by viewing graphs that plot the temperature and humidity over a period of time.

# Getting Started
<details><summary>Installation prerequisites</summary>

Hardware:
- A computer with a USB port.
- A Wio Terminal equipped with the sensors.

Software:
- [Git](https://git-scm.com/downloads)
- [Arduino IDE](https://support.arduino.cc/hc/en-us/articles/360019833020-Download-and-install-Arduino-IDE)
- [Node JS](https://nodejs.org/en/download)
- [Gradle](https://gradle.org/install/)

</details>

<details><summary>Installation guide</summary>

1. Go to [this repository](https://git.chalmers.se/courses/dit113/2025/group-1/sysdevproject/-/tree/master).

2. [Clone the repository](https://www.w3schools.com/git/git_clone.asp?remote=gitlab) to your machine using SSH or HTTP.

3. Change the values of SSID and WIFI_PASSWORD inside the file wio-terminal/mistermister/wifimqtt.cpp to match your Wi-Fi. Don't forget the quotation marks.
![alt text](repoassets/wifi_example.png)

4. [Compile and upload the sketch](https://support.arduino.cc/hc/en-us/articles/4733418441116-Upload-a-sketch-in-Arduino-IDE) to the wio-terminal.

5. <details><summary>Run the web application.</summary> 

    Open your terminal, then from the root folder of this project, write the following commands:
    ```
    cd frontend/web-app
    npm install mqtt
    npm install
    npm run preview
    ```

    </details>

6. <details><summary>Run the backend.</summary>

    Open another terminal, then from the root folder of this project, write the following commands:
    ```
    cd backend
    gradle run
    ```

    </details>

**Note**: Do not close the terminals until you are done using the app.

7. Restart the wio-terminal and wait for Wi-Fi and MQTT to connect.
8. All components of the system should now be running.

</details>

# Technical System Description
The system consists of three main components: the Wio terminal, the backend, and the web application. 

## Wio Terminal
The Wio terminal is connected to a climate sensor that measures humidity and temperature. The measurements are broadcast via an MQTT broker to the backend. It is also connected to a water atomizer actuator that heats up with ultrasound to produce mist from water. The climate sensor in combination with the water atomizer enables autonomous regulating of air humidity.

## Backend
The backend is a Gradle application (Java) responsible for persistent data storage and responding to requests. The data it receives from the Wio terminal is stored in a JSON document and sent to the web application using web sockets for live display. The backend is also responsible for responding to requests from the web app when it wants to show graphs. 

## Web Application
The web application is made in Vue and utilizes reactive components for modular development. It is responsible for showing all relevant information to the user as well as providing some input fields and buttons to enable remote use of the humidifier. 

# System Architecture
![Architecture diagram](repoassets/architecture.png)

# Hardware Information
- [Wio Terminal](https://wiki.seeedstudio.com/Wio-Terminal-Getting-Started/)
- [Grove - Temperature and Humidity sensor](https://wiki.seeedstudio.com/Grove-TemperatureAndHumidity_Sensor/)
- [Grove - Water Atomizer](https://wiki.seeedstudio.com/Grove-Water_Atomization/)
- [Grove - Switch](https://wiki.seeedstudio.com/Grove-Switch-P/)
- Some wires

# Software Information
The project is built using:
- Java JDK v21
- Gradle v8.13
- Jetbrains IDE / VSCode / Arduino IDE
- GitLab (for management)
- Git 
- Vue.js v3.5.13

# Project Members
**Bohdan Ryzhylo**

Contributions towards frontend and Wio terminal.
 - Primarily frontend design and feature developement.

---
**Sebastian Vingård Larsson**

Contributions towards backend, frontend and architecture.
 - Primarily WebSocket service, MQTT communication, Wi-Fi support, Backend Refactor, Software Architecture diagram and Sprint log documentation.

---
**Shiping Wan**

Contributions towards frontend, backend aswell as documentation.
 - Primarily Pipeline, documentation and feature developement.

---
**Ulyana Dranitsa** 

Contributions towards backend, frontend and database.
 - Primarily Database, http service and feature developement.

---
**Ville Vikingsson**

Contribution backend, frontend, Wio terminal and documentation.
 - Primarily Feature developement, frontend refactoring and README documentation.

---
# Demo Video

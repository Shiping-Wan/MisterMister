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

6. <details><summary>Run the back-end.</summary>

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
The system consists of three main components: the Wio terminal, the back-end, and the web application. 

## Wio Terminal
The Wio terminal is connected to a climate sensor that measures humidity and temperature. The measurements are broadcast via an MQTT broker to the back-end. It is also connected to a water atomizer actuator that heats up with ultrasound to produce mist from water. The climate sensor in combination with the water atomizer enables autonomous regulating of air humidity.

## Back-end
The back-end is a Gradle application (Java) responsible for persistent data storage and responding to requests. The data it receives from the Wio terminal is stored in a JSON document and sent to the web application using web sockets for live display. The back-end is also responsible for responding to requests from the web app when it wants to show graphs. 

## Web Application
The web application is made in Vue and utilizes reactive components for modular development. It is responsible for showing all relevant information to the user as well as providing some input fields and buttons to enable remote use of the humidifier. 

# System Architecture
![Architecture diagram](https://www.dropbox.com/scl/fi/2f1zwd56oyponlfr8izfj/image.png?rlkey=wz78i988as5y0pa5buohhbuws&st=typj5rzx&raw=1)

# Hardware Information
- [Wio Terminal](https://wiki.seeedstudio.com/Wio-Terminal-Getting-Started/)
- [Grove - Temperature and Humidity sensor](https://wiki.seeedstudio.com/Grove-TemperatureAndHumidity_Sensor/)
- [Grove - Water Atomizer](https://wiki.seeedstudio.com/Grove-Water_Atomization/)
- [Grove - Switch](https://wiki.seeedstudio.com/Grove-Switch-P/)
- Some wires

# Software Information
The project is built using:
- Java JDK
- Gradle
- Jetbrains IDE / VSCode / Arduino IDE
- GitLab (for management)
- Git
- Vue.js

# Project Members
**Bohdan Ryzhylo**

*I worked with this and that!*

---
**Sebastian Vingård Larsson**

*I worked with this and that!*

---
**Shiping Wan**

*I worked with this and that!*

---
**Ulyana Dranitsa** 

*I worked with this and that!*

---
**Ville Vikingsson**

*I worked with this and that!*

---
# Demo Video

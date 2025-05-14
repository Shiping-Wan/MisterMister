#!/bin/bash
# The line above tells the OS to execute the script using shell that locates in /bin/bash.

# Exit the CI as soon as anything in the script fails, can read more about it here: https://www.gnu.org/software/bash/manual/html_node/The-Set-Builtin.html
set -e

# Update package list to get latest package versions
apt-get update

# Version and directory
ARDUINO_CLI_VERSION="1.2.2" # Specify version, gives us better control if something will break on updated versions.
INSTALL_DIR="/root/bin"

# Install cURl, cURL is a command line tool for transferring data via URLs.
apt-get install -y curl

# Create the directory "/root/bin" if it does not exist.
mkdir -p "$INSTALL_DIR"

# Download the Arduino CLI compressed file and extract it into the installation directory
curl -fsSL "https://downloads.arduino.cc/arduino-cli/arduino-cli_${ARDUINO_CLI_VERSION}_Linux_64bit.tar.gz" | tar -xz -C "$INSTALL_DIR"

# Update the path variable to include the installation directory
export PATH="$INSTALL_DIR:$PATH"

# Show version for Arduino CLI, to confirm that Arduino CLI is installed correctly
arduino-cli version
 
# Configure the Seeed Studio boards to Arduino CLI
echo "board_manager:
  additional_urls:
    - https://files.seeedstudio.com/arduino/package_seeeduino_boards_index.json" > .arduino-cli.yaml

# Update the Arduino core index with Seeed board support using the config file
arduino-cli core update-index --config-file .arduino-cli.yaml

# Install the core package for the Seeed Studio SAMD board
arduino-cli core install Seeeduino:samd --config-file .arduino-cli.yaml

# Install all needed libraries
arduino-cli lib install "TFT_eSPI"
arduino-cli lib install "Seeed Arduino rpcUnified"
arduino-cli lib install "Seeed Arduino rpcWiFi@1.1.0"
arduino-cli lib install "pubsubclient@2.8"
arduino-cli lib install "Grove Temperature And Humidity Sensor@2.0.2"
arduino-cli lib install "Seeed_Arduino_mbedtls@3.0.2"
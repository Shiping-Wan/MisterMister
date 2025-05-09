#!/bin/bash
 
set -e # This will exit the CI as soon as anything in the script fails, can read more about it here: https://www.gnu.org/software/bash/manual/html_node/The-Set-Builtin.html
 
# Update apt
apt-get update
 
## Install arduino-cli
# Versions and Directory
ARDUINO_CLI_VERSION="1.2.2" # Version control, gives us better controls if something would break on certain version
INSTALL_DIR="/root/bin"
 
apt-get install -y curl
 
mkdir -p "$INSTALL_DIR"
curl -fsSL "https://downloads.arduino.cc/arduino-cli/arduino-cli_${ARDUINO_CLI_VERSION}_Linux_64bit.tar.gz" | tar -xz -C "$INSTALL_DIR"
export PATH="$INSTALL_DIR:$PATH"
arduino-cli version
 
# Add Seeed Studio boards to Arduino CLI (creates a config file)
echo "board_manager:
  additional_urls:
    - https://files.seeedstudio.com/arduino/package_seeeduino_boards_index.json" > .arduino-cli.yaml
 
arduino-cli core update-index --config-file .arduino-cli.yaml
arduino-cli core install Seeeduino:samd --config-file .arduino-cli.yaml
 
arduino-cli lib install "TFT_eSPI"
arduino-cli lib install "Seeed_Arduino_rpcUnified@2.1.4"
arduino-cli lib install "Seeed_Arduino_rpcWiFi@1.1.0"
arduino-cli lib install "pubsubclient@2.8"
arduino-cli lib install "Grove_Temperature_And_Humidity_Sensor@2.0.2"
arduino-cli lib install "Seeed_Arduino_mbedtls@3.0.2"
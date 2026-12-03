DRIVER = /usr/share/java/mariadb-jdbc/mariadb-java-client.jar
SRC = src
BUILD = build
CP = $(BUILD):$(DRIVER)

.PHONY: all server client clean

all:
	mkdir -p $(BUILD)
	javac -cp "$(DRIVER)" -d $(BUILD) $(SRC)/*.java

server: all
	set -a; . ./.env; set +a; java -cp "$(CP)" Server

client: all
	java -cp "$(CP)" Client

clean:
	rm -rf $(BUILD)

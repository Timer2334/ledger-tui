# LedgerAppLanterna

[🇷🇺 Читать на русском](README.ru.md)

**LedgerAppLanterna** is a Java application for managing accounting records, utilizing the Lanterna library to build a console user interface.

## About the Project

LedgerAppLanterna is designed to manage accounting through a simple and intuitive console interface. The project is implemented in Java using the [Lanterna](https://github.com/mabe02/lanterna) library, which enables modern terminal applications.

## Features

- Input, view, and edit accounting records
- Console-based graphical interface powered by Lanterna
- Secure data storage (implementation details may vary)

## Screenshots

Below are examples of the application interface:

![Main menu](images/1.png)
![Add record](images/2.png)
![Transaction list](images/3.png)
![Edit record](images/4.png)
![View balance](images/5.png)
![Settings](images/6.png)
![About](images/7.png)

## Installation

1. Clone the repository:
   ```sh
   git clone https://github.com/Timer2334/LedgerAppLanterna.git
   ```
2. Change to the project directory:
   ```sh
   cd LedgerAppLanterna
   ```
3. Build and run the application using your favorite Java IDE or via command line.

## Run

Example of running from command line:
```sh
javac -cp "libs/*" src/Main.java
java -cp "libs/*:src" Main
```

## Requirements

- Java 11+
- Lanterna library (see [documentation](https://github.com/mabe02/lanterna))

## Author

- [Timer2334](https://github.com/Timer2334)

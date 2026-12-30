# Pron

Pron is a Tron-like game for two players.
It is one of [Richèl Bilderbeek's games](https://richelbilderbeek.github.io/games).

![Pron, version 1.3](screenshots/pron_1_3.png)

- [Play it in your browser](play.md)
  or at [itch.io](https://richelbilderbeek.itch.io/pron)
- [Download the Windows version](https://richelbilderbeek.github.io/pron/pron_windows.zip): unzip it and run `pron.exe`
- [Download the Debian package](https://richelbilderbeek.github.io/pron/pron.deb), for Debian 13 and Ubuntu 24.04 or newer:
  see [how to install it](#install-on-debian-and-ubuntu)

Pron is written in Processing.

## How to play

The goal is to make the other player bump into something that is not black.
The world is donut-shaped.

Player|Turn left      |Turn right
------|---------------|----------------
Red   |`A`            |`D`
Blue  |Left arrow key |Right arrow key

## Install on Debian and Ubuntu

Download and install the package:

```bash
wget https://richelbilderbeek.github.io/pron/pron.deb
sudo apt install ./pron.deb
```

Then start Pron from the menu, or run `pron`.
Press Escape to quit.
To remove it again, run `sudo apt remove pron`.

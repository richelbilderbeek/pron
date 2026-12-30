#!/usr/bin/env python3
"""Play the browser version of the game on the 'Play' page of a built website.

Usage: test_play_page.py <URL of the play page>

The red and blue player must move, leave a trail and turn with the keys.
"""
import sys
import time

import cv2
import numpy
from playwright.sync_api import sync_playwright

TIMEOUT_SECS = 60
WIDTH = 960
HEIGHT = 600
# The color of each player: blue, green, red
COLORS = {"red": (128, 128, 255), "blue": (255, 128, 128)}

def find_trails(shot):
    """Get the edges of the trails: left, top, right, bottom."""
    trails = {}
    for name, color in COLORS.items():
        is_trail = (numpy.abs(shot.astype(int) - color) < 16).all(axis=2)
        # Ignore the scores at the top
        is_trail[:40] = False
        rows, columns = numpy.nonzero(is_trail)
        if len(rows) == 0:
            return None
        trails[name] = tuple(int(i) for i in (columns.min(), rows.min(),
                                              columns.max(), rows.max()))
    return trails


def main():
    url = sys.argv[1]
    errors = []
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch()
        # High enough to not have the header of the website over the game
        page = browser.new_page(viewport={"width": 1600, "height": 2000})
        page.on("pageerror", lambda error: errors.append(str(error)))
        page.goto(url)
        frame = page.locator("iframe")

        def screenshot():
            data = numpy.frombuffer(frame.screenshot(), numpy.uint8)
            image = cv2.imdecode(data, cv2.IMREAD_COLOR)
            return cv2.resize(image, (WIDTH, HEIGHT),
                              interpolation=cv2.INTER_NEAREST)

        def wait_for(what, read, is_good):
            print(f"Waiting for {what}")
            deadline = time.time() + TIMEOUT_SECS
            value = read(screenshot())
            while time.time() < deadline:
                if value is not None and is_good(value):
                    print(f"  {value}")
                    return value
                time.sleep(0.05)
                value = read(screenshot())
            raise AssertionError(f"No {what}, but {value}")

        wait_for("both players", find_trails, lambda trails: True)
        frame.click(position={"x": 20, "y": 60})
        # Red starts going right, 'a' turns it to the left: it goes up.
        # Blue starts going left, arrow left turns it to the left: it goes down
        page.keyboard.press("a")
        page.keyboard.press("ArrowLeft")
        wait_for("red going up, blue going down", find_trails,
                 lambda trails: trails["red"][1] < 270
                 and trails["blue"][3] > 330)
        assert not errors, errors
        browser.close()
    print("OK: the game can be played")


if __name__ == "__main__":
    main()

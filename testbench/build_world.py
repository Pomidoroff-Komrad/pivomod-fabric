# -*- coding: utf-8 -*-
"""Builds (or rebuilds) the ready-to-play `Pivomod Test Arena` singleplayer world.

Requirements: Python 3.10+, the project's Gradle wrapper and JDK 21.
Usage from the repository root:  python testbench/build_world.py

The script regenerates the datapack, starts the dev dedicated server once with a
superflat plains world, lets the datapack build the arena on first load, saves and
stops the server, then installs the world into run/saves/Pivomod Test Arena with
cheats enabled.
"""
import gzip
import os
import shutil
import socket
import struct
import subprocess
import sys
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
SERVER_DIR = os.path.join(REPO, "run", "server")
WORLD_NAME = "Pivomod Test Arena"
SERVER_WORLD = os.path.join(SERVER_DIR, WORLD_NAME)
DST = os.path.join(REPO, "run", "saves", WORLD_NAME)
DATAPACK = os.path.join(HERE, "pivomod_testbench")

SERVER_PROPERTIES = """server-port=25575
enable-rcon=true
rcon.port=25576
rcon.password=pivomodtest
online-mode=false
level-name={world}
gamemode=creative
difficulty=peaceful
allow-flight=true
spawn-protection=0
enable-command-block=true
max-players=4
view-distance=8
simulation-distance=8
motd=Pivomod Test Arena
level-type=minecraft\\:flat
generator-settings={{"layers":[{{"block":"minecraft:bedrock","height":1}},{{"block":"minecraft:dirt","height":2}},{{"block":"minecraft:grass_block","height":1}}],"biome":"minecraft:plains"}}
pause-when-empty-seconds=0
""".format(world=WORLD_NAME)


def rcon(password, port, commands):
    s = socket.create_connection(("127.0.0.1", port), timeout=10)

    def send(req_id, kind, body):
        payload = struct.pack("<ii", req_id, kind) + body.encode("utf-8") + b"\x00\x00"
        s.sendall(struct.pack("<i", len(payload)) + payload)
        length = struct.unpack("<i", s.recv(4))[0]
        data = b""
        while len(data) < length:
            data += s.recv(length - len(data))
        return data[8:-2].decode("utf-8", "replace")

    send(1, 3, password)
    out = [send(i + 2, 2, cmd) for i, cmd in enumerate(commands)]
    s.close()
    return out


def patch_allow_commands(level_dat):
    data = gzip.open(level_dat, "rb").read()
    marker = b"\x01\x00\x0dallowCommands"
    idx = data.find(marker)
    if idx < 0:
        raise RuntimeError("allowCommands tag not found in level.dat")
    value_idx = idx + len(marker)
    data = data[:value_idx] + b"\x01" + data[value_idx + 1:]
    with gzip.open(level_dat, "wb", compresslevel=9) as f:
        f.write(data)


def main():
    subprocess.check_call([sys.executable, os.path.join(HERE, "generate.py")])
    os.makedirs(SERVER_DIR, exist_ok=True)
    os.makedirs(os.path.join(REPO, "run", "saves"), exist_ok=True)
    with open(os.path.join(SERVER_DIR, "eula.txt"), "w", encoding="ascii") as f:
        f.write("eula=true\n")
    with open(os.path.join(SERVER_DIR, "server.properties"), "w", encoding="ascii") as f:
        f.write(SERVER_PROPERTIES)
    if os.path.exists(SERVER_WORLD):
        shutil.rmtree(SERVER_WORLD)
    shutil.copytree(DATAPACK, os.path.join(SERVER_WORLD, "datapacks", "pivomod_testbench"))

    old_icon = None
    dst_icon = os.path.join(DST, "icon.png")
    if os.path.exists(dst_icon):
        old_icon = open(dst_icon, "rb").read()

    env = os.environ.copy()
    env.pop("JAVA_HOME", None)
    proc = subprocess.Popen(["gradlew.bat", "--console=plain", "runServer", "--args=--nogui"],
                            cwd=REPO, env=env, stdin=subprocess.DEVNULL,
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    lines = []

    def reader():
        for raw in proc.stdout:
            line = raw.decode("utf-8", "replace").rstrip()
            lines.append(line)
            if "Pivomod test arena is ready" in line or "Done (" in line:
                print(line)

    threading.Thread(target=reader, daemon=True).start()
    deadline = time.time() + 240
    while time.time() < deadline and proc.poll() is None and not any("Done (" in l for l in lines):
        time.sleep(0.5)
    if not any("Done (" in l for l in lines):
        proc.kill()
        raise RuntimeError("Server did not start:\n" + "\n".join(lines[-30:]))
    time.sleep(1.5)
    rcon("pivomodtest", 25576, ["save-all flush", "stop"])
    try:
        proc.wait(timeout=60)
    except subprocess.TimeoutExpired:
        proc.kill()
        raise RuntimeError("Server did not stop cleanly")

    if os.path.exists(DST):
        shutil.rmtree(DST)
    shutil.copytree(SERVER_WORLD, DST)
    lock = os.path.join(DST, "session.lock")
    if os.path.exists(lock):
        os.remove(lock)
    for extra in ("level.dat_old",):
        p = os.path.join(DST, extra)
        if os.path.exists(p):
            os.remove(p)
    patch_allow_commands(os.path.join(DST, "level.dat"))
    if old_icon:
        with open(dst_icon, "wb") as f:
            f.write(old_icon)
    print("World installed:", DST)


if __name__ == "__main__":
    main()

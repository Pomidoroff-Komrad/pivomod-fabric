scoreboard objectives add pivomod_tb dummy
execute unless score #built pivomod_tb matches 1 run function pivomod_testbench:build

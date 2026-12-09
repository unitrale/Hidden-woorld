# 0. Teleport the player to the Nether FIRST
execute in hiddenworlds:hidden_world run tp @s ~ ~ ~

# 1. Give the player a temporary tag to start the search
tag @s add searching

# 2. Check UP (50 blocks)
execute as @s[tag=searching] at @s if block ~ ~50 ~ air run tp @s ~ ~50 ~
execute as @s[tag=searching] at @s if block ~ ~50 ~ air run tag @s remove searching

# 3. Check NORTH (50 blocks)
execute as @s[tag=searching] at @s if block ~ ~ ~-50 air run tp @s ~ ~ ~-50
execute as @s[tag=searching] at @s if block ~ ~ ~-50 air run tag @s remove searching

# 4. Check SOUTH (50 blocks)
execute as @s[tag=searching] at @s if block ~ ~ ~50 air run tp @s ~ ~ ~50
execute as @s[tag=searching] at @s if block ~ ~ ~50 air run tag @s remove searching

# 5. Check EAST (50 blocks)
execute as @s[tag=searching] at @s if block ~50 ~ ~ air run tp @s ~50 ~ ~
execute as @s[tag=searching] at @s if block ~50 ~ ~ air run tag @s remove searching

# 6. Check WEST (50 blocks)
execute as @s[tag=searching] at @s if block ~-50 ~ ~ air run tp @s ~-50 ~ ~
execute as @s[tag=searching] at @s if block ~-50 ~ ~ air run tag @s remove searching

# 7. Check DOWN (50 blocks)
execute as @s[tag=searching] at @s if block ~ ~-50 ~ air run tp @s ~ ~-50 ~
execute as @s[tag=searching] at @s if block ~ ~-50 ~ air run tag @s remove searching

# 8. Clean up the tag just in case it didn't find any air
tag @s remove searching
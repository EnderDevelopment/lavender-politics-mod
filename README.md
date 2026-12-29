# Politi MDT - Police Mobile Data Terminal Mod

Politi MDT is a Minecraft mod that adds a police Mobile Data Terminal (MDT) to Fabric-based roleplay servers. It includes a Police MDT Tablet item and a `/mdt` command set that lets officers register on a roster, look up civilian records, file citations and manage be-on-the-lookout (BOLO) bulletins, with all data persisted to a JSON config file between server restarts.

## Install

1. Install the Fabric Loader for Minecraft 26.3 (version 0.20.1 or newer) and Java 25.
2. Download and place the Fabric API jar in your server's (or client's) `mods` folder.
3. Place the Politi MDT jar in the same `mods` folder.
4. Start the game or server.

## Use

- **Police MDT Tablet item**: found in the Tools & Utilities creative tab. Right-click while holding it for a quick overview of the terminal and its commands.
- **/mdt help** - show all commands.
- **/mdt lookup <player>** - read a civilian's record and see all citations on file.
- **/mdt register <player> <rank>** - add an officer with a rank to the roster (requires operator permissions).
- **/mdt citation <player> <reason>** - file a citation on a player's record; it is timestamped and attributed to the officer who issued it (requires operator permissions).
- **/mdt bolo add <text>** - add a BOLO bulletin (gets an auto-incremented ID).
- **/mdt bolo list** - list all active BOLOs with their IDs and issuing officer.
- **/mdt bolo del <id>** - remove a BOLO by its numeric ID.

All data (officer roster, records, BOLOs) is saved to `config/politimdt.json` when the server stops and reloaded automatically when it starts.

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/e1afc05b-4a33-4dbe-9012-b18f398a87d9?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=e1afc05b-4a33-4dbe-9012-b18f398a87d9
